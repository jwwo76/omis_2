package omis.service;

import omis.domain.UserAccount;
import omis.domain.Offer;
import java.util.List;

public interface SelectionStrategy {
    List<Offer> select(UserAccount user, List<Offer> offers);
}
