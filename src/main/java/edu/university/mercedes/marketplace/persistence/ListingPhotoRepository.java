package edu.university.mercedes.marketplace.persistence;

import edu.university.mercedes.marketplace.domain.ListingPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface ListingPhotoRepository extends JpaRepository<ListingPhoto, UUID> {
    long countByListingId(UUID listingId);
    @Query("select p.id from ListingPhoto p where p.listing.id = :id order by p.createdAt")
    List<UUID> photoIds(@Param("id") UUID listingId);
}
