package omis.service;

import omis.domain.*;
import omis.storage.OrderRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

public class RequestController {
    private final OrderRepository orders;
    private final AiGateway gateway;
    private final UsageService usageService;
    private final Clock clock;

    public RequestController(OrderRepository orders, AiGateway gateway, UsageService usageService, Clock clock) {
        this.orders = orders;
        this.gateway = gateway;
        this.usageService = usageService;
        this.clock = clock;
    }

    @Transactional
    public ModelResponse processRequest(UUID orderId, String text) {
        AccessOrder order = orders.lock(orderId);
        var now = clock.instant();
        order.expireIfNeeded(now);
        CheckResult result = order.checkAccess(now);
        if (!result.allowed()) return ModelResponse.denied(result.reason());
        if (text == null || text.isBlank() || text.length() > 4000) {
            return ModelResponse.denied("Введите запрос длиной от 1 до 4000 символов.");
        }
        try (RequestSession session = new RequestSession(order, text.strip())) {
            return session.execute(gateway, usageService);
        }
    }
}
