package edu.university.mercedes.marketplace.application;

import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.account.persistence.UserAccountRepository;
import edu.university.mercedes.marketplace.domain.ListingStatus;
import edu.university.mercedes.marketplace.domain.MarketplaceListing;
import edu.university.mercedes.marketplace.domain.ListingData;
import edu.university.mercedes.marketplace.persistence.MarketplaceListingRepository;
import edu.university.mercedes.favorites.persistence.FavoriteRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import java.util.Locale;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class MarketplaceService {
    private final MarketplaceListingRepository listings;
    private final UserAccountRepository accounts;
    private final FavoriteRepository favorites;

    public MarketplaceService(MarketplaceListingRepository listings, UserAccountRepository accounts, FavoriteRepository favorites) {
        this.listings = listings; this.accounts = accounts; this.favorites = favorites;
    }

    public List<MarketplaceListing> findVerified(String query) {
        List<MarketplaceListing> verified = listings.findByStatusOrderByCreatedAtDesc(ListingStatus.VERIFIED);
        if (query == null || query.isBlank()) return verified;
        String term = query.trim().toLowerCase();
        return verified.stream().filter(listing -> (listing.getModelName() + " " + listing.getCity()).toLowerCase().contains(term)).toList();
    }

    public List<MarketplaceListing> search(String query, String city, BigDecimal min, BigDecimal max, Integer year, String order) {
        if (min != null && min.signum() < 0 || max != null && max.signum() < 0 || min != null && max != null && min.compareTo(max) > 0)
            throw new IllegalArgumentException("Enter a valid price range.");
        if (year != null && (year < 1950 || year > 2100)) throw new IllegalArgumentException("Enter a valid year.");
        Sort sort = switch (order == null ? "" : order) {
            case "oldest" -> Sort.by("createdAt").ascending();
            case "priceAsc" -> Sort.by("price").ascending();
            case "priceDesc" -> Sort.by("price").descending();
            default -> Sort.by("createdAt").descending();
        };
        String term = query == null || query.isBlank() ? null : "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
        String place = city == null || city.isBlank() ? null : city.trim().toLowerCase(Locale.ROOT);
        return listings.search(term, place, min, max, year, sort);
    }

    public List<MarketplaceListing> search(String query, String city, BigDecimal min, BigDecimal max, Integer year,
            Integer minMileage, Integer maxMileage, Integer minEngineCc, Integer maxEngineCc,
            String fuelType, String transmission, String drivetrain, String bodyType, String order) {
        if (minMileage != null && minMileage < 0 || maxMileage != null && maxMileage < 0
                || minMileage != null && maxMileage != null && minMileage > maxMileage
                || minEngineCc != null && minEngineCc < 0 || maxEngineCc != null && maxEngineCc < 0
                || minEngineCc != null && maxEngineCc != null && minEngineCc > maxEngineCc)
            throw new IllegalArgumentException("Enter valid vehicle specification filters.");
        List<MarketplaceListing> matched = search(query, city, min, max, year, order).stream()
                .filter(l -> minMileage == null || l.getMileageKm() >= minMileage)
                .filter(l -> maxMileage == null || l.getMileageKm() <= maxMileage)
                .filter(l -> minEngineCc == null || l.getEngineCc() != null && l.getEngineCc() >= minEngineCc)
                .filter(l -> maxEngineCc == null || l.getEngineCc() != null && l.getEngineCc() <= maxEngineCc)
                .filter(l -> fuelType == null || fuelType.isBlank() || l.getFuelType().name().equalsIgnoreCase(fuelType))
                .filter(l -> transmission == null || transmission.isBlank() || l.getTransmission().name().equalsIgnoreCase(transmission))
                .filter(l -> drivetrain == null || drivetrain.isBlank() || l.getDrivetrain().name().equalsIgnoreCase(drivetrain))
                .filter(l -> bodyType == null || bodyType.isBlank() || l.getBodyType().equalsIgnoreCase(bodyType)).toList();
        if ("popular".equals(order)) return matched.stream().sorted((a, b) -> Long.compare(favorites.countByListing_Id(b.getId()), favorites.countByListing_Id(a.getId()))).toList();
        return matched;
    }

    @Transactional
    public MarketplaceListing create(Authentication authentication, ListingData data) {
        return listings.save(new MarketplaceListing(requireAccount(authentication), data));
    }

    public MarketplaceListing owned(Authentication authentication, UUID id) {
        UserAccount seller = requireAccount(authentication);
        MarketplaceListing listing = listings.findById(id).orElseThrow(() -> new ListingNotFoundException(id));
        if (!listing.getSeller().getId().equals(seller.getId())) throw new AccessDeniedException("This listing belongs to another account.");
        return listing;
    }

    @Transactional
    public MarketplaceListing update(Authentication authentication, UUID id, ListingData data) {
        MarketplaceListing listing = owned(authentication, id);
        if (listing.getStatus() == ListingStatus.ARCHIVED || listing.getStatus() == ListingStatus.SOLD)
            throw new IllegalStateException("This listing is no longer editable.");
        listing.update(data); return listing;
    }

    @Transactional
    public MarketplaceListing archive(Authentication authentication, UUID id) {
        MarketplaceListing listing = owned(authentication, id); listing.archive(); return listing;
    }

    public MarketplaceListing findVerified(UUID id) {
        return listings.findByIdAndStatus(id, ListingStatus.VERIFIED).orElseThrow(() -> new ListingNotFoundException(id));
    }

    public List<MarketplaceListing> findMine(Authentication authentication) {
        UserAccount seller = requireAccount(authentication);
        return listings.findBySellerIdOrderByCreatedAtDesc(seller.getId());
    }

    @Transactional
    public MarketplaceListing create(Authentication authentication, String modelName, int year, int mileageKm,
                                     BigDecimal price, String city, String description, String imageUrl) {
        UserAccount seller = requireAccount(authentication);
        return listings.save(new MarketplaceListing(seller, new ListingData(modelName.trim(), year, mileageKm, price,
                city.trim(), description.trim(), imageUrl, null, null, null, null, null, "UNKNOWN")));
    }

    @Transactional
    public MarketplaceListing moderate(Authentication authentication, UUID listingId, boolean verify) {
        UserAccount administrator = requireAccount(authentication);
        if (!administrator.getRole().equals("ADMIN")) throw new AccessDeniedException("Administrator role is required.");
        MarketplaceListing listing = listings.findById(listingId).orElseThrow(() -> new ListingNotFoundException(listingId));
        if (verify) listing.verify(administrator); else listing.reject(administrator);
        return listing;
    }

    public List<MarketplaceListing> findPending(Authentication authentication) {
        UserAccount administrator = requireAccount(authentication);
        if (!administrator.getRole().equals("ADMIN")) throw new AccessDeniedException("Administrator role is required.");
        return listings.findByStatusOrderByCreatedAtDesc(ListingStatus.PENDING);
    }

    private UserAccount requireAccount(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new AccessDeniedException("Sign in is required.");
        }
        return accounts.findByEmailIgnoreCase(authentication.getName()).orElseThrow(() -> new AccessDeniedException("Account was not found."));
    }
}
