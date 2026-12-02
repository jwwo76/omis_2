package omis.service;

import omis.domain.AccessOrder;
import omis.domain.ModelResponse;

public class RequestSession implements AutoCloseable {
    private final AccessOrder order;
    private final String text;
    private boolean finished;

    public RequestSession(AccessOrder order, String text) {
        this.order = order;
        this.text = text;
    }

    public ModelResponse execute(AiGateway gateway, UsageService usageService) {
        if (finished) throw new IllegalStateException("The request session is already closed.");
        ModelResponse answer = gateway.executeRequest(order, text, order.getRemainingUnits());
        if (answer.denialReason() != null) return answer;
        int remainingUnits = usageService.recordUsage(order, text, answer.answer(), answer.usage());
        return ModelResponse.success(answer.answer(), answer.usage(), remainingUnits);
    }

    public void finish() { finished = true; }

    @Override
    public void close() { finish(); }
}
