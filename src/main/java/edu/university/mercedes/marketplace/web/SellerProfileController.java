package edu.university.mercedes.marketplace.web;

import edu.university.mercedes.marketplace.application.SellerProfileService;
import edu.university.mercedes.marketplace.domain.SellerProfile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/v1")
public class SellerProfileController {
    private final SellerProfileService profiles;
    public SellerProfileController(SellerProfileService profiles) { this.profiles=profiles; }
    public record Form(@NotBlank @Size(max=80) String city, @NotBlank @Size(max=1000) String biography,
                       @Size(max=200) String publicContact) { }
    public record View(UUID id,String name,String city,String biography,String publicContact) {
        static View from(SellerProfile p) { return p==null?null:new View(p.getId(),p.getUser().getDisplayName(),p.getCity(),p.getBiography(),p.getPublicContact()); }
    }
    @GetMapping("/seller-profile") public View mine(Authentication auth) { return View.from(profiles.mine(auth)); }
    @PutMapping("/seller-profile") public View save(Authentication auth,@Valid @RequestBody Form form) {
        return View.from(profiles.save(auth,form.city(),form.biography(),form.publicContact()));
    }
    @GetMapping("/sellers/{id}") public View publicProfile(@PathVariable UUID id) { return View.from(profiles.publicProfile(id)); }
}
