package edu.university.mercedes.marketplace.domain;

import edu.university.mercedes.account.domain.UserAccount;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class MarketplaceListingTest {
    @Test void editingAListingRequiresAnotherReview() {
        var owner=new UserAccount("seller@example.test","Seller","unused");
        var admin=new UserAccount("reviewer@example.test","Reviewer","unused");
        var data=new ListingData("G 63",2021,24000,new BigDecimal("12000000"),"Bishkek",
                "Vehicle description for testing.",null,3982,FuelType.PETROL,Transmission.AUTOMATIC,Drivetrain.MATIC,VehicleCondition.USED);
        var listing=new MarketplaceListing(owner,data);
        listing.verify(admin); assertEquals(ListingStatus.VERIFIED,listing.getStatus());
        listing.update(data); assertEquals(ListingStatus.PENDING,listing.getStatus());
        assertEquals(3982,listing.getEngineCc()); assertEquals(Drivetrain.MATIC,listing.getDrivetrain());
    }
    @Test void soldListingsMustFirstBeVerified() {
        var owner=new UserAccount("seller@example.test","Seller","unused");
        var listing=new MarketplaceListing(owner,"S 63",2020,1000,new BigDecimal("1000"),"KGS","Bishkek","Description",null);
        assertThrows(IllegalStateException.class,listing::markSold);
    }
}
