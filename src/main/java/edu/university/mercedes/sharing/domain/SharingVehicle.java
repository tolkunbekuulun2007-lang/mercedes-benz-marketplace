package edu.university.mercedes.sharing.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "sharing_vehicles")
public class SharingVehicle {
    @Id private UUID id;
    @Column(name="model_name", nullable=false, length=140) private String modelName;
    @Column(nullable=false, length=20) private String generation;
    @Column(name="model_year", nullable=false) private int modelYear;
    @Column(nullable=false, length=80) private String city;
    @Column(nullable=false, length=30) private String transmission;
    @Column(nullable=false, length=30) private String category;
    @Column(name="hourly_rate", nullable=false, precision=12, scale=2) private BigDecimal hourlyRate;
    @Column(name="daily_rate", nullable=false, precision=12, scale=2) private BigDecimal dailyRate;
    @Column(nullable=false, length=3) private String currency;
    @Column(name="image_url", length=700) private String imageUrl;
    @Column(name="image_alt", nullable=false, length=200) private String imageAlt;
    @Column(nullable=false) private boolean available;
    @Column(name="with_driver", nullable=false) private boolean withDriver;
    @Column(name="without_driver", nullable=false) private boolean withoutDriver;
    @Column(name="driver_hourly_fee", nullable=false, precision=12, scale=2) private BigDecimal driverHourlyFee;
    @Column(name="custom_edition", nullable=false) private boolean customEdition;
    protected SharingVehicle() {}
    public UUID getId(){return id;} public String getModelName(){return modelName;} public String getGeneration(){return generation;}
    public int getModelYear(){return modelYear;} public String getCity(){return city;} public String getTransmission(){return transmission;}
    public String getCategory(){return category;} public BigDecimal getHourlyRate(){return hourlyRate;} public BigDecimal getDailyRate(){return dailyRate;}
    public String getCurrency(){return currency;} public String getImageUrl(){return imageUrl;} public String getImageAlt(){return imageAlt;}
    public boolean isAvailable(){return available;} public boolean isWithDriver(){return withDriver;} public boolean isWithoutDriver(){return withoutDriver;}
    public BigDecimal getDriverHourlyFee(){return driverHourlyFee;} public boolean isCustomEdition(){return customEdition;}
}
