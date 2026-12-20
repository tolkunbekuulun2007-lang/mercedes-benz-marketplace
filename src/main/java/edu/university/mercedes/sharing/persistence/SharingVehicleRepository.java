package edu.university.mercedes.sharing.persistence;
import edu.university.mercedes.sharing.domain.SharingVehicle;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface SharingVehicleRepository extends JpaRepository<SharingVehicle, UUID> {
    List<SharingVehicle> findByAvailableTrueOrderByModelNameAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select v from SharingVehicle v where v.id=:id and v.available=true")
    Optional<SharingVehicle> lockAvailable(@Param("id") UUID id);
}
