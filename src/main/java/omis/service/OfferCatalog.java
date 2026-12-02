package omis.service;

import omis.domain.ScenarioException;
import omis.domain.UserAccount;
import omis.domain.Offer;
import omis.storage.OfferRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class OfferCatalog {
    private final OfferRepository offers;
    private final SelectionStrategy strategy;

    public OfferCatalog(OfferRepository offers, SelectionStrategy strategy) {
        this.offers = offers;
        this.strategy = strategy;
    }

    @Transactional(readOnly = true)
    public List<Offer> getOffers(UserAccount user) {
        return strategy.select(user, offers.findActive());
    }

    @Transactional(readOnly = true)
    public Offer findAvailable(UUID id) {
        Offer offer = offers.findById(id);
        if (!offer.isListed()) throw new ScenarioException("Предложение больше недоступно.");
        return offer;
    }
}
