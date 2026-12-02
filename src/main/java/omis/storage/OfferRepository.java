package omis.storage;

import omis.domain.Statuses.OfferStatus;
import omis.domain.Statuses.ResourceStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import omis.domain.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class OfferRepository {
    private final Data.Offers data;
    private final EntityManager entityManager;

    public OfferRepository(Data.Offers data, EntityManager entityManager) {
        this.data = data;
        this.entityManager = entityManager;
    }

    public List<Offer> findActive() {
        return data.findActive(OfferStatus.PUBLISHED, ResourceStatus.AVAILABLE);
    }

    public Offer findById(UUID id) {
        return data.findById(id).orElseThrow(() -> new ScenarioException("Предложение не найдено."));
    }

    public Offer lock(UUID id) {
        Offer offer = findById(id);
        entityManager.refresh(offer, LockModeType.PESSIMISTIC_WRITE);
        return offer;
    }

    public Resource lockResource(UUID id) {
        Resource resource = entityManager.find(Resource.class, id);
        if (resource == null) throw new ScenarioException("Ресурс не найден.");
        entityManager.refresh(resource, LockModeType.PESSIMISTIC_WRITE);
        return resource;
    }

    public void save(Offer offer) {
        data.save(offer);
    }

    public List<Offer> findOffersByOwner(UserAccount user) {
        return data.findByOwner(user.getId());
    }

    public List<Offer> findPendingReview() {
        return data.findByStatus(OfferStatus.PENDING_REVIEW);
    }
}
