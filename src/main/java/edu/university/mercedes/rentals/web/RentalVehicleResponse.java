package edu.university.mercedes.rentals.web;
import edu.university.mercedes.rentals.domain.RentalVehicle;
import java.math.BigDecimal;
import java.util.UUID;
public record RentalVehicleResponse(UUID id, String modelName, String generation, String editionNote,
        BigDecimal dailyRate, BigDecimal weeklyRate, BigDecimal monthlyRate, String currency,
        String city, String imageUrl, String specifications, String rentalConditions, String contactInformation, BigDecimal deliveryFee,
        String imageCredit, String imageSourceUrl) {
    public static RentalVehicleResponse from(RentalVehicle v) {
        String lang = org.springframework.context.i18n.LocaleContextHolder.getLocale().getLanguage();
        return new RentalVehicleResponse(v.getId(), v.getModelName(), v.getGeneration(), v.edition(lang),
                v.getDailyRate(), v.getWeeklyRate(), v.getMonthlyRate(), v.getCurrency(), v.getCity(),
                v.getImageUrl(), v.specs(lang), v.conditions(lang), v.contact(lang), v.getDeliveryFee(),v.getImageCredit(),v.getImageSourceUrl());
    }
}
