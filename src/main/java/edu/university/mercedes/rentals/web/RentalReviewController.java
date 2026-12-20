package edu.university.mercedes.rentals.web;

import edu.university.mercedes.rentals.application.RentalReviewService;
import edu.university.mercedes.rentals.domain.RentalReview;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/v1")
public class RentalReviewController {
    private final RentalReviewService reviews;
    public RentalReviewController(RentalReviewService reviews) { this.reviews = reviews; }
    public record Request(@Min(1) @Max(5) short rating, @NotBlank @Size(min=10,max=2000) String comment) { }
    public record Response(UUID id, String modelName, String authorName, short rating, String comment, Instant createdAt) {
        static Response from(RentalReview r) { return new Response(r.getId(),r.getVehicle().getModelName(),r.getUser().getDisplayName(),r.getRating(),r.getComment(),r.getCreatedAt()); }
    }
    @GetMapping("/rentals/vehicles/{id}/reviews") public List<Response> list(@PathVariable UUID id) { return reviews.published(id).stream().map(Response::from).toList(); }
    @PostMapping("/rentals/vehicles/{id}/reviews") public Response create(Authentication auth, @PathVariable UUID id, @Valid @RequestBody Request request) { return Response.from(reviews.create(auth,id,request.rating(),request.comment())); }
    @GetMapping("/admin/rental-reviews/pending") public List<Response> pending(Authentication auth) { return reviews.pending(auth).stream().map(Response::from).toList(); }
    @PostMapping("/admin/rental-reviews/{id}/{action}") public Response moderate(Authentication auth, @PathVariable UUID id, @PathVariable String action) {
        if (!List.of("publish","reject").contains(action)) throw new IllegalArgumentException("Unknown action.");
        return Response.from(reviews.moderate(auth,id,action.equals("publish")));
    }
}
