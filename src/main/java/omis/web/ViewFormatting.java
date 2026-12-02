package omis.web;

import omis.domain.AccessOrder;
import omis.domain.Dispute;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Component("fmt")
public class ViewFormatting {
    public String units(int number) {
        return String.format(java.util.Locale.US, "%,d", number).replace(',', ' ');
    }

    public String price(BigDecimal price) {
        return price.stripTrailingZeros().toPlainString().replace('.', ',') + " BYN";
    }

    public String days(long days) {
        long lastDigit = days % 10;
        long lastTwoDigits = days % 100;
        if (lastTwoDigits >= 11 && lastTwoDigits <= 14) return days + " дней";
        if (lastDigit == 1) return days + " день";
        if (lastDigit >= 2 && lastDigit <= 4) return days + " дня";
        return days + " дней";
    }

    public String expires(Instant expiresAt, Instant now) {
        if (expiresAt == null) return "После оплаты";
        if (!expiresAt.isAfter(now)) return "Срок истёк";
        long minutes = Duration.between(now, expiresAt).toMinutes();
        if (minutes >= 1440) return "через " + days(minutes / 1440);
        if (minutes >= 60) return "через " + (minutes / 60) + " ч";
        return minutes > 0 ? "через " + minutes + " мин" : "менее минуты";
    }

    public String status(AccessOrder order, Instant now) {
        return order.statusAt(now).getLabel();
    }

    public boolean isDispute(Object supportCase) { return supportCase instanceof Dispute; }
}
