package edu.university.mercedes.marketplace.web;

import edu.university.mercedes.marketplace.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ListingRequest(
        @NotBlank @Size(max = 100) String modelName,
        @Min(1950) @Max(2100) int year,
        @Min(0) int mileageKm,
        @NotNull @DecimalMin("1.00") @Digits(integer = 12, fraction = 2) BigDecimal price,
        @NotBlank @Size(max = 80) String city,
        @NotBlank @Size(min = 20, max = 3000) String description,
        @Pattern(regexp = "^https://[^\\s]+$") @Size(max = 500) String imageUrl,
        @Min(0) @Max(100000) Integer engineCc,
        FuelType fuelType, Transmission transmission, Drivetrain drivetrain, VehicleCondition vehicleCondition,
        @Pattern(regexp = "^(SEDAN|SUV|COUPE|CONVERTIBLE|WAGON|VAN|OTHER|UNKNOWN)?$") String bodyType) {
    public ListingData toData() {
        return new ListingData(modelName, year, mileageKm, price, city, description, imageUrl, engineCc,
                fuelType, transmission, drivetrain, vehicleCondition, bodyType);
    }
}
