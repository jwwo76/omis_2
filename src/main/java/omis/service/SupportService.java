package omis.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import omis.domain.*;
import omis.storage.Data;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SupportService {
    private final Data.SupportCases cases;
    private final EntityManager entityManager;

    public SupportService(Data.SupportCases cases, EntityManager entityManager) {
        this.cases = cases;
        this.entityManager = entityManager;
    }

    @Transactional
    public SupportCase createCase(UserAccount author, String text) {
        return createCase(author, null, "Обращение", text);
    }

    @Transactional
    public SupportCase createCase(UserAccount author, AccessOrder order, String subject, String text) {
        if (order != null && !order.getBuyer().getId().equals(author.getId())
                && !order.getOffer().getResource().getOwner().getId().equals(author.getId())) {
            throw new ScenarioException("Заказ не найден.");
        }
        return cases.save(new SupportCase(author, order, requireText(subject, 255, "тему"),
                requireText(text, 4000, "текст обращения")));
    }

    @Transactional
    public void reviewCase(SupportCase supportCase) {
        SupportCase current = lock(supportCase.getId());
        if (current instanceof Dispute) throw new ScenarioException("Для спора требуется решение.");
        current.close();
    }

    public SupportCase find(UUID id) {
        return cases.findById(id).orElseThrow(() -> new ScenarioException("Обращение не найдено."));
    }

    public List<SupportCase> findAll() {
        return cases.findLatest();
    }

    public List<SupportCase> findForAuthor(UserAccount user) {
        return cases.findByAuthor(user.getId());
    }

    SupportCase lock(UUID id) {
        SupportCase supportCase = find(id);
        entityManager.refresh(supportCase, LockModeType.PESSIMISTIC_WRITE);
        return supportCase;
    }

    static String requireText(String value, int maxLength, String field) {
        if (value == null || value.isBlank() || value.strip().length() > maxLength) {
            throw new ScenarioException("Введите " + field + " длиной от 1 до " + maxLength + " символов.");
        }
        return value.strip();
    }
}
