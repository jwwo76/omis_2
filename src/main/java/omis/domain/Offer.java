package omis.domain;

import omis.domain.Statuses.OfferStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "offers")
public class Offer {
    @Id
    private UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "resource_id")
    private Resource resource;
    @Column(name = "sale_units", nullable = false)
    private int saleUnits;
    @Column(name = "price", precision = 12, scale = 2, nullable = false)
    private BigDecimal price;
    @Column(name = "duration_days", nullable = false)
    private int durationDays;
    @Convert(converter = OfferStatus.JpaConverter.class) @Column(name = "offer_status", nullable = false)
    private OfferStatus status;
    @Column(name = "moderation_reason", length = 255, nullable = true)
    private String reviewReason;

    protected Offer() {}

    public Offer(Resource resource, int saleUnits, BigDecimal price, int durationDays) {
        this.resource = resource;
        this.saleUnits = saleUnits;
        this.price = price;
        this.durationDays = durationDays;
        this.status = OfferStatus.PENDING_REVIEW;
    }

    public AiModel getModel() { return resource.getModel(); }

    public boolean isListed() {
        return status == OfferStatus.PUBLISHED && resource.hasAvailableUnits(saleUnits);
    }

    public void completeReview(CheckResult result) {
        status = result.allowed() ? OfferStatus.PUBLISHED : OfferStatus.REJECTED;
        reviewReason = result.reason();
    }

    public UUID getId() { return id; }
    public Resource getResource() { return resource; }
    public int getSaleUnits() { return saleUnits; }
    public BigDecimal getPrice() { return price; }
    public int getDurationDays() { return durationDays; }
    public OfferStatus getStatus() { return status; }
    public String getReviewReason() { return reviewReason; }
}
