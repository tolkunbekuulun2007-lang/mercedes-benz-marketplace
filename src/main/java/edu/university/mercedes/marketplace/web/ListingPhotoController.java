package edu.university.mercedes.marketplace.web;

import edu.university.mercedes.marketplace.application.ListingPhotoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ListingPhotoController {
    private final ListingPhotoService photos;
    public ListingPhotoController(ListingPhotoService photos) { this.photos = photos; }
    @PostMapping(value = "/listings/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> add(Authentication account, @PathVariable UUID id, @RequestParam("file") MultipartFile file) {
        photos.add(account, id, file);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/listing-photos/{id}")
    public ResponseEntity<byte[]> image(@PathVariable UUID id) {
        var photo = photos.published(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.getContentType())).body(photo.getImageData());
    }
}
