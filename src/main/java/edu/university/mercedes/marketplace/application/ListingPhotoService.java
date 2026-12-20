package edu.university.mercedes.marketplace.application;

import edu.university.mercedes.marketplace.domain.*;
import edu.university.mercedes.marketplace.persistence.ListingPhotoRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class ListingPhotoService {
    private final ListingPhotoRepository photos;
    private final MarketplaceService marketplace;
    public ListingPhotoService(ListingPhotoRepository photos, MarketplaceService marketplace) {
        this.photos = photos; this.marketplace = marketplace;
    }
    @Transactional
    public UUID add(Authentication account, UUID listingId, MultipartFile file) {
        MarketplaceListing listing = marketplace.owned(account, listingId);
        if (photos.countByListingId(listingId) >= 8) throw new IllegalArgumentException("A listing can include up to eight photographs.");
        if (listing.getStatus() == ListingStatus.ARCHIVED || listing.getStatus() == ListingStatus.SOLD)
            throw new IllegalStateException("This listing is no longer editable.");
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) throw new IllegalArgumentException("Choose an image up to 5 MB.");
        String type = file.getContentType();
        if (!List.of("image/jpeg", "image/png").contains(type == null ? "" : type))
            throw new IllegalArgumentException("Choose a JPEG or PNG image.");
        try {
            byte[] bytes = file.getBytes();
            if (ImageIO.read(new java.io.ByteArrayInputStream(bytes)) == null) throw new IllegalArgumentException("The image could not be read.");
            listing.requestReview();
            return photos.save(new ListingPhoto(listing, type, bytes)).getId();
        } catch (IOException ex) { throw new IllegalArgumentException("The image could not be read.", ex); }
    }
    @Transactional(readOnly = true)
    public List<String> urls(UUID listingId) {
        return photos.photoIds(listingId).stream().map(id -> "/api/v1/listing-photos/" + id).toList();
    }
    @Transactional(readOnly = true)
    public ListingPhoto published(UUID id) {
        return photos.findById(id).filter(p -> p.getListing().getStatus() == ListingStatus.VERIFIED)
                .orElseThrow(() -> new IllegalArgumentException("Photo not found."));
    }
}
