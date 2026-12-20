package edu.university.mercedes.sharing.persistence;
import edu.university.mercedes.sharing.domain.SharingFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SharingFavoriteRepository extends JpaRepository<SharingFavorite, UUID> {
    List<SharingFavorite> findByUserId(UUID userId);
    boolean existsByUserIdAndVehicleId(UUID userId, UUID vehicleId);
    void deleteByUserIdAndVehicleId(UUID userId, UUID vehicleId);
}
