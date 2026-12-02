package omis.service;

import omis.domain.Statuses.OfferStatus;
import omis.domain.Statuses.ResourceStatus;
import omis.domain.*;
import omis.storage.Data;
import omis.storage.OfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OfferService {
    private final Data.Resources resources;
    private final Data.Models models;
    private final OfferRepository offers;

    public OfferService(Data.Resources resources, Data.Models models, OfferRepository offers) {
        this.resources = resources;
        this.models = models;
        this.offers = offers;
    }

    @Transactional
    public Resource connectResource(UserAccount owner, UUID model, int units, boolean allowed) {
        if (units < 1 || units > 100_000_000) throw new ScenarioException("Введите объём от 1 до 100 000 000 токенов.");
        AiModel selectedModel = models.findById(model)
                .orElseThrow(() -> new ScenarioException("Модель не найдена."));
        return resources.save(new Resource(owner, selectedModel, units, allowed));
    }

    @Transactional
    public Offer createOffer(Resource resource, int units, BigDecimal price, int durationDays) {
        if (units < 1 || units > resource.getAvailableUnits()) {
            throw new ScenarioException("Объём пакета должен укладываться в свободный объём ресурса.");
        }
        if (price.signum() <= 0 || price.compareTo(new BigDecimal("1000000")) > 0
                || price.stripTrailingZeros().scale() > 2 || durationDays < 1 || durationDays > 365) {
            throw new ScenarioException("Укажите цену от 0,01 до 1 000 000 BYN и срок от 1 до 365 дней.");
        }
        Offer offer = new Offer(resource, units, price, durationDays);
        offers.save(offer);
        return offer;
    }

    @Transactional
    public Offer createOffer(UserAccount owner, UUID resourceId, int units, BigDecimal price, int durationDays) {
        Resource resource = offers.lockResource(resourceId);
        if (!resource.getOwner().getId().equals(owner.getId())) {
            throw new ScenarioException("Ресурс не найден.");
        }
        return createOffer(resource, units, price, durationDays);
    }

    @Transactional
    public CheckResult reviewOffer(Offer offer) {
        Offer current = offers.lock(offer.getId());
        Resource resource = offers.lockResource(current.getResource().getId());
        if (current.getStatus() != OfferStatus.PENDING_REVIEW) {
            throw new ScenarioException("Предложение уже проверено.");
        }
        CheckResult result;
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            result = CheckResult.denied("Условия ресурса запрещают доступ третьим лицам.");
        } else if (!resource.hasAvailableUnits(current.getSaleUnits())) {
            result = CheckResult.denied("Недостаточно доступного объёма ресурса.");
        } else {
            result = CheckResult.success();
        }
        current.completeReview(result);
        offers.save(current);
        return result;
    }
}
