package edu.university.mercedes.sharing.domain;

import edu.university.mercedes.account.domain.UserAccount;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="sharing_bookings")
public class SharingBooking {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="vehicle_id", nullable=false) private SharingVehicle vehicle;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="user_id", nullable=false) private UserAccount user;
    @Column(name="start_at", nullable=false) private OffsetDateTime startAt;
    @Column(name="end_at", nullable=false) private OffsetDateTime endAt;
    @Column(name="pickup_location", nullable=false, length=240) private String pickupLocation;
    @Column(name="with_driver", nullable=false) private boolean withDriver;
    @Column(name="total_price", nullable=false, precision=14, scale=2) private BigDecimal totalPrice;
    @Column(nullable=false, length=3) private String currency;
    @Column(nullable=false, length=20) private String status;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    protected SharingBooking() {}
    public SharingBooking(SharingVehicle vehicle, UserAccount user, OffsetDateTime startAt, OffsetDateTime endAt,
                          String pickupLocation, boolean withDriver, BigDecimal totalPrice) {
        this.id=UUID.randomUUID(); this.vehicle=vehicle; this.user=user; this.startAt=startAt; this.endAt=endAt;
        this.pickupLocation=pickupLocation; this.withDriver=withDriver; this.totalPrice=totalPrice;
        this.currency=vehicle.getCurrency(); this.status="REQUESTED"; this.createdAt=Instant.now();
    }
    public void confirm(){if(!"REQUESTED".equals(status)) throw new IllegalStateException("Only requested bookings can be confirmed."); status="CONFIRMED";}
    public void cancel(){if(!"REQUESTED".equals(status)) throw new IllegalStateException("Only requested bookings can be cancelled."); status="CANCELLED";}
    public void reject(){if(!"REQUESTED".equals(status)) throw new IllegalStateException("Only requested bookings can be rejected."); status="REJECTED";}
    public UUID getId(){return id;} public SharingVehicle getVehicle(){return vehicle;} public UserAccount getUser(){return user;}
    public OffsetDateTime getStartAt(){return startAt;} public OffsetDateTime getEndAt(){return endAt;}
    public String getPickupLocation(){return pickupLocation;} public boolean isWithDriver(){return withDriver;}
    public BigDecimal getTotalPrice(){return totalPrice;} public String getCurrency(){return currency;}
    public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
}
