package omis.domain;

public record ModelResponse(String answer, int usage, int remainingUnits, String denialReason) {
    public static ModelResponse success(String answer, int usage, int remainingUnits) {
        return new ModelResponse(answer, usage, remainingUnits, null);
    }

    public static ModelResponse denied(String reason) {
        return new ModelResponse(null, 0, 0, reason);
    }
}
