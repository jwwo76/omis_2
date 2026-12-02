package omis.storage;

import omis.domain.Statuses.OrderStatus;
import jakarta.persistence.EntityManager;
import omis.domain.*;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class OrderRepository {
    private final Data.Orders data;
    private final EntityManager entityManager;

    public OrderRepository(Data.Orders data, EntityManager entityManager) {
        this.data = data;
        this.entityManager = entityManager;
    }

    public AccessOrder findById(UUID id) {
        return data.findById(id).orElseThrow(() -> new ScenarioException("Заказ не найден."));
    }

    public AccessOrder lock(UUID id) {
        // Acquire the row lock before loading the order and its payment and payout.
        var rows = entityManager.createNativeQuery("select id from purchase_orders where id = :id for update")
                .setParameter("id", id).getResultList();
        if (rows.isEmpty()) throw new ScenarioException("Заказ не найден.");
        return findById(id);
    }

    public List<AccessOrder> findByBuyer(UserAccount user) {
        return data.findByBuyer(user.getId());
    }

    public List<AccessOrder> findBySeller(UserAccount user) {
        return data.findBySeller(user.getId());
    }

    public List<AccessOrder> findRelatedTo(UserAccount user) {
        return data.findRelatedTo(user.getId());
    }

    public List<UUID> findExpired(Instant now, Duration reservationPeriod) {
        return data.findExpired(OrderStatus.ACTIVE, OrderStatus.AWAITING_PAYMENT, now, now.minus(reservationPeriod));
    }

    public void save(AccessOrder order) {
        data.save(order);
    }
}
