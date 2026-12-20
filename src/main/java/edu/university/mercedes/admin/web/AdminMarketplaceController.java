package edu.university.mercedes.admin.web;

import edu.university.mercedes.marketplace.application.MarketplaceService;
import edu.university.mercedes.marketplace.application.ListingPhotoService;
import edu.university.mercedes.marketplace.web.ListingResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/listings")
public class AdminMarketplaceController {
    private final MarketplaceService marketplace;
    private final ListingPhotoService photos;
    public AdminMarketplaceController(MarketplaceService marketplace, ListingPhotoService photos) { this.marketplace = marketplace; this.photos=photos; }

    @GetMapping("/pending")
    public List<ListingResponse> pending(Authentication authentication) {
        return marketplace.findPending(authentication).stream().map(l -> ListingResponse.from(l, photos.urls(l.getId()).stream()
                .map(url -> url.replace("/listing-photos/", "/admin/inventory/listing-photos/")).toList())).toList();
    }

    @PostMapping("/{id}/verify")
    public ListingResponse verify(Authentication authentication, @PathVariable UUID id) {
        return ListingResponse.from(marketplace.moderate(authentication, id, true));
    }

    @PostMapping("/{id}/reject")
    public ListingResponse reject(Authentication authentication, @PathVariable UUID id) {
        return ListingResponse.from(marketplace.moderate(authentication, id, false));
    }
}
