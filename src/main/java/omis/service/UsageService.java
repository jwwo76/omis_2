package omis.service;

import omis.domain.AccessOrder;
import omis.storage.OrderRepository;
import omis.storage.RequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsageService {
    private final OrderRepository orders;
    private final RequestRepository requests;

    public UsageService(OrderRepository orders, RequestRepository requests) {
        this.orders = orders;
        this.requests = requests;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public int recordUsage(AccessOrder order, String text, String answer, int usage) {
        int remainingUnits = order.debitUnits(usage);
        requests.saveRequest(order, text, answer, usage);
        orders.save(order);
        return remainingUnits;
    }
}
