package edu.university.mercedes.marketplace.persistence;
import edu.university.mercedes.marketplace.domain.MarketplaceInquiry;import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.jpa.repository.Query;import org.springframework.data.repository.query.Param;import java.util.List;import java.util.UUID;
public interface MarketplaceInquiryRepository extends JpaRepository<MarketplaceInquiry,UUID>{
 @Query("select i from MarketplaceInquiry i where i.listing.seller.id=:seller order by i.createdAt desc") List<MarketplaceInquiry> inbox(@Param("seller") UUID sellerId);
}
