package edu.university.mercedes.rentals.web;
import edu.university.mercedes.rentals.domain.RentalBooking;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
public record BookingResponse(UUID id,String modelName,String city,LocalDate startDate,LocalDate endDate,String status,BigDecimal totalPrice,String currency,String customerEmail,boolean deliveryRequested,BigDecimal deliveryFee){static BookingResponse from(RentalBooking b){return new BookingResponse(b.getId(),b.getVehicle().getModelName(),b.getVehicle().getCity(),b.getStartDate(),b.getEndDate(),b.getStatus().name(),b.getTotalPrice(),b.getVehicle().getCurrency(),b.getUser().getEmail(),b.isDeliveryRequested(),b.getDeliveryFee());}}
