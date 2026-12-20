package edu.university.mercedes.sharing.application;
import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.account.persistence.UserAccountRepository;
import edu.university.mercedes.sharing.domain.*;
import edu.university.mercedes.sharing.persistence.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service public class SharingService {
 private static final List<String> BUSY=List.of("REQUESTED","CONFIRMED");
 private final SharingVehicleRepository vehicles; private final SharingBookingRepository bookings;
 private final SharingFavoriteRepository favorites; private final UserAccountRepository users;
 public SharingService(SharingVehicleRepository vehicles,SharingBookingRepository bookings,SharingFavoriteRepository favorites,UserAccountRepository users){this.vehicles=vehicles;this.bookings=bookings;this.favorites=favorites;this.users=users;}
 public List<SharingVehicle> vehicles(){return vehicles.findByAvailableTrueOrderByModelNameAsc();}
 public List<UUID> favoriteIds(Authentication auth){if(!signedIn(auth))return List.of();return favorites.findByUserId(user(auth).getId()).stream().map(f->f.getVehicle().getId()).toList();}
 @Transactional public boolean toggleFavorite(Authentication auth,UUID vehicleId){UserAccount u=user(auth);SharingVehicle v=vehicles.findById(vehicleId).orElseThrow(()->new IllegalArgumentException("Vehicle not found."));if(favorites.existsByUserIdAndVehicleId(u.getId(),vehicleId)){favorites.deleteByUserIdAndVehicleId(u.getId(),vehicleId);return false;}favorites.save(new SharingFavorite(u,v));return true;}
 public boolean available(UUID id,OffsetDateTime start,OffsetDateTime end){validatePeriod(start,end);vehicles.findById(id).orElseThrow(()->new IllegalArgumentException("Vehicle not found."));return !bookings.overlaps(id,BUSY,start,end);}
 @Transactional public SharingBooking book(Authentication auth,UUID id,OffsetDateTime start,OffsetDateTime end,String pickup,boolean withDriver){
  UserAccount u=user(auth);validatePeriod(start,end);if(pickup==null||pickup.isBlank()||pickup.length()>240)throw new IllegalArgumentException("Enter a pickup location.");
  SharingVehicle v=vehicles.lockAvailable(id).orElseThrow(()->new IllegalArgumentException("Vehicle is unavailable."));
  if(withDriver&&!v.isWithDriver())throw new IllegalArgumentException("A driver is not available for this vehicle.");
  if(!withDriver&&!v.isWithoutDriver())throw new IllegalArgumentException("Self-drive is not available for this vehicle.");
  if(bookings.overlaps(id,BUSY,start,end))throw new IllegalStateException("That time is no longer available.");
  long hours=Math.max(1,(Duration.between(start,end).toMinutes()+59)/60);
  BigDecimal price=v.getHourlyRate().add(withDriver?v.getDriverHourlyFee():BigDecimal.ZERO).multiply(BigDecimal.valueOf(hours));
  return bookings.save(new SharingBooking(v,u,start,end,pickup.trim(),withDriver,price));
 }
 public List<SharingBooking> mine(Authentication a){return bookings.findByUserIdOrderByCreatedAtDesc(user(a).getId());}
 @Transactional public SharingBooking cancel(Authentication a,UUID id){UserAccount u=user(a);SharingBooking b=bookings.findById(id).orElseThrow(()->new IllegalArgumentException("Booking not found."));if(!b.getUser().getId().equals(u.getId()))throw new AccessDeniedException("This booking belongs to another account.");b.cancel();return b;}
 public List<SharingBooking> pending(Authentication a){requireAdmin(a);return bookings.findByStatusOrderByCreatedAtAsc("REQUESTED");}
 @Transactional public SharingBooking confirm(Authentication a,UUID id){requireAdmin(a);SharingBooking b=bookings.findById(id).orElseThrow(()->new IllegalArgumentException("Booking not found."));vehicles.lockAvailable(b.getVehicle().getId()).orElseThrow(()->new IllegalArgumentException("Vehicle is unavailable."));if(bookings.overlaps(b.getVehicle().getId(),List.of("CONFIRMED"),b.getStartAt(),b.getEndAt()))throw new IllegalStateException("Another confirmed booking overlaps this time.");b.confirm();return b;}
 @Transactional public SharingBooking reject(Authentication a,UUID id){requireAdmin(a);SharingBooking b=bookings.findById(id).orElseThrow(()->new IllegalArgumentException("Booking not found."));b.reject();return b;}
 private void validatePeriod(OffsetDateTime start,OffsetDateTime end){OffsetDateTime now=OffsetDateTime.now();if(start==null||end==null||!start.isAfter(now)||!end.isAfter(start))throw new IllegalArgumentException("Choose a future start time and a later end time.");if(Duration.between(start,end).toHours()>24*7)throw new IllegalArgumentException("Car sharing bookings are limited to seven days.");}
 private boolean signedIn(Authentication a){return a!=null&&a.isAuthenticated()&&!"anonymousUser".equals(a.getPrincipal());}
 private UserAccount user(Authentication a){if(!signedIn(a))throw new AccessDeniedException("Sign in is required.");return users.findByEmailIgnoreCase(a.getName()).orElseThrow(()->new AccessDeniedException("Account not found."));}
 private void requireAdmin(Authentication a){if(!"ADMIN".equals(user(a).getRole()))throw new AccessDeniedException("Administrator access is required.");}
}
