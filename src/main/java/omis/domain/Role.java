package omis.domain;

import jakarta.persistence.Converter;

public enum Role implements DatabaseEnum {
    PARTICIPANT("УЧАСТНИК", "Покупатель и продавец"),
    ADMINISTRATOR("АДМИНИСТРАТОР", "Администратор");

    private final String databaseCode;
    private final String label;

    Role(String databaseCode, String label) {
        this.databaseCode = databaseCode;
        this.label = label;
    }

    @Override
    public String databaseCode() { return databaseCode; }

    public String getLabel() { return label; }

    @Converter
    public static final class JpaConverter extends EnumCodeConverter<Role> {
        public JpaConverter() { super(values()); }
    }
}
