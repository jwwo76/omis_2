package omis.service;

import omis.domain.AccessOrder;
import omis.domain.ModelResponse;
import java.util.Locale;

public class TrainingAiGateway implements AiGateway {
    public static final String PROJECT_PLAN = """
            1. Определите цель и ограничения.
            2. Разбейте работу на этапы.
            3. Зафиксируйте критерии результата.""";

    @Override
    public ModelResponse executeRequest(AccessOrder order, String text, int remainingUnits) {
        String answer = text.toLowerCase(Locale.ROOT).contains("план")
                ? PROJECT_PLAN
                : "Учебный ответ модели " + order.getOffer().getModel().getName()
                    + ":\n" + text + "\n\nУточните желаемый формат, если нужно развить ответ.";
        return measureUsage(text, answer, remainingUnits);
    }

    static ModelResponse measureUsage(String text, String answer, int remainingUnits) {
        // The simulator rounds up at four Unicode code points per token.
        int capacity = remainingUnits * 4;
        int input = text.codePointCount(0, text.length());
        if (input >= capacity) return ModelResponse.denied("Запрос слишком длинный для текущего остатка.");
        int output = Math.min(capacity - input, answer.codePointCount(0, answer.length()));
        String result = answer.substring(0, answer.offsetByCodePoints(0, output));
        int usage = (input + output + 3) / 4;
        return ModelResponse.success(result, usage, remainingUnits - usage);
    }
}
