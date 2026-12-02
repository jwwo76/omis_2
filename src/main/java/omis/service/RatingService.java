package omis.service;

import omis.domain.*;
import omis.storage.Data;
import omis.storage.OrderRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;

public class RatingService {
    private final Data.Ratings ratings;
    private final OrderRepository orders;
    private final Clock clock;

    public RatingService(Data.Ratings ratings, OrderRepository orders, Clock clock) {
        this.ratings = ratings;
        this.orders = orders;
        this.clock = clock;
    }

    @Transactional
    public Rating createRating(AccessOrder order, UserAccount author, int score) {
        AccessOrder current = orders.lock(order.getId());
        if (!current.getBuyer().getId().equals(author.getId()) || !current.isCompleted(clock.instant())) {
            throw new ScenarioException("Оценить можно свою завершённую покупку.");
        }
        if (score < 1 || score > 5) throw new ScenarioException("Выберите оценку от 1 до 5.");
        if (findByOrder(current).isPresent()) throw new ScenarioException("У этой покупки уже есть оценка.");
        return ratings.save(new Rating(current, author, score));
    }

    public Optional<Rating> findByOrder(AccessOrder order) {
        return ratings.findByOrder(order.getId());
    }
}
