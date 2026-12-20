package edu.university.mercedes.marketplace.web;

import edu.university.mercedes.marketplace.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ListingResponse(UUID id, String modelName, int year, int mileageKm, BigDecimal price, String currency,
                              String city, String description, String imageUrl, String status, String sellerName,
                              Instant createdAt, Integer engineCc, FuelType fuelType, Transmission transmission,
                              Drivetrain drivetrain, VehicleCondition vehicleCondition, List<String> photoUrls,
                              Instant updatedAt, UUID sellerId, String bodyType) {
    public static ListingResponse from(MarketplaceListing listing, List<String> photoUrls) {
        return new ListingResponse(listing.getId(), listing.getModelName(), listing.getYear(), listing.getMileageKm(),
                listing.getPrice(), listing.getCurrency(), listing.getCity(), listing.getDescription(), listing.getImageUrl(),
                listing.getStatus().name(), listing.getSeller().getDisplayName(), listing.getCreatedAt(),
                listing.getEngineCc(), listing.getFuelType(), listing.getTransmission(), listing.getDrivetrain(),
                listing.getVehicleCondition(), photoUrls, listing.getUpdatedAt(), listing.getSeller().getId(), listing.getBodyType());
    }
    public static ListingResponse from(MarketplaceListing listing) { return from(listing, List.of()); }
}
