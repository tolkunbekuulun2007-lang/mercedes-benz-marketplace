package edu.university.mercedes.rentals.persistence;
import edu.university.mercedes.rentals.domain.RentalBooking;
import edu.university.mercedes.rentals.domain.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
public interface RentalBookingRepository extends JpaRepository<RentalBooking,UUID>{
 long countByStatus(BookingStatus status);
 @Query("select (count(b)>0) from RentalBooking b where b.vehicle.id=:vehicle and b.status in :statuses and b.startDate<:end and b.endDate>:start") boolean overlaps(@Param("vehicle") UUID vehicle,@Param("statuses") List<BookingStatus> statuses,@Param("start") LocalDate start,@Param("end") LocalDate end);
 List<RentalBooking> findByUserIdOrderByCreatedAtDesc(UUID userId);
 @Query("select b from RentalBooking b where b.status=:status order by b.createdAt") List<RentalBooking> findByStatus(@Param("status") BookingStatus status);
 @Query("select b from RentalBooking b where b.vehicle.id=:vehicle and b.status in :statuses and b.endDate>=:from order by b.startDate") List<RentalBooking> findUnavailablePeriods(@Param("vehicle") UUID vehicle,@Param("statuses") List<BookingStatus> statuses,@Param("from") LocalDate from);
}
