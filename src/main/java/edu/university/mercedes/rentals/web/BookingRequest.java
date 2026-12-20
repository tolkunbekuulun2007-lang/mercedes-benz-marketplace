package edu.university.mercedes.rentals.web;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;
public record BookingRequest(@NotNull UUID vehicleId,@NotNull LocalDate startDate,@NotNull LocalDate endDate,boolean deliveryRequested){}
