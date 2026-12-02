package omis.domain;

public record CheckResult(boolean allowed, String reason) {
    public static CheckResult success() { return new CheckResult(true, null); }
    public static CheckResult denied(String reason) { return new CheckResult(false, reason); }
}
