package omis.service;

import omis.domain.Statuses.OfferStatus;
import omis.domain.Statuses.OrderStatus;
import omis.domain.Statuses.PaymentStatus;
import omis.domain.*;
import omis.storage.OrderRepository;
import omis.storage.OfferRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class PurchaseService {
    public static final Duration RESERVATION_PERIOD = Duration.ofMinutes(15);

    private final OfferRepository offers;
    private final OrderRepository orders;
    private final Clock clock;

    public PurchaseService(OfferRepository offers, OrderRepository orders, Clock clock) {
        this.offers = offers;
        this.orders = orders;
        this.clock = clock;
    }

    public CheckResult checkAvailableUnits(Offer offer) {
        if (offer.getStatus() != OfferStatus.PUBLISHED) {
            return CheckResult.denied("Предложение недоступно для покупки.");
        }
        return offer.isListed() ? CheckResult.success()
                : CheckResult.denied("Недостаточно доступного объёма ресурса.");
    }

    @Transactional
    public AccessOrder buyAccess(UserAccount buyer, Offer offer) {
        Offer current = offers.lock(offer.getId());
        Resource resource = offers.lockResource(current.getResource().getId());
        CheckResult check = checkAvailableUnits(current);
        if (!check.allowed()) throw new ScenarioException(check.reason());
        resource.reserve(current.getSaleUnits());
        AccessOrder order = new AccessOrder(buyer, current, clock.instant());
        orders.save(order);
        return order;
    }

    @Transactional
    public CheckResult confirmPayment(AccessOrder order) {
        return confirmPayment(order, true);
    }

    @Transactional
    public CheckResult confirmPayment(AccessOrder order, boolean paymentSucceeded) {
        AccessOrder current = orders.lock(order.getId());
        if (current.getPayment().getStatus() == PaymentStatus.CONFIRMED) return CheckResult.success();
        if (current.getStatus() != OrderStatus.AWAITING_PAYMENT) {
            return CheckResult.denied("Заказ отменён.");
        }
        Instant now = clock.instant();
        if (reservationExpired(current, now)) {
            releaseReservation(current);
            return CheckResult.denied("Срок резерва истёк. Оформите новый заказ.");
        }
        if (!paymentSucceeded) return CheckResult.denied("Учебный платёж отклонён. Повторите оплату.");
        current.activate(now, calculatePayout(current));
        orders.save(current);
        return CheckResult.success();
    }

    public BigDecimal calculatePayout(AccessOrder order) {
        return order.getPayment().getAmount();
    }

    @Transactional
    public void cancelPurchase(AccessOrder order) {
        AccessOrder current = orders.lock(order.getId());
        if (current.getStatus() == OrderStatus.CANCELED) return;
        if (current.getStatus() != OrderStatus.AWAITING_PAYMENT) {
            throw new ScenarioException("Оплаченный заказ нельзя отменить на этом экране.");
        }
        releaseReservation(current);
    }

    @Transactional
    public void expireOrder(UUID id) {
        AccessOrder order = orders.lock(id);
        Instant now = clock.instant();
        if (order.getStatus() == OrderStatus.AWAITING_PAYMENT && reservationExpired(order, now)) {
            releaseReservation(order);
        }
        order.expireIfNeeded(now);
    }

    private boolean reservationExpired(AccessOrder order, Instant now) {
        return !order.getCreatedAt().plus(RESERVATION_PERIOD).isAfter(now);
    }

    private void releaseReservation(AccessOrder order) {
        Resource resource = offers.lockResource(order.getOffer().getResource().getId());
        resource.release(order.getPurchasedUnits());
        order.cancel();
    }

    @Component
    static class ExpirationJob {
        private final OrderRepository orders;
        private final PurchaseService purchases;
        private final Clock clock;

        ExpirationJob(OrderRepository orders, PurchaseService purchases, Clock clock) {
            this.orders = orders;
            this.purchases = purchases;
            this.clock = clock;
        }

        @Scheduled(fixedDelay = 30_000, initialDelay = 30_000)
        public void expireOrders() {
            orders.findExpired(clock.instant(), RESERVATION_PERIOD).forEach(purchases::expireOrder);
        }
    }
}
