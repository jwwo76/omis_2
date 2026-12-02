package omis.service;

import omis.domain.*;
import omis.storage.Data;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AccountService {
    private final Data.Users users;
    private final PasswordEncoder encoder;

    public AccountService(Data.Users users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public UserAccount find(String email) {
        return users.findByEmail(normalize(email))
                .orElseThrow(() -> new ScenarioException("Пользователь не найден."));
    }

    @Transactional
    public void register(String name, String email, String password) {
        String address = normalize(email);
        String displayName = SupportService.requireText(name, 80, "имя");
        if (address.length() > 254 || !address.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ScenarioException("Введите корректный адрес электронной почты.");
        }
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ScenarioException("Пароль должен содержать не менее 8 символов и не более 72 байт.");
        }
        try {
            users.saveAndFlush(new UserAccount(displayName, address, Role.PARTICIPANT, encoder.encode(password)));
        } catch (DataIntegrityViolationException duplicate) {
            throw new ScenarioException("Этот адрес электронной почты уже зарегистрирован.");
        }
    }

    @Transactional
    public void setPersonalized(String email, boolean enabled) {
        find(email).setPersonalized(enabled);
    }

    public static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
