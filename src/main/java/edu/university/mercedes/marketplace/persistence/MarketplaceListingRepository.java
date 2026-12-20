package edu.university.mercedes.marketplace.persistence;

import edu.university.mercedes.marketplace.domain.ListingStatus;
import edu.university.mercedes.marketplace.domain.MarketplaceListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MarketplaceListingRepository extends JpaRepository<MarketplaceListing, UUID> {
    List<MarketplaceListing> findByStatusOrderByCreatedAtDesc(ListingStatus status);
    List<MarketplaceListing> findBySellerIdOrderByCreatedAtDesc(UUID sellerId);
    Optional<MarketplaceListing> findByIdAndStatus(UUID id, ListingStatus status);
    long countByStatus(ListingStatus status);
    boolean existsBySellerIdAndStatus(UUID sellerId, ListingStatus status);

    @Query("""
        select l from MarketplaceListing l where l.status = edu.university.mercedes.marketplace.domain.ListingStatus.VERIFIED
        and (:q is null or lower(l.modelName) like :q or lower(l.city) like :q)
        and (:city is null or lower(l.city) = :city)
        and (:minPrice is null or l.price >= :minPrice) and (:maxPrice is null or l.price <= :maxPrice)
        and (:year is null or l.year = :year)
        """)
    List<MarketplaceListing> search(@Param("q") String query, @Param("city") String city,
        @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice,
        @Param("year") Integer year, Sort sort);
}
