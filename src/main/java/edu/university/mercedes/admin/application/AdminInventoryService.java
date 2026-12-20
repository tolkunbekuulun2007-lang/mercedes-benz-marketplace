package edu.university.mercedes.admin.application;

import edu.university.mercedes.account.persistence.UserAccountRepository;
import edu.university.mercedes.marketplace.persistence.MarketplaceListingRepository;
import edu.university.mercedes.marketplace.persistence.ListingPhotoRepository;
import edu.university.mercedes.marketplace.domain.ListingPhoto;
import edu.university.mercedes.marketplace.domain.MarketplaceListing;
import edu.university.mercedes.rentals.persistence.RentalVehicleRepository;
import edu.university.mercedes.rentals.domain.RentalVehicle;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AdminInventoryService {
    private final UserAccountRepository users;
    private final RentalVehicleRepository rentals;
    private final MarketplaceListingRepository listings;
    private final ListingPhotoRepository photos;
    public AdminInventoryService(UserAccountRepository users,
                                 RentalVehicleRepository rentals, MarketplaceListingRepository listings, ListingPhotoRepository photos) {
        this.users=users; this.rentals=rentals; this.listings=listings; this.photos=photos;
    }
    private void administrator(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()) ||
            users.findByEmailIgnoreCase(auth.getName()).filter(u -> u.getRole().equals("ADMIN")).isEmpty())
            throw new AccessDeniedException("Administrator access is required.");
    }
    public List<RentalVehicle> rentals(Authentication auth) { administrator(auth); return rentals.findByActiveTrueOrderByModelNameAsc(); }
    @Transactional public RentalVehicle rates(Authentication auth, UUID id, BigDecimal daily, BigDecimal weekly, BigDecimal monthly, BigDecimal delivery) {
        administrator(auth); RentalVehicle vehicle=rentals.findByIdAndActiveTrue(id).orElseThrow(() -> new IllegalArgumentException("Rental not found."));
        vehicle.updateRates(daily,weekly,monthly,delivery); return vehicle;
    }
    public List<MarketplaceListing> listings(Authentication auth) { administrator(auth); return listings.findAll(); }
    @Transactional public MarketplaceListing sold(Authentication auth, UUID id) {
        administrator(auth); MarketplaceListing listing=listings.findById(id).orElseThrow(() -> new IllegalArgumentException("Listing not found."));
        listing.markSold(); return listing;
    }
    public List<UserSummary> users(Authentication auth) {
        administrator(auth); return users.findAll().stream().map(u -> new UserSummary(u.getId(),u.getDisplayName(),u.getRole())).toList();
    }
    @Transactional public UserSummary renameUser(Authentication auth,UUID id,String name) {
        administrator(auth);var user=users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found."));
        user.rename(name);return new UserSummary(user.getId(),user.getDisplayName(),user.getRole());
    }
    @Transactional(readOnly = true) public ListingPhoto photo(Authentication auth, UUID id) {
        administrator(auth); return photos.findById(id).orElseThrow(() -> new IllegalArgumentException("Photo not found."));
    }
    public record UserSummary(UUID id, String displayName, String role) { }
}
