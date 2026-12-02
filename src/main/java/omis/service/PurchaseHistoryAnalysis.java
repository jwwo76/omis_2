package omis.service;

import omis.domain.Statuses.PaymentStatus;
import omis.domain.*;
import omis.storage.OrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.UUID;

public class PurchaseHistoryAnalysis {
    private final OrderRepository orders;

    public PurchaseHistoryAnalysis(OrderRepository orders) {
        this.orders = orders;
    }

    public Preferences determinePreferences(UserAccount user) {
        var history = orders.findByBuyer(user).stream()
                .filter(order -> order.getPayment().getStatus() == PaymentStatus.CONFIRMED)
                .toList();
        if (history.isEmpty()) return new Preferences(null, null, 0);

        var frequencies = new LinkedHashMap<UUID, Integer>();
        BigDecimal amount = BigDecimal.ZERO;
        long units = 0;
        for (AccessOrder order : history) {
            frequencies.merge(order.getOffer().getModel().getId(), 1, Integer::sum);
            amount = amount.add(order.getPayment().getAmount());
            units += order.getPurchasedUnits();
        }
        UUID model = null;
        int mostFrequent = 0;
        for (var entry : frequencies.entrySet()) {
            if (entry.getValue() > mostFrequent) {
                model = entry.getKey();
                mostFrequent = entry.getValue();
            }
        }
        return new Preferences(model, amount.divide(BigDecimal.valueOf(history.size()), 2, RoundingMode.HALF_UP),
                (int) (units / history.size()));
    }
}
