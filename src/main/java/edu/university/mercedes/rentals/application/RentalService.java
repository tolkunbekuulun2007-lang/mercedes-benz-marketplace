package edu.university.mercedes.rentals.application;
import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.account.persistence.UserAccountRepository;
import edu.university.mercedes.rentals.domain.*;
import edu.university.mercedes.rentals.persistence.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service public class RentalService {
 private final RentalVehicleRepository vehicles;private final RentalBookingRepository bookings;private final UserAccountRepository users;
 public RentalService(RentalVehicleRepository vehicles,RentalBookingRepository bookings,UserAccountRepository users){this.vehicles=vehicles;this.bookings=bookings;this.users=users;}
 public List<RentalVehicle> vehicles(){return vehicles.findByActiveTrueOrderByModelNameAsc();}
 public List<RentalVehicle> homepageVehicles(){
  return List.of(UUID.fromString("60000000-0000-0000-0000-000000000011"), UUID.fromString("60000000-0000-0000-0000-000000000012"))
      .stream().map(id -> vehicles.findByIdAndActiveTrue(id).orElseThrow()).toList();
 }
 public List<RentalBooking> unavailable(UUID vehicleId){vehicles.findByIdAndActiveTrue(vehicleId).orElseThrow(()->new IllegalArgumentException("Rental vehicle not found."));return bookings.findUnavailablePeriods(vehicleId,List.of(BookingStatus.REQUESTED,BookingStatus.CONFIRMED),LocalDate.now());}
 public List<RentalBooking> mine(Authentication auth){return bookings.findByUserIdOrderByCreatedAtDesc(user(auth).getId());}
 @Transactional public RentalBooking book(Authentication auth,UUID vehicleId,LocalDate start,LocalDate end,boolean delivery){UserAccount user=user(auth);if(start.isBefore(LocalDate.now())||!end.isAfter(start))throw new IllegalArgumentException("Choose future dates and an end date after the start date.");if(java.time.temporal.ChronoUnit.DAYS.between(start,end)>60)throw new IllegalArgumentException("Bookings can be up to 60 days.");RentalVehicle vehicle=vehicles.lockActive(vehicleId).orElseThrow(()->new IllegalArgumentException("Rental vehicle not found."));if(bookings.overlaps(vehicleId,List.of(BookingStatus.REQUESTED,BookingStatus.CONFIRMED),start,end))throw new IllegalStateException("Those dates are no longer available.");return bookings.save(new RentalBooking(vehicle,user,start,end,delivery));}
 @Transactional public RentalBooking cancel(Authentication auth,UUID id){UserAccount user=user(auth);RentalBooking b=bookings.findById(id).orElseThrow(()->new IllegalArgumentException("Booking not found."));if(!b.getUser().getId().equals(user.getId()))throw new AccessDeniedException("This booking belongs to another account.");b.cancel();return b;}
 @Transactional public RentalBooking confirm(Authentication auth,UUID id){requireAdmin(auth);RentalBooking b=bookings.findById(id).orElseThrow(()->new IllegalArgumentException("Booking not found."));vehicles.lockActive(b.getVehicle().getId()).orElseThrow(()->new IllegalArgumentException("Rental vehicle not found."));if(bookings.overlaps(b.getVehicle().getId(),List.of(BookingStatus.CONFIRMED),b.getStartDate(),b.getEndDate()))throw new IllegalStateException("Another confirmed booking overlaps these dates.");b.confirm();return b;}
 public List<RentalBooking> pending(Authentication auth){requireAdmin(auth);return bookings.findByStatus(BookingStatus.REQUESTED);}
 private UserAccount user(Authentication a){if(a==null||!a.isAuthenticated()||"anonymousUser".equals(a.getPrincipal()))throw new AccessDeniedException("Sign in is required.");return users.findByEmailIgnoreCase(a.getName()).orElseThrow(()->new AccessDeniedException("Account not found."));}
 private void requireAdmin(Authentication a){if(!user(a).getRole().equals("ADMIN"))throw new AccessDeniedException("Administrator access is required.");}
}
