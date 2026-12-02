package omis.service;

import omis.domain.*;
import java.util.Map;

public class ProviderRouter implements AiGateway {
    private final Map<Provider, AiGateway> gateways;

    public ProviderRouter(Map<Provider, AiGateway> gateways) {
        if (gateways.isEmpty()) throw new IllegalArgumentException("At least one gateway is required.");
        this.gateways = Map.copyOf(gateways);
    }

    @Override
    public ModelResponse executeRequest(AccessOrder order, String text, int remainingUnits) {
        return selectGateway(order.getOffer().getModel().getProvider()).executeRequest(order, text, remainingUnits);
    }

    public AiGateway selectGateway(Provider provider) {
        AiGateway gateway = gateways.get(provider);
        if (gateway == null) throw new ScenarioException("Шлюз выбранного провайдера недоступен.");
        return gateway;
    }
}
