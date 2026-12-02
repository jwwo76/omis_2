package omis;

import omis.domain.Statuses.OrderStatus;
import omis.domain.*;
import omis.service.*;
import omis.storage.Data;
import omis.storage.OrderRepository;
import omis.storage.RequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.config.ScheduledTaskHolder;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=${OMIS_TEST_DB_URL:jdbc:h2:mem:omis_check;DB_CLOSE_DELAY=-1}",
        "spring.datasource.username=${OMIS_TEST_DB_USER:sa}",
        "spring.datasource.password=${OMIS_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "omis.demo=false"
})
class AccessTransactionsTest {
    @Autowired private Data.Users users;
    @Autowired private Data.Models models;
    @Autowired private Data.Resources resources;
    @Autowired private Data.Offers offers;
    @Autowired private PurchaseService purchases;
    @Autowired private RequestController requests;
    @Autowired private UsageService usageService;
    @Autowired private OrderRepository orders;
    @Autowired private RequestRepository history;
    @Autowired private TransactionTemplate transaction;
    @Autowired private Clock clock;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ScheduledTaskHolder scheduledTasks;

    private UserAccount buyer;
    private Resource resource;

    @BeforeEach
    void initialize() {
        buyer = account();
        resource = resources.save(new Resource(account(), models.list().getFirst(), 12, true));
    }

    @Test
    void twoOffersCannotReserveTheSameStock() throws Exception {
        Offer firstOffer = publishOffer(12);
        Offer secondOffer = publishOffer(12);
        var results = runConcurrently(() -> tryBuy(firstOffer), () -> tryBuy(secondOffer));
        assertThat(results).containsExactlyInAnyOrder(true, false);
        assertThat(availableUnits()).isZero();

        AccessOrder order = orders.findByBuyer(buyer).getFirst();
        assertThat(purchases.confirmPayment(order, false).allowed()).isFalse();
        assertThat(availableUnits()).isZero();
        purchases.cancelPurchase(order);
        purchases.cancelPurchase(order);
        assertThat(availableUnits()).isEqualTo(12);
    }

    @Test
    void repeatedPaymentAndConcurrentRequestsDoNotDoubleCharge() throws Exception {
        AccessOrder order = purchases.buyAccess(buyer, publishOffer(12));
        var payments = runConcurrently(() -> purchases.confirmPayment(order).allowed(),
                () -> purchases.confirmPayment(order).allowed());
        assertThat(payments).containsExactly(true, true);
        assertThat(orders.findBySeller(resource.getOwner())).hasSize(1);

        var responses = runConcurrently(() -> requests.processRequest(order.getId(), "x"),
                () -> requests.processRequest(order.getId(), "x"));
        assertThat(responses).filteredOn(answer -> answer.denialReason() == null).hasSize(1);
        assertThat(responses).filteredOn(answer -> "Объём доступа исчерпан.".equals(answer.denialReason())).hasSize(1);
        assertThat(orders.findById(order.getId()).getRemainingUnits()).isZero();
        assertThat(history.history(order)).singleElement().extracting(ModelRequest::getUsage).isEqualTo(12);
    }

    @Test
    void rollbackAndExpirationPreserveBalance() {
        AccessOrder order = purchases.buyAccess(buyer, publishOffer(12));
        assertThat(purchases.confirmPayment(order).allowed()).isTrue();
        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            usageService.recordUsage(orders.lock(order.getId()), "Текст", "Ответ", 5);
            throw new IllegalStateException("Отмена транзакции");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(orders.findById(order.getId()).getRemainingUnits()).isEqualTo(12);
        assertThat(history.history(order)).isEmpty();

        jdbc.update("update purchase_orders set expires_at = ? where id = ?",
                Timestamp.from(clock.instant().minus(Duration.ofDays(2))), order.getId());
        assertThat(requests.processRequest(order.getId(), "Текст").denialReason()).isEqualTo("Срок доступа истёк.");
        assertThat(orders.findById(order.getId()).getStatus()).isEqualTo(OrderStatus.EXPIRED);
        assertThat(orders.findById(order.getId()).getRemainingUnits()).isEqualTo(12);
        assertThat(history.history(order)).isEmpty();
    }

    @Test
    void expirationJobReleasesUnpaidReservations() {
        AccessOrder order = purchases.buyAccess(buyer, publishOffer(12));
        jdbc.update("update purchase_orders set created_at = ? where id = ?",
                Timestamp.from(clock.instant().minus(Duration.ofMinutes(16))), order.getId());

        var tasks = scheduledTasks.getScheduledTasks();
        assertThat(tasks).hasSize(1);
        tasks.iterator().next().getTask().getRunnable().run();

        assertThat(orders.findById(order.getId()).getStatus()).isEqualTo(OrderStatus.CANCELED);
        assertThat(availableUnits()).isEqualTo(12);
    }

    private boolean tryBuy(Offer offer) {
        try {
            purchases.buyAccess(buyer, offer);
            return true;
        } catch (ScenarioException failure) {
            assertThat(failure).hasMessage("Недостаточно доступного объёма ресурса.");
            return false;
        }
    }

    private int availableUnits() {
        return resources.findById(resource.getId()).orElseThrow().getAvailableUnits();
    }

    private Offer publishOffer(int units) {
        Offer offer = new Offer(resource, units, BigDecimal.TEN, 1);
        offer.completeReview(CheckResult.success());
        return offers.save(offer);
    }

    private UserAccount account() {
        return users.save(new UserAccount("Тест", UUID.randomUUID() + "@omis.local", Role.PARTICIPANT, "test"));
    }

    private <T> List<T> runConcurrently(Supplier<T> first, Supplier<T> second) throws Exception {
        var startGate = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> {
                startGate.await();
                return first.get();
            });
            var b = executor.submit(() -> {
                startGate.await();
                return second.get();
            });
            startGate.countDown();
            return List.of(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
        }
    }
}
