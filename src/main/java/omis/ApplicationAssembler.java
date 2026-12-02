package omis;

import omis.domain.Provider;
import omis.service.*;
import omis.storage.Data;
import omis.storage.OrderRepository;
import omis.storage.OfferRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.util.Map;

@Configuration
@EnableScheduling
@EnableJpaRepositories(basePackageClasses = Data.class, considerNestedRepositories = true)
public class ApplicationAssembler {
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public ApplicationRunner assemble(DemoData data) {
        return args -> data.initialize();
    }

    @Bean
    public OfferCatalog catalog(OfferRepository offers, OrderRepository orders) {
        var analysis = new PurchaseHistoryAnalysis(orders);
        SelectionStrategy strategy = new PurchaseHistorySelection(analysis, new DefaultSelection());
        return new OfferCatalog(offers, strategy);
    }

    @Bean
    public AiGateway aiGateway() {
        return new ProviderRouter(Map.of(
                Provider.TRAINING, new TrainingAiGateway(),
                Provider.ALTERNATIVE, new NewProviderAdapter()));
    }

    @Bean
    public RequestController requestController(OrderRepository orders, AiGateway gateway,
                                                  UsageService usageService, Clock clock) {
        return new RequestController(orders, gateway, usageService, clock);
    }

    @Bean
    public RatingService ratings(Data.Ratings ratings, OrderRepository orders, Clock clock) {
        return new RatingService(ratings, orders, clock);
    }

    @Bean
    public DisputeService disputes(Data.SupportCases cases, SupportService service, OrderRepository orders, Clock clock) {
        return new DisputeService(cases, service, orders, clock);
    }
}
