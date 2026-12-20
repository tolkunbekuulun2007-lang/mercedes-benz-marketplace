package edu.university.mercedes.marketplace.web;

import edu.university.mercedes.marketplace.application.ListingNotFoundException;
import edu.university.mercedes.marketplace.application.MarketplaceService;
import edu.university.mercedes.marketplace.application.ListingPhotoService;
import edu.university.mercedes.marketplace.domain.MarketplaceListing;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/listings")
public class MarketplaceController {
    private final MarketplaceService marketplace;
    private final ListingPhotoService photos;
    public MarketplaceController(MarketplaceService marketplace, ListingPhotoService photos) { this.marketplace = marketplace; this.photos = photos; }

    private ListingResponse response(MarketplaceListing listing) { return ListingResponse.from(listing, photos.urls(listing.getId())); }

    @GetMapping
    public List<ListingResponse> list(@RequestParam(required = false) String q, @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal minPrice, @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer year, @RequestParam(required = false) Integer minMileage,
            @RequestParam(required = false) Integer maxMileage, @RequestParam(required = false) Integer minEngineCc,
            @RequestParam(required = false) Integer maxEngineCc, @RequestParam(required = false) String fuelType,
            @RequestParam(required = false) String transmission, @RequestParam(required = false) String drivetrain,
            @RequestParam(required = false) String bodyType, @RequestParam(required = false) String sort) {
        return marketplace.search(q, city, minPrice, maxPrice, year, minMileage, maxMileage, minEngineCc,
                maxEngineCc, fuelType, transmission, drivetrain, bodyType, sort).stream().map(this::response).toList();
    }

    @GetMapping("/{id}")
    public ListingResponse detail(@PathVariable UUID id) { return response(marketplace.findVerified(id)); }

    @GetMapping("/mine")
    public List<ListingResponse> mine(Authentication authentication) {
        return marketplace.findMine(authentication).stream().map(this::response).toList();
    }

    @GetMapping("/mine/{id}")
    public ListingResponse owned(Authentication authentication, @PathVariable UUID id) { return response(marketplace.owned(authentication, id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse create(Authentication authentication, @Valid @RequestBody ListingRequest request) {
        return response(marketplace.create(authentication, request.toData()));
    }

    @PutMapping("/{id}")
    public ListingResponse update(Authentication authentication, @PathVariable UUID id, @Valid @RequestBody ListingRequest request) {
        return response(marketplace.update(authentication, id, request.toData()));
    }

    @DeleteMapping("/{id}")
    public ListingResponse archive(Authentication authentication, @PathVariable UUID id) { return response(marketplace.archive(authentication, id)); }

    @ExceptionHandler(ListingNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ProblemDetail listingNotFound(ListingNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }
}
