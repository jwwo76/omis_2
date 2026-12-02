package omis.service;

import omis.domain.*;
import java.util.Comparator;
import java.util.List;

public class PurchaseHistorySelection implements SelectionStrategy {
    private final PurchaseHistoryAnalysis analysis;
    private final DefaultSelection defaultSelection;

    public PurchaseHistorySelection(PurchaseHistoryAnalysis analysis, DefaultSelection defaultSelection) {
        this.analysis = analysis;
        this.defaultSelection = defaultSelection;
    }

    @Override
    public List<Offer> select(UserAccount user, List<Offer> offers) {
        if (user == null || !user.isPersonalized()) return defaultSelection.select(user, offers);
        Preferences preferences = analysis.determinePreferences(user);
        if (preferences.model() == null) return defaultSelection.select(user, offers);
        return offers.stream()
                .sorted(Comparator.<Offer, Boolean>comparing(offer -> !offer.getModel().getId().equals(preferences.model()))
                        .thenComparing(offer -> offer.getPrice().compareTo(preferences.budget()) > 0)
                        .thenComparingInt(offer -> Math.abs(offer.getSaleUnits() - preferences.units())))
                .toList();
    }
}
