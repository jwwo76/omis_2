package omis.domain;

import omis.domain.Statuses.PayoutStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "payouts")
public class Payout {
    @Id
    private UUID id = UUID.randomUUID();
    @OneToOne(optional = false) @JoinColumn(name = "order_id", nullable = false, unique = true)
    private AccessOrder order;
    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;
    @Convert(converter = PayoutStatus.JpaConverter.class) @Column(name = "payout_status", nullable = false)
    private PayoutStatus status;

    protected Payout() {}

    public Payout(AccessOrder order, BigDecimal amount) {
        this.order = order;
        this.amount = amount;
        this.status = PayoutStatus.CREDITED;
    }

    public UUID getId() { return id; }
    public AccessOrder getOrder() { return order; }
    public BigDecimal getAmount() { return amount; }
    public PayoutStatus getStatus() { return status; }
}
