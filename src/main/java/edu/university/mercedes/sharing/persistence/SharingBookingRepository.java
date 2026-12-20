package edu.university.mercedes.sharing.persistence;
import edu.university.mercedes.sharing.domain.SharingBooking;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.*;
public interface SharingBookingRepository extends JpaRepository<SharingBooking, UUID> {
    @Query("select (count(b)>0) from SharingBooking b where b.vehicle.id=:vehicle and b.status in :statuses and b.startAt<:endAt and b.endAt>:startAt")
    boolean overlaps(@Param("vehicle") UUID vehicle,@Param("statuses") List<String> statuses,@Param("startAt") OffsetDateTime startAt,@Param("endAt") OffsetDateTime endAt);
    List<SharingBooking> findByUserIdOrderByCreatedAtDesc(UUID userId);
    List<SharingBooking> findByStatusOrderByCreatedAtAsc(String status);
}
