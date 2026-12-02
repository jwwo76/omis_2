package omis.domain;

import omis.domain.Statuses.SupportCaseStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "support_cases")
@Inheritance(strategy = InheritanceType.JOINED)
public class SupportCase {
    @Id
    private UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "author_id")
    private UserAccount author;
    @ManyToOne(optional = true) @JoinColumn(name = "order_id")
    private AccessOrder order;
    @Column(name = "subject", nullable = false)
    private String subject;
    @Column(name = "details", length = 4000, nullable = false)
    private String description;
    @Convert(converter = SupportCaseStatus.JpaConverter.class) @Column(name = "case_status", nullable = false)
    private SupportCaseStatus status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SupportCase() {}

    public SupportCase(UserAccount author, AccessOrder order, String subject, String description) {
        this.author = author;
        this.order = order;
        this.subject = subject;
        this.description = description;
        this.status = SupportCaseStatus.OPEN;
        this.createdAt = Instant.now();
    }

    public void close() { status = SupportCaseStatus.REVIEWED; }

    public UUID getId() { return id; }
    public UserAccount getAuthor() { return author; }
    public AccessOrder getOrder() { return order; }
    public String getSubject() { return subject; }
    public String getDescription() { return description; }
    public SupportCaseStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
