package omis.service;

import omis.domain.AccessOrder;
import omis.domain.ModelResponse;

public class NewProviderAdapter implements AiGateway {
    @Override
    public ModelResponse executeRequest(AccessOrder order, String text, int remainingUnits) {
        String answer = "Ответ тестового провайдера (" + order.getOffer().getModel().getName()
                + "):\nПолучен запрос «" + text + "».\nУкажите контекст задачи для более подробного ответа.";
        return TrainingAiGateway.measureUsage(text, answer, remainingUnits);
    }
}
