package edu.university.mercedes.marketplace.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "listing_photos")
public class ListingPhoto {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "listing_id") private MarketplaceListing listing;
    @Column(name = "content_type", nullable = false, length = 40) private String contentType;
    @Column(name = "image_data", nullable = false, columnDefinition = "bytea") private byte[] imageData;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected ListingPhoto() { }
    public ListingPhoto(MarketplaceListing listing, String contentType, byte[] imageData) {
        this.id = UUID.randomUUID(); this.listing = listing; this.contentType = contentType;
        this.imageData = imageData; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public String getContentType() { return contentType; }
    public byte[] getImageData() { return imageData; }
    public MarketplaceListing getListing() { return listing; }
}
