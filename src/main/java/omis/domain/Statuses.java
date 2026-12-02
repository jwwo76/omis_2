package omis.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** The database codes preserve compatibility with the first schema. */
public final class Statuses {
    private Statuses() {}

    public enum OfferStatus implements DatabaseEnum {
        PENDING_REVIEW("НА_ПРОВЕРКЕ", "На проверке"),
        PUBLISHED("ОПУБЛИКОВАНО", "Опубликовано"),
        REJECTED("ОТКЛОНЕНО", "Отклонено");

        private final String databaseCode;
        private final String label;

        OfferStatus(String databaseCode, String label) {
            this.databaseCode = databaseCode;
            this.label = label;
        }

        @Override
        public String databaseCode() { return databaseCode; }

        public String getLabel() { return label; }

        @Converter
        public static final class JpaConverter extends EnumCodeConverter<OfferStatus> {
            public JpaConverter() { super(values()); }
        }
    }

    public enum OrderStatus implements DatabaseEnum {
        AWAITING_PAYMENT("ОЖИДАЕТ_ОПЛАТЫ", "Ожидает оплаты"),
        ACTIVE("АКТИВЕН", "Активен"),
        EXPIRED("ИСТЁК", "Срок истёк"),
        DEPLETED("ИСЧЕРПАН", "Объём исчерпан"),
        CANCELED("ОТМЕНЁН", "Отменён");

        private final String databaseCode;
        private final String label;

        OrderStatus(String databaseCode, String label) {
            this.databaseCode = databaseCode;
            this.label = label;
        }

        @Override
        public String databaseCode() { return databaseCode; }

        public String getLabel() { return label; }

        @Converter
        public static final class JpaConverter extends EnumCodeConverter<OrderStatus> {
            public JpaConverter() { super(values()); }
        }
    }

    public enum PaymentStatus implements DatabaseEnum {
        PENDING("ОЖИДАЕТ", "Ожидает оплаты"),
        CONFIRMED("ПОДТВЕРЖДЁН", "Подтверждён"),
        CANCELED("ОТМЕНЁН", "Отменён");

        private final String databaseCode;
        private final String label;

        PaymentStatus(String databaseCode, String label) {
            this.databaseCode = databaseCode;
            this.label = label;
        }

        @Override
        public String databaseCode() { return databaseCode; }

        public String getLabel() { return label; }

        @Converter
        public static final class JpaConverter extends EnumCodeConverter<PaymentStatus> {
            public JpaConverter() { super(values()); }
        }
    }

    public enum PayoutStatus implements DatabaseEnum {
        CREDITED("НАЧИСЛЕНА", "Начислена");

        private final String databaseCode;
        private final String label;

        PayoutStatus(String databaseCode, String label) {
            this.databaseCode = databaseCode;
            this.label = label;
        }

        @Override
        public String databaseCode() { return databaseCode; }

        public String getLabel() { return label; }

        @Converter
        public static final class JpaConverter extends EnumCodeConverter<PayoutStatus> {
            public JpaConverter() { super(values()); }
        }
    }

    public enum RequestStatus implements DatabaseEnum {
        COMPLETED("ВЫПОЛНЕН", "Выполнен");

        private final String databaseCode;
        private final String label;

        RequestStatus(String databaseCode, String label) {
            this.databaseCode = databaseCode;
            this.label = label;
        }

        @Override
        public String databaseCode() { return databaseCode; }

        public String getLabel() { return label; }

        @Converter
        public static final class JpaConverter extends EnumCodeConverter<RequestStatus> {
            public JpaConverter() { super(values()); }
        }
    }

    public enum ResourceStatus implements DatabaseEnum {
        AVAILABLE("ДОСТУПЕН", "доступен для публикации"),
        PROHIBITED("ЗАПРЕЩЁН", "предоставление доступа запрещено");

        private final String databaseCode;
        private final String label;

        ResourceStatus(String databaseCode, String label) {
            this.databaseCode = databaseCode;
            this.label = label;
        }

        @Override
        public String databaseCode() { return databaseCode; }

        public String getLabel() { return label; }

        @Converter
        public static final class JpaConverter extends EnumCodeConverter<ResourceStatus> {
            public JpaConverter() { super(values()); }
        }
    }

    public enum SupportCaseStatus implements DatabaseEnum {
        OPEN("ОТКРЫТО", "Открыто"),
        REVIEWED("РАССМОТРЕНО", "Рассмотрено");

        private final String databaseCode;
        private final String label;

        SupportCaseStatus(String databaseCode, String label) {
            this.databaseCode = databaseCode;
            this.label = label;
        }

        @Override
        public String databaseCode() { return databaseCode; }

        public String getLabel() { return label; }

        @Converter
        public static final class JpaConverter extends EnumCodeConverter<SupportCaseStatus> {
            public JpaConverter() { super(values()); }
        }
    }
}

interface DatabaseEnum {
    String databaseCode();
}

abstract class EnumCodeConverter<E extends Enum<E> & DatabaseEnum> implements AttributeConverter<E, String> {
    private final E[] values;

    protected EnumCodeConverter(E[] values) {
        this.values = values;
    }

    @Override
    public String convertToDatabaseColumn(E value) {
        return value == null ? null : value.databaseCode();
    }

    @Override
    public E convertToEntityAttribute(String code) {
        if (code == null) return null;
        for (E value : values) {
            if (value.databaseCode().equals(code)) return value;
        }
        throw new IllegalArgumentException("Unknown database enum code: " + code);
    }
}
