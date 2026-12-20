package edu.university.mercedes.admin.web;

import edu.university.mercedes.admin.application.AdminInventoryService;
import edu.university.mercedes.marketplace.web.ListingResponse;
import edu.university.mercedes.rentals.web.RentalVehicleResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/admin/inventory")
public class AdminInventoryController {
    private final AdminInventoryService inventory;
    public AdminInventoryController(AdminInventoryService inventory) { this.inventory=inventory; }
    public record Rates(@NotNull @DecimalMin("1") BigDecimal daily, @NotNull @DecimalMin("1") BigDecimal weekly,
                        @NotNull @DecimalMin("1") BigDecimal monthly, @NotNull @DecimalMin("0") BigDecimal delivery) { }
    public record UserForm(@NotBlank @Size(max=100) String displayName) { }
    @GetMapping("/rentals") public List<RentalVehicleResponse> rentals(Authentication auth) { return inventory.rentals(auth).stream().map(RentalVehicleResponse::from).toList(); }
    @PutMapping("/rentals/{id}/rates") public RentalVehicleResponse rates(Authentication auth,@PathVariable UUID id,@Valid @RequestBody Rates rates) {
        return RentalVehicleResponse.from(inventory.rates(auth,id,rates.daily(),rates.weekly(),rates.monthly(),rates.delivery()));
    }
    @GetMapping("/listings") public List<ListingResponse> listings(Authentication auth) { return inventory.listings(auth).stream().map(ListingResponse::from).toList(); }
    @PostMapping("/listings/{id}/sold") public ListingResponse sold(Authentication auth,@PathVariable UUID id) { return ListingResponse.from(inventory.sold(auth,id)); }
    @GetMapping("/users") public List<AdminInventoryService.UserSummary> users(Authentication auth) { return inventory.users(auth); }
    @PutMapping("/users/{id}") public AdminInventoryService.UserSummary rename(Authentication auth,@PathVariable UUID id,@Valid @RequestBody UserForm form) {
        return inventory.renameUser(auth,id,form.displayName());
    }
    @GetMapping("/listing-photos/{id}") public ResponseEntity<byte[]> photo(Authentication auth,@PathVariable UUID id) {
        var photo=inventory.photo(auth,id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.getContentType())).body(photo.getImageData());
    }
}
