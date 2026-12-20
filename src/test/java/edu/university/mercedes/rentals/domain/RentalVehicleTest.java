package edu.university.mercedes.rentals.domain;

import edu.university.mercedes.account.domain.UserAccount;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class RentalVehicleTest {
    private final RentalVehicle vehicle = new RentalVehicle();
    RentalVehicleTest() {
        vehicle.updateRates(new BigDecimal("100"),new BigDecimal("600"),new BigDecimal("2400"),new BigDecimal("25"));
    }
    @Test void quotesMonthsWeeksAndRemainingDays() {
        assertEquals(new BigDecimal("3200"),vehicle.quote(39));
        assertEquals(new BigDecimal("700"),vehicle.quote(8));
        assertThrows(IllegalArgumentException.class,()->vehicle.quote(0));
    }
    @Test void bookingIncludesDeliveryOnlyWhenRequested() {
        var user=new UserAccount("test@example.test","Test user","unused");
        var start=LocalDate.of(2030,1,1);
        var booking=new RentalBooking(vehicle,user,start,start.plusDays(8),true);
        assertEquals(new BigDecimal("725"),booking.getTotalPrice());
        assertEquals(new BigDecimal("25"),booking.getDeliveryFee());
        assertTrue(booking.isDeliveryRequested());
    }
}
