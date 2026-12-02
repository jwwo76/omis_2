package omis.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record Preferences(UUID model, BigDecimal budget, int units) {}
