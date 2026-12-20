package edu.university.mercedes.rentals.domain;

import edu.university.mercedes.account.domain.UserAccount;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="rental_bookings")
public class RentalBooking {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="vehicle_id",nullable=false) private RentalVehicle vehicle;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="user_id",nullable=false) private UserAccount user;
    @Column(name="start_date",nullable=false) private LocalDate startDate;
    @Column(name="end_date",nullable=false) private LocalDate endDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private BookingStatus status;
    @Column(name="total_price",nullable=false,precision=14,scale=2) private BigDecimal totalPrice;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Column(name="delivery_requested",nullable=false) private boolean deliveryRequested;
    @Column(name="delivery_fee",nullable=false,precision=12,scale=2) private BigDecimal deliveryFee;
    protected RentalBooking(){}
    public RentalBooking(RentalVehicle vehicle,UserAccount user,LocalDate start,LocalDate end,boolean deliveryRequested){this.id=UUID.randomUUID();this.vehicle=vehicle;this.user=user;this.startDate=start;this.endDate=end;this.status=BookingStatus.REQUESTED;this.deliveryRequested=deliveryRequested;this.deliveryFee=deliveryRequested?vehicle.getDeliveryFee():BigDecimal.ZERO;this.totalPrice=vehicle.quote(java.time.temporal.ChronoUnit.DAYS.between(start,end)).add(deliveryFee);this.createdAt=Instant.now();}
    public void cancel(){if(status!=BookingStatus.REQUESTED)throw new IllegalStateException("Only a requested booking can be cancelled.");status=BookingStatus.CANCELLED;}
    public void confirm(){if(status!=BookingStatus.REQUESTED)throw new IllegalStateException("Only a requested booking can be confirmed.");status=BookingStatus.CONFIRMED;}
    public UUID getId(){return id;} public RentalVehicle getVehicle(){return vehicle;} public UserAccount getUser(){return user;} public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public BookingStatus getStatus(){return status;} public BigDecimal getTotalPrice(){return totalPrice;}
    public boolean isDeliveryRequested(){return deliveryRequested;} public BigDecimal getDeliveryFee(){return deliveryFee;}
    @PrePersist @PreUpdate private void touch(){updatedAt=Instant.now();}
}
