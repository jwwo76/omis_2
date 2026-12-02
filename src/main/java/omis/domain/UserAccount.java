package omis.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class UserAccount {
    @Id
    private UUID id = UUID.randomUUID();
    @Column(name = "display_name", nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Convert(converter = Role.JpaConverter.class) @Column(name = "account_role", nullable = false)
    private Role role;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Column(name = "personalized", nullable = false)
    private boolean personalized;

    protected UserAccount() {}

    public UserAccount(String name, String email, Role role, String passwordHash) {
        this.name = name;
        this.email = email;
        this.role = role;
        this.passwordHash = passwordHash;
    }

    public String passwordHash() { return passwordHash; }

    public void setPersonalized(boolean enabled) {
        personalized = enabled;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public boolean isPersonalized() { return personalized; }
}
