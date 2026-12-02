package omis.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "disputes")
public class Dispute extends SupportCase {
    @Column(name = "reason", length = 4000, nullable = false)
    private String reason;
    @Column(name = "decision", length = 4000, nullable = true)
    private String decision;

    protected Dispute() {}

    public Dispute(AccessOrder order, String reason) {
        super(order.getBuyer(), order, "Спор по заказу", reason);
        this.reason = reason;
    }

    public void resolve(String decision) {
        this.decision = decision;
        close();
    }

    public String getReason() { return reason; }
    public String getDecision() { return decision; }
}
