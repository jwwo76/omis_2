package omis.service;

import omis.domain.AccessOrder;
import omis.domain.ModelResponse;

public interface AiGateway {
    ModelResponse executeRequest(AccessOrder order, String text, int remainingUnits);
}
