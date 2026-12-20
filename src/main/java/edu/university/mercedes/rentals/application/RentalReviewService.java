package edu.university.mercedes.rentals.application;

import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.account.persistence.UserAccountRepository;
import edu.university.mercedes.rentals.domain.RentalReview;
import edu.university.mercedes.rentals.persistence.*;
import edu.university.mercedes.rentals.domain.ReviewStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class RentalReviewService {
    private final RentalReviewRepository reviews; private final RentalVehicleRepository vehicles; private final UserAccountRepository users;
    public RentalReviewService(RentalReviewRepository reviews, RentalVehicleRepository vehicles, UserAccountRepository users) {
        this.reviews = reviews; this.vehicles = vehicles; this.users = users;
    }
    public List<RentalReview> published(UUID id) { return reviews.findByVehicleIdAndStatusOrderByCreatedAtDesc(id, ReviewStatus.PUBLISHED); }
    @Transactional public RentalReview create(Authentication auth, UUID id, short rating, String comment) {
        UserAccount user = user(auth);
        var vehicle = vehicles.findByIdAndActiveTrue(id).orElseThrow(() -> new IllegalArgumentException("Vehicle not found."));
        if (reviews.existsByVehicleIdAndUserId(id, user.getId())) throw new IllegalStateException("Review already submitted.");
        return reviews.save(new RentalReview(vehicle, user, rating, comment.trim()));
    }
    public List<RentalReview> pending(Authentication auth) { admin(auth); return reviews.findByStatusOrderByCreatedAtDesc(ReviewStatus.PENDING); }
    @Transactional public RentalReview moderate(Authentication auth, UUID id, boolean publish) {
        admin(auth); RentalReview review = reviews.findById(id).orElseThrow(() -> new IllegalArgumentException("Review not found."));
        review.moderate(publish); return review;
    }
    private UserAccount user(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) throw new AccessDeniedException("Sign in is required.");
        return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new AccessDeniedException("Account not found."));
    }
    private void admin(Authentication auth) { if (!user(auth).getRole().equals("ADMIN")) throw new AccessDeniedException("Administrator access is required."); }
}
