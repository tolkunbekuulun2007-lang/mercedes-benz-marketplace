package edu.university.mercedes.sharing.web;
import edu.university.mercedes.sharing.application.SharingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.*;
@RestController @RequestMapping("/api/v1")
public class SharingController {
 private final SharingService sharing;
 public SharingController(SharingService sharing){this.sharing=sharing;}
 @GetMapping("/sharing/vehicles") public List<SharingVehicleResponse> vehicles(@RequestParam(required=false) String city,@RequestParam(required=false) String model,@RequestParam(required=false) String transmission,@RequestParam(required=false) String category,@RequestParam(required=false) java.math.BigDecimal maxHourly,@RequestParam(defaultValue="default") String sort,@RequestParam(defaultValue="false") boolean availableOnly,@RequestParam(required=false) Boolean withDriver){
  var rows=new ArrayList<>(sharing.vehicles().stream().filter(v->city==null||city.isBlank()||v.getCity().equalsIgnoreCase(city)).filter(v->model==null||model.isBlank()||v.getModelName().toLowerCase(Locale.ROOT).contains(model.toLowerCase(Locale.ROOT))).filter(v->transmission==null||transmission.isBlank()||v.getTransmission().equalsIgnoreCase(transmission)).filter(v->category==null||category.isBlank()||v.getCategory().equalsIgnoreCase(category)).filter(v->maxHourly==null||v.getHourlyRate().compareTo(maxHourly)<=0).filter(v->!availableOnly||v.isAvailable()).filter(v->withDriver==null||(withDriver?v.isWithDriver():v.isWithoutDriver())).toList());
  if("priceAsc".equals(sort))rows.sort(Comparator.comparing(v->v.getHourlyRate()));else if("priceDesc".equals(sort))rows.sort(Comparator.comparing((edu.university.mercedes.sharing.domain.SharingVehicle v)->v.getHourlyRate()).reversed());return rows.stream().map(SharingVehicleResponse::from).toList();
 }
 @GetMapping("/sharing/favorites") public List<UUID> favorites(Authentication a){return sharing.favoriteIds(a);}
 @PostMapping("/sharing/favorites/{id}") public Map<String,Boolean> toggle(Authentication a,@PathVariable UUID id){return Map.of("favorite",sharing.toggleFavorite(a,id));}
 @GetMapping("/sharing/availability") public Map<String,Boolean> availability(@RequestParam UUID vehicleId,@RequestParam OffsetDateTime startAt,@RequestParam OffsetDateTime endAt){return Map.of("available",sharing.available(vehicleId,startAt,endAt));}
 @PostMapping("/sharing/bookings") @ResponseStatus(HttpStatus.CREATED) public SharingBookingResponse book(Authentication a,@Valid @RequestBody SharingBookingRequest r){return SharingBookingResponse.from(sharing.book(a,r.vehicleId(),r.startAt(),r.endAt(),r.pickupLocation(),r.withDriver()));}
 @GetMapping("/sharing/bookings") public List<SharingBookingResponse> mine(Authentication a){return sharing.mine(a).stream().map(SharingBookingResponse::from).toList();}
 @DeleteMapping("/sharing/bookings/{id}") public SharingBookingResponse cancel(Authentication a,@PathVariable UUID id){return SharingBookingResponse.from(sharing.cancel(a,id));}
 @GetMapping("/admin/sharing/bookings/pending") public List<SharingBookingResponse> pending(Authentication a){return sharing.pending(a).stream().map(SharingBookingResponse::from).toList();}
 @PostMapping("/admin/sharing/bookings/{id}/confirm") public SharingBookingResponse confirm(Authentication a,@PathVariable UUID id){return SharingBookingResponse.from(sharing.confirm(a,id));}
 @PostMapping("/admin/sharing/bookings/{id}/reject") public SharingBookingResponse reject(Authentication a,@PathVariable UUID id){return SharingBookingResponse.from(sharing.reject(a,id));}
}
