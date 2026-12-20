package edu.university.mercedes.marketplace.domain;

import edu.university.mercedes.account.domain.UserAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "marketplace_listings")
public class MarketplaceListing {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "seller_id", nullable = false) private UserAccount seller;
    @Column(name = "model_name", nullable = false, length = 100) private String modelName;
    @Column(nullable = false) private int year;
    @Column(name = "mileage_km", nullable = false) private int mileageKm;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal price;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false, length = 80) private String city;
    @Column(nullable = false, columnDefinition = "text") private String description;
    @Column(name = "image_url", length = 500) private String imageUrl;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ListingStatus status;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "engine_cc") private Integer engineCc;
    @Enumerated(EnumType.STRING) @Column(name = "fuel_type", nullable = false, length = 30) private FuelType fuelType;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private Transmission transmission;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private Drivetrain drivetrain;
    @Enumerated(EnumType.STRING) @Column(name = "vehicle_condition", nullable = false, length = 30) private VehicleCondition vehicleCondition;
    @Column(name = "body_type", nullable = false, length = 40) private String bodyType;
    @Column(name = "verified_at") private Instant verifiedAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "verified_by") private UserAccount verifiedBy;

    protected MarketplaceListing() { }

    public MarketplaceListing(UserAccount seller, String modelName, int year, int mileageKm, BigDecimal price,
                              String currency, String city, String description, String imageUrl) {
        this.id = UUID.randomUUID(); this.seller = seller; this.modelName = modelName; this.year = year;
        this.mileageKm = mileageKm; this.price = price; this.currency = currency; this.city = city;
        this.description = description; this.imageUrl = imageUrl; this.status = ListingStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
        this.fuelType = FuelType.UNKNOWN; this.transmission = Transmission.UNKNOWN;
        this.drivetrain = Drivetrain.UNKNOWN; this.vehicleCondition = VehicleCondition.UNKNOWN; this.bodyType = "UNKNOWN";
    }

    public MarketplaceListing(UserAccount seller, ListingData data) {
        this(seller, data.modelName().trim(), data.year(), data.mileageKm(), data.price(), "KGS",
                data.city().trim(), data.description().trim(), data.imageUrl());
        applySpecifications(data);
    }

    public void update(ListingData data) {
        modelName = data.modelName().trim(); year = data.year(); mileageKm = data.mileageKm();
        price = data.price(); city = data.city().trim(); description = data.description().trim();
        imageUrl = data.imageUrl(); applySpecifications(data);
        status = ListingStatus.PENDING; verifiedAt = null; verifiedBy = null; updatedAt = Instant.now();
    }

    private void applySpecifications(ListingData data) {
        engineCc = data.engineCc();
        fuelType = data.fuelType() == null ? FuelType.UNKNOWN : data.fuelType();
        transmission = data.transmission() == null ? Transmission.UNKNOWN : data.transmission();
        drivetrain = data.drivetrain() == null ? Drivetrain.UNKNOWN : data.drivetrain();
        vehicleCondition = data.vehicleCondition() == null ? VehicleCondition.UNKNOWN : data.vehicleCondition();
        bodyType = data.bodyType() == null || data.bodyType().isBlank() ? "UNKNOWN" : data.bodyType().trim().toUpperCase();
    }

    public void archive() { status = ListingStatus.ARCHIVED; updatedAt = Instant.now(); }
    public void markSold() {
        if (status != ListingStatus.VERIFIED) throw new IllegalStateException("Only verified listings can be marked sold.");
        status = ListingStatus.SOLD; updatedAt = Instant.now();
    }
    public void requestReview() { status = ListingStatus.PENDING; verifiedAt = null; verifiedBy = null; updatedAt = Instant.now(); }

    public void verify(UserAccount reviewer) { this.status = ListingStatus.VERIFIED; this.verifiedBy = reviewer; this.verifiedAt = Instant.now(); }
    public void reject(UserAccount reviewer) { this.status = ListingStatus.REJECTED; this.verifiedBy = reviewer; this.verifiedAt = Instant.now(); }
    public UUID getId() { return id; }
    public UserAccount getSeller() { return seller; }
    public String getModelName() { return modelName; }
    public int getYear() { return year; }
    public int getMileageKm() { return mileageKm; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
    public String getCity() { return city; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public ListingStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Integer getEngineCc() { return engineCc; }
    public FuelType getFuelType() { return fuelType; }
    public Transmission getTransmission() { return transmission; }
    public Drivetrain getDrivetrain() { return drivetrain; }
    public VehicleCondition getVehicleCondition() { return vehicleCondition; }
    public String getBodyType() { return bodyType; }
}
