package omis.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ratings")
public class Rating {
    @Id
    private UUID id = UUID.randomUUID();
    @OneToOne(optional = false) @JoinColumn(name = "order_id", nullable = false, unique = true)
    private AccessOrder order;
    @ManyToOne(optional = false) @JoinColumn(name = "author_id")
    private UserAccount author;
    @Column(name = "score", nullable = false)
    private int score;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Rating() {}

    public Rating(AccessOrder order, UserAccount author, int score) {
        this.order = order;
        this.author = author;
        this.score = score;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public AccessOrder getOrder() { return order; }
    public UserAccount getAuthor() { return author; }
    public int getScore() { return score; }
    public Instant getCreatedAt() { return createdAt; }
}
