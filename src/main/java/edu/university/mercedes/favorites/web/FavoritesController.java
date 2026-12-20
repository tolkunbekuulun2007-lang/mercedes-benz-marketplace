package edu.university.mercedes.favorites.web;

import edu.university.mercedes.favorites.application.FavoriteService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoritesController {
    private final FavoriteService favorites;
    public FavoritesController(FavoriteService favorites){this.favorites=favorites;}
    @GetMapping("/listings") public List<UUID> listingIds(Authentication authentication) { return favorites.listingIds(authentication); }
    @PutMapping("/listings/{id}") public void addListing(Authentication authentication, @PathVariable UUID id) { favorites.addListing(authentication, id); }
    @DeleteMapping("/listings/{id}") public void removeListing(Authentication authentication, @PathVariable UUID id) { favorites.removeListing(authentication, id); }
}
