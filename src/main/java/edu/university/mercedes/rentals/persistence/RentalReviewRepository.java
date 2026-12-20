package edu.university.mercedes.rentals.persistence;

import edu.university.mercedes.rentals.domain.RentalReview;
import edu.university.mercedes.rentals.domain.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface RentalReviewRepository extends JpaRepository<RentalReview, UUID> {
    List<RentalReview> findByVehicleIdAndStatusOrderByCreatedAtDesc(UUID vehicleId, ReviewStatus status);
    List<RentalReview> findByStatusOrderByCreatedAtDesc(ReviewStatus status);
    boolean existsByVehicleIdAndUserId(UUID vehicleId, UUID userId);
}
