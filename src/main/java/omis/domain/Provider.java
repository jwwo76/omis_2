package omis.domain;

import jakarta.persistence.Converter;

public enum Provider implements DatabaseEnum {
    TRAINING("УЧЕБНЫЙ", "учебный шлюз"),
    ALTERNATIVE("АЛЬТЕРНАТИВНЫЙ", "тестовый провайдер");

    private final String databaseCode;
    private final String label;

    Provider(String databaseCode, String label) {
        this.databaseCode = databaseCode;
        this.label = label;
    }

    @Override
    public String databaseCode() { return databaseCode; }

    public String getLabel() { return label; }

    @Converter
    public static final class JpaConverter extends EnumCodeConverter<Provider> {
        public JpaConverter() { super(values()); }
    }
}
