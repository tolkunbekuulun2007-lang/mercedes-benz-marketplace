package edu.university.mercedes.rentals.persistence;
import edu.university.mercedes.rentals.domain.RentalVehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface RentalVehicleRepository extends JpaRepository<RentalVehicle,UUID>{
 List<RentalVehicle> findByActiveTrueOrderByModelNameAsc();
 java.util.Optional<RentalVehicle> findByIdAndActiveTrue(UUID id);
 @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
 @org.springframework.data.jpa.repository.Query("select v from RentalVehicle v where v.id = :id and v.active = true")
 java.util.Optional<RentalVehicle> lockActive(@org.springframework.data.repository.query.Param("id") UUID id);
}
