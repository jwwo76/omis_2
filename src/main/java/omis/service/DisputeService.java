package omis.service;

import omis.domain.Statuses.SupportCaseStatus;
import omis.domain.*;
import omis.storage.Data;
import omis.storage.OrderRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

public class DisputeService {
    private final Data.SupportCases cases;
    private final SupportService support;
    private final OrderRepository orders;
    private final Clock clock;

    public DisputeService(Data.SupportCases cases, SupportService support,
                       OrderRepository orders, Clock clock) {
        this.cases = cases;
        this.support = support;
        this.orders = orders;
        this.clock = clock;
    }

    @Transactional
    public Dispute openDispute(AccessOrder order, String reason) {
        AccessOrder current = orders.lock(order.getId());
        if (!current.isCompleted(clock.instant())) throw new ScenarioException("Спор доступен после завершения доступа.");
        return cases.save(new Dispute(current, SupportService.requireText(reason, 4000, "причину спора")));
    }

    @Transactional
    public void resolve(Dispute dispute, String decision) {
        Dispute current = (Dispute) support.lock(dispute.getId());
        if (current.getStatus() == SupportCaseStatus.REVIEWED) {
            throw new ScenarioException("Решение по спору уже принято.");
        }
        current.resolve(SupportService.requireText(decision, 4000, "решение"));
    }
}
