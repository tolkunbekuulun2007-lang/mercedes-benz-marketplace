package edu.university.mercedes.marketplace.domain;

import java.math.BigDecimal;

public record ListingData(String modelName, int year, int mileageKm, BigDecimal price,
                          String city, String description, String imageUrl, Integer engineCc,
                          FuelType fuelType, Transmission transmission, Drivetrain drivetrain,
                          VehicleCondition vehicleCondition, String bodyType) {
    public ListingData(String modelName, int year, int mileageKm, BigDecimal price, String city,
                       String description, String imageUrl, Integer engineCc, FuelType fuelType,
                       Transmission transmission, Drivetrain drivetrain, VehicleCondition vehicleCondition) {
        this(modelName, year, mileageKm, price, city, description, imageUrl, engineCc, fuelType,
                transmission, drivetrain, vehicleCondition, "UNKNOWN");
    }
}
