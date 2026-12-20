package edu.university.mercedes.favorites.application;

import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.account.persistence.UserAccountRepository;
import edu.university.mercedes.favorites.domain.Favorite;
import edu.university.mercedes.favorites.persistence.FavoriteRepository;
import edu.university.mercedes.marketplace.persistence.MarketplaceListingRepository;
import edu.university.mercedes.marketplace.domain.ListingStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FavoriteService {
    private final FavoriteRepository favorites; private final UserAccountRepository accounts;
    private final MarketplaceListingRepository listings;
    public FavoriteService(FavoriteRepository favorites,UserAccountRepository accounts, MarketplaceListingRepository listings){this.favorites=favorites;this.accounts=accounts;this.listings=listings;}
    public List<Favorite> list(Authentication authentication){UserAccount user=requireUser(authentication);return favorites.findByUserIdOrderByCreatedAtDesc(user.getId());}
    @Transactional public void addListing(Authentication authentication, UUID id) {
        UserAccount user = requireUser(authentication);
        var listing = listings.findByIdAndStatus(id, ListingStatus.VERIFIED).orElseThrow(() -> new IllegalArgumentException("Listing not found."));
        if (!favorites.existsByUserIdAndListingId(user.getId(), id)) favorites.save(new Favorite(user, listing));
    }
    @Transactional public void removeListing(Authentication authentication, UUID id) {
        favorites.deleteByUserIdAndListingId(requireUser(authentication).getId(), id);
    }
    @Transactional(readOnly = true) public List<UUID> listingIds(Authentication authentication) {
        return list(authentication).stream().filter(f -> f.getListing() != null).map(f -> f.getListing().getId()).toList();
    }
    private UserAccount requireUser(Authentication authentication){if(authentication==null||!authentication.isAuthenticated()||authentication.getPrincipal().equals("anonymousUser"))throw new AccessDeniedException("Sign in is required.");return accounts.findByEmailIgnoreCase(authentication.getName()).orElseThrow(()->new AccessDeniedException("Account not found."));}
}
