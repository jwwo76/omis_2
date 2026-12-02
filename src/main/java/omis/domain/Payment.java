package omis.domain;

import omis.domain.Statuses.PaymentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    private UUID id = UUID.randomUUID();
    @OneToOne(optional = false) @JoinColumn(name = "order_id", nullable = false, unique = true)
    private AccessOrder order;
    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;
    @Convert(converter = PaymentStatus.JpaConverter.class) @Column(name = "payment_status", nullable = false)
    private PaymentStatus status;

    protected Payment() {}

    public Payment(AccessOrder order, BigDecimal amount) {
        this.order = order;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
    }

    public void confirm() { status = PaymentStatus.CONFIRMED; }
    public void cancel() { status = PaymentStatus.CANCELED; }

    public UUID getId() { return id; }
    public AccessOrder getOrder() { return order; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
}
