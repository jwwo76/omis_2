package omis.domain;

import omis.domain.Statuses.OrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "purchase_orders")
public class AccessOrder {
    @Id
    private UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "buyer_id")
    private UserAccount buyer;
    @ManyToOne(optional = false) @JoinColumn(name = "offer_id")
    private Offer offer;
    @Column(name = "purchased_units", nullable = false)
    private int purchasedUnits;
    @Column(name = "remaining_units", nullable = false)
    private int remainingUnits;
    @Convert(converter = OrderStatus.JpaConverter.class) @Column(name = "order_status", nullable = false)
    private OrderStatus status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "expires_at")
    private Instant expiresAt;
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payout payout;

    protected AccessOrder() {}

    public AccessOrder(UserAccount buyer, Offer offer, Instant createdAt) {
        this.buyer = buyer;
        this.offer = offer;
        this.purchasedUnits = offer.getSaleUnits();
        this.remainingUnits = purchasedUnits;
        this.status = OrderStatus.AWAITING_PAYMENT;
        this.createdAt = createdAt;
        this.payment = new Payment(this, offer.getPrice());
    }

    public CheckResult checkAccess() {
        return checkAccess(Instant.now());
    }

    public CheckResult checkAccess(Instant now) {
        return switch (statusAt(now)) {
            case ACTIVE -> CheckResult.success();
            case EXPIRED -> CheckResult.denied("Срок доступа истёк.");
            case DEPLETED -> CheckResult.denied("Объём доступа исчерпан.");
            case CANCELED -> CheckResult.denied("Заказ отменён.");
            case AWAITING_PAYMENT -> CheckResult.denied("Заказ ожидает оплаты.");
        };
    }

    public OrderStatus statusAt(Instant now) {
        if (status != OrderStatus.ACTIVE) return status;
        if (!expiresAt.isAfter(now)) return OrderStatus.EXPIRED;
        return remainingUnits == 0 ? OrderStatus.DEPLETED : OrderStatus.ACTIVE;
    }

    public void expireIfNeeded(Instant now) {
        status = statusAt(now);
    }

    public boolean isCompleted(Instant now) {
        OrderStatus current = statusAt(now);
        return current == OrderStatus.DEPLETED || current == OrderStatus.EXPIRED;
    }

    public int debitUnits(int usage) {
        if (status != OrderStatus.ACTIVE || usage <= 0 || usage > remainingUnits) {
            throw new ScenarioException("Невозможно списать указанный объём.");
        }
        remainingUnits -= usage;
        if (remainingUnits == 0) status = OrderStatus.DEPLETED;
        return remainingUnits;
    }

    public void activate(Instant paidAt, BigDecimal payoutAmount) {
        if (status != OrderStatus.AWAITING_PAYMENT) {
            throw new ScenarioException("Подтвердить можно только заказ, ожидающий оплаты.");
        }
        payment.confirm();
        payout = new Payout(this, payoutAmount);
        expiresAt = paidAt.plusSeconds(86400L * offer.getDurationDays());
        status = OrderStatus.ACTIVE;
    }

    public void cancel() {
        status = OrderStatus.CANCELED;
        payment.cancel();
    }

    public UUID getId() { return id; }
    public UserAccount getBuyer() { return buyer; }
    public Offer getOffer() { return offer; }
    public int getPurchasedUnits() { return purchasedUnits; }
    public int getRemainingUnits() { return remainingUnits; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public Payment getPayment() { return payment; }
    public Payout getPayout() { return payout; }
}
