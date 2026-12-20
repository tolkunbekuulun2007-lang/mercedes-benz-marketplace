package edu.university.mercedes.rentals.web;
import edu.university.mercedes.rentals.application.RentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController @RequestMapping("/api/v1") public class RentalController {
 private final RentalService rentals;public RentalController(RentalService rentals){this.rentals=rentals;}
 @GetMapping("/rentals/vehicles") public List<RentalVehicleResponse> vehicles(){return rentals.vehicles().stream().map(RentalVehicleResponse::from).toList();}
 @GetMapping("/rentals/vehicles/{id}/unavailable") public List<UnavailablePeriod> unavailable(@PathVariable UUID id){return rentals.unavailable(id).stream().map(b->new UnavailablePeriod(b.getStartDate(),b.getEndDate())).toList();}
 @GetMapping("/rentals/bookings") public List<BookingResponse> mine(Authentication a){return rentals.mine(a).stream().map(BookingResponse::from).toList();}
 @PostMapping("/rentals/bookings") @ResponseStatus(HttpStatus.CREATED) public BookingResponse book(Authentication a,@Valid @RequestBody BookingRequest r){return BookingResponse.from(rentals.book(a,r.vehicleId(),r.startDate(),r.endDate(),r.deliveryRequested()));}
 @DeleteMapping("/rentals/bookings/{id}") public BookingResponse cancel(Authentication a,@PathVariable UUID id){return BookingResponse.from(rentals.cancel(a,id));}
 @GetMapping("/admin/rentals/bookings/pending") public List<BookingResponse> pending(Authentication a){return rentals.pending(a).stream().map(BookingResponse::from).toList();}
 @PostMapping("/admin/rentals/bookings/{id}/confirm") public BookingResponse confirm(Authentication a,@PathVariable UUID id){return BookingResponse.from(rentals.confirm(a,id));}
}
