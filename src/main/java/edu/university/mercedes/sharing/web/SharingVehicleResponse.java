package edu.university.mercedes.sharing.web;
import edu.university.mercedes.sharing.domain.SharingVehicle;
import java.math.BigDecimal;
import java.util.UUID;
public record SharingVehicleResponse(UUID id,String modelName,String generation,int modelYear,String city,String transmission,
 String category,BigDecimal hourlyRate,BigDecimal dailyRate,String currency,String imageUrl,String imageAlt,boolean available,
 boolean withDriver,boolean withoutDriver,BigDecimal driverHourlyFee,boolean customEdition) {
 public static SharingVehicleResponse from(SharingVehicle v){return new SharingVehicleResponse(v.getId(),v.getModelName(),v.getGeneration(),v.getModelYear(),v.getCity(),v.getTransmission(),v.getCategory(),v.getHourlyRate(),v.getDailyRate(),v.getCurrency(),v.getImageUrl(),v.getImageAlt(),v.isAvailable(),v.isWithDriver(),v.isWithoutDriver(),v.getDriverHourlyFee(),v.isCustomEdition());}
}
