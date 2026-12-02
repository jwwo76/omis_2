package omis.service;

import omis.domain.UserAccount;
import omis.domain.Offer;
import java.util.List;

public class DefaultSelection implements SelectionStrategy {
    @Override
    public List<Offer> select(UserAccount user, List<Offer> offers) {
        return List.copyOf(offers);
    }
}
