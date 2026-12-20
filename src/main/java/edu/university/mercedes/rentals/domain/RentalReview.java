package edu.university.mercedes.rentals.domain;

import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.rentals.domain.ReviewStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "rental_reviews")
public class RentalReview {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "vehicle_id") private RentalVehicle vehicle;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "user_id") private UserAccount user;
    @Column(nullable = false) private short rating;
    @Column(nullable = false, length = 2000) private String comment;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ReviewStatus status;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected RentalReview() { }
    public RentalReview(RentalVehicle vehicle, UserAccount user, short rating, String comment) {
        this.id = UUID.randomUUID(); this.vehicle = vehicle; this.user = user; this.rating = rating;
        this.comment = comment; this.status = ReviewStatus.PENDING; this.createdAt = Instant.now();
    }
    public void moderate(boolean publish) { status = publish ? ReviewStatus.PUBLISHED : ReviewStatus.REJECTED; }
    public UUID getId() { return id; } public RentalVehicle getVehicle() { return vehicle; }
    public UserAccount getUser() { return user; } public short getRating() { return rating; }
    public String getComment() { return comment; } public Instant getCreatedAt() { return createdAt; }
}
