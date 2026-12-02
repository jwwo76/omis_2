package omis.domain;

import omis.domain.Statuses.RequestStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "model_requests")
public class ModelRequest {
    @Id
    private UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "order_id")
    private AccessOrder order;
    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;
    @Column(name = "used_units", nullable = false)
    private int usage;
    @Column(name = "prompt_text", length = 4000, nullable = false)
    private String text;
    @Column(name = "reply_text", length = 8000, nullable = false)
    private String answer;
    @Convert(converter = RequestStatus.JpaConverter.class) @Column(name = "request_status", nullable = false)
    private RequestStatus status;

    protected ModelRequest() {}

    public ModelRequest(AccessOrder order, String text, String answer, int usage) {
        this.order = order;
        this.text = text;
        this.answer = answer;
        this.usage = usage;
        this.requestedAt = Instant.now();
        this.status = RequestStatus.COMPLETED;
    }

    public UUID getId() { return id; }
    public AccessOrder getOrder() { return order; }
    public Instant getRequestedAt() { return requestedAt; }
    public int getUsage() { return usage; }
    public String getText() { return text; }
    public String getAnswer() { return answer; }
    public RequestStatus getStatus() { return status; }
}
