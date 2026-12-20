package edu.university.mercedes.marketplace.application;

import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.account.persistence.UserAccountRepository;
import edu.university.mercedes.marketplace.domain.*;
import edu.university.mercedes.marketplace.persistence.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class SellerProfileService {
    private final SellerProfileRepository profiles; private final UserAccountRepository users;
    private final MarketplaceListingRepository listings;
    public SellerProfileService(SellerProfileRepository profiles, UserAccountRepository users, MarketplaceListingRepository listings) {
        this.profiles=profiles; this.users=users; this.listings=listings;
    }
    private UserAccount current(Authentication auth) {
        if(auth==null||!auth.isAuthenticated()||"anonymousUser".equals(auth.getPrincipal())) throw new AccessDeniedException("Sign in required.");
        return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new AccessDeniedException("Account not found."));
    }
    public SellerProfile mine(Authentication auth) { return profiles.findById(current(auth).getId()).orElse(null); }
    @Transactional public SellerProfile save(Authentication auth,String city,String bio,String contact) {
        UserAccount user=current(auth); SellerProfile profile=profiles.findById(user.getId()).orElseGet(() -> new SellerProfile(user));
        profile.update(city,bio,contact); return profiles.save(profile);
    }
    public SellerProfile publicProfile(UUID id) {
        if(!listings.existsBySellerIdAndStatus(id,ListingStatus.VERIFIED)) throw new IllegalArgumentException("Seller not found.");
        return profiles.findById(id).orElseThrow(() -> new IllegalArgumentException("Profile not found."));
    }
}
