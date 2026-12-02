package omis;

import omis.domain.*;
import omis.service.TrainingAiGateway;
import omis.storage.Data;
import omis.storage.RequestRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DemoData {
    public static final String DEMO_PASSWORD = "demo1234";
    private final Data.Users users;
    private final Data.Models models;
    private final Data.Resources resources;
    private final Data.Offers offers;
    private final Data.Orders orders;
    private final RequestRepository requests;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final boolean demo;
    private final String adminPassword;

    public DemoData(Data.Users users, Data.Models models, Data.Resources resources,
                                  Data.Offers offers, Data.Orders orders, RequestRepository requests,
                                  PasswordEncoder encoder, Clock clock, @Value("${omis.demo}") boolean demo,
                                  @Value("${omis.admin.password}") String adminPassword) {
        this.users = users;
        this.models = models;
        this.resources = resources;
        this.offers = offers;
        this.orders = orders;
        this.requests = requests;
        this.encoder = encoder;
        this.clock = clock;
        this.demo = demo;
        this.adminPassword = adminPassword;
    }

    @Transactional
    public void initialize() {
        Map<String, AiModel> modelsByName = models.findAll().stream()
                .collect(Collectors.toMap(AiModel::getName, Function.identity()));
        AiModel gpt = ensureModel(modelsByName, "GPT-4o", Provider.TRAINING, "Текст и код",
                "Ответы на вопросы, помощь с кодом,\nкраткие сводки и генерация текста.");
        AiModel claude = ensureModel(modelsByName, "Claude 3.5", Provider.TRAINING, "Анализ документов",
                "Анализ документов, выделение основных мыслей и краткие сводки.");
        AiModel gemini = ensureModel(modelsByName, "Gemini Pro", Provider.TRAINING, "Текст и изображения",
                "Работа с текстом и описаниями изображений.");
        ensureModel(modelsByName, "Mistral", Provider.ALTERNATIVE, "Текст и код",
                "Ответы и сводки через альтернативный тестовый шлюз.");

        if (users.findByEmail("admin@omis.local").isEmpty() && (demo || !adminPassword.isBlank())) {
            String password = adminPassword.isBlank() ? DEMO_PASSWORD : adminPassword;
            if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("OMIS_ADMIN_PASSWORD must contain at least 8 characters and at most 72 UTF-8 bytes.");
            }
            ensureAccount("Администратор", "admin@omis.local", Role.ADMINISTRATOR, password);
        }
        if (!demo || users.findByEmail("seller@omis.local").isPresent()) return;

        UserAccount buyer = ensureAccount("Покупатель", "buyer@omis.local", Role.PARTICIPANT, DEMO_PASSWORD);
        UserAccount seller = ensureAccount("Продавец", "seller@omis.local", Role.PARTICIPANT, DEMO_PASSWORD);
        UserAccount marketplace = ensureAccount("Учебная площадка", "market@omis.local", Role.PARTICIPANT,
                java.util.UUID.randomUUID().toString());
        Resource resource = resources.save(new Resource(seller, gpt, 54_000, true));
        Offer gptOffer = publishOffer(resource, 12_000, 18, 14);
        publishOffer(resources.save(new Resource(marketplace, claude, 64_000, true)), 8_000, 16, 14);
        publishOffer(resources.save(new Resource(marketplace, gemini, 80_000, true)), 10_000, 20, 30);

        resource.reserve(12_000);
        var createdAt = clock.instant().minus(2, ChronoUnit.DAYS).plusSeconds(120);
        AccessOrder order = new AccessOrder(buyer, gptOffer, createdAt);
        order.activate(createdAt, gptOffer.getPrice());
        order.debitUnits(2_800);
        AccessOrder savedOrder = orders.save(order);
        requests.saveRequest(savedOrder, "Составь краткий план проекта.", TrainingAiGateway.PROJECT_PLAN, 2_800);
    }

    private AiModel ensureModel(Map<String, AiModel> modelsByName, String name, Provider provider,
                           String task, String description) {
        return modelsByName.computeIfAbsent(name, key -> models.save(new AiModel(key, provider, task, description)));
    }

    private UserAccount ensureAccount(String name, String email, Role role, String password) {
        return users.findByEmail(email).orElseGet(
                () -> users.save(new UserAccount(name, email, role, encoder.encode(password))));
    }

    private Offer publishOffer(Resource resource, int units, int price, int durationDays) {
        Offer offer = new Offer(resource, units, BigDecimal.valueOf(price), durationDays);
        offer.completeReview(CheckResult.success());
        return offers.save(offer);
    }
}
