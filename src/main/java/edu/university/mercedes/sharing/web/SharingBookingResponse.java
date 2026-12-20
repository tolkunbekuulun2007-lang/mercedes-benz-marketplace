package edu.university.mercedes.sharing.web;
import edu.university.mercedes.sharing.domain.SharingBooking;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
public record SharingBookingResponse(UUID id,UUID vehicleId,String modelName,String generation,OffsetDateTime startAt,OffsetDateTime endAt,
 String pickupLocation,boolean withDriver,BigDecimal totalPrice,String currency,String status) {
 public static SharingBookingResponse from(SharingBooking b){return new SharingBookingResponse(b.getId(),b.getVehicle().getId(),b.getVehicle().getModelName(),b.getVehicle().getGeneration(),b.getStartAt(),b.getEndAt(),b.getPickupLocation(),b.isWithDriver(),b.getTotalPrice(),b.getCurrency(),b.getStatus());}
}
