package edu.university.mercedes.sharing.web;
import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.UUID;
public record SharingBookingRequest(@NotNull UUID vehicleId,@NotNull OffsetDateTime startAt,@NotNull OffsetDateTime endAt,
 @NotBlank @Size(max=240) String pickupLocation, boolean withDriver) {}
