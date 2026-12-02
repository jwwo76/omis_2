package omis.storage;

import omis.domain.Statuses.OfferStatus;
import omis.domain.Statuses.OrderStatus;
import omis.domain.Statuses.ResourceStatus;
import omis.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class Data {
    private Data() {}

    public interface Users extends JpaRepository<UserAccount, UUID> {
        Optional<UserAccount> findByEmail(String email);
    }

    public interface Models extends JpaRepository<AiModel, UUID> {
        @Query("select m from AiModel m order by m.name")
        List<AiModel> list();
    }

    public interface Resources extends JpaRepository<Resource, UUID> {
        @Query("select r from Resource r where r.owner.id = :owner order by r.model.name, r.id")
        List<Resource> findByOwner(UUID owner);
    }

    public interface Offers extends JpaRepository<Offer, UUID> {
        @Query("""
                select p from Offer p
                where p.status = :status and p.resource.status = :resourceStatus
                and p.resource.availableUnits >= p.saleUnits
                order by p.durationDays, p.price desc, p.id
                """)
        List<Offer> findActive(OfferStatus status, ResourceStatus resourceStatus);

        @Query("select p from Offer p where p.resource.owner.id = :owner order by p.resource.model.name")
        List<Offer> findByOwner(UUID owner);

        @Query("select p from Offer p where p.status = :status order by p.resource.model.name")
        List<Offer> findByStatus(OfferStatus status);
    }

    public interface Orders extends JpaRepository<AccessOrder, UUID> {
        @Query("select z from AccessOrder z where z.buyer.id = :buyer order by z.createdAt desc, z.id")
        List<AccessOrder> findByBuyer(UUID buyer);

        @Query("""
                select z from AccessOrder z where z.offer.resource.owner.id = :seller
                and z.payout is not null order by z.createdAt desc, z.id
                """)
        List<AccessOrder> findBySeller(UUID seller);

        @Query("""
                select z from AccessOrder z where z.buyer.id = :userId
                or (z.offer.resource.owner.id = :userId and z.payout is not null)
                order by z.createdAt desc, z.id
                """)
        List<AccessOrder> findRelatedTo(UUID userId);

        @Query("""
                select z.id from AccessOrder z where (z.status = :active and z.expiresAt <= :now)
                or (z.status = :awaitingPayment and z.createdAt <= :reservationCutoff)
                """)
        List<UUID> findExpired(OrderStatus active, OrderStatus awaitingPayment, Instant now, Instant reservationCutoff);
    }

    public interface Requests extends JpaRepository<ModelRequest, UUID> {
        @Query("select q from ModelRequest q where q.order.id = :order order by q.requestedAt, q.id")
        List<ModelRequest> findByOrder(UUID order);
    }

    public interface SupportCases extends JpaRepository<SupportCase, UUID> {
        @Query("select a from SupportCase a order by a.createdAt desc, a.id")
        List<SupportCase> findLatest();

        @Query("select a from SupportCase a where a.author.id = :author order by a.createdAt desc, a.id")
        List<SupportCase> findByAuthor(UUID author);
    }

    public interface Ratings extends JpaRepository<Rating, UUID> {
        @Query("select o from Rating o where o.order.id = :order")
        Optional<Rating> findByOrder(UUID order);
    }
}
