package edu.university.mercedes.admin.application;

import edu.university.mercedes.marketplace.application.MarketplaceService;
import edu.university.mercedes.marketplace.domain.ListingStatus;
import edu.university.mercedes.marketplace.persistence.MarketplaceListingRepository;
import edu.university.mercedes.rentals.application.RentalService;
import edu.university.mercedes.rentals.domain.BookingStatus;
import edu.university.mercedes.rentals.persistence.RentalBookingRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDashboardService {
    private final MarketplaceService marketplace;
    private final RentalService rentals;
    private final MarketplaceListingRepository listings;
    private final RentalBookingRepository bookings;
    public AdminDashboardService(MarketplaceService marketplace, RentalService rentals,
                                 MarketplaceListingRepository listings, RentalBookingRepository bookings) {
        this.marketplace = marketplace; this.rentals = rentals; this.listings = listings; this.bookings = bookings;
    }
    public record Statistics(long verifiedListings, long pendingListings, long soldListings,
                             long rentalRequests, long confirmedBookings) { }
    @Transactional(readOnly = true)
    public Statistics statistics(Authentication auth) {
        long pending = marketplace.findPending(auth).size();
        long requests = rentals.pending(auth).size();
        return new Statistics(listings.countByStatus(ListingStatus.VERIFIED), pending,
                listings.countByStatus(ListingStatus.SOLD), requests, bookings.countByStatus(BookingStatus.CONFIRMED));
    }
}
