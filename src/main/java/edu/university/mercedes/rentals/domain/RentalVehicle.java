package edu.university.mercedes.rentals.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity @Table(name="rental_vehicles")
public class RentalVehicle {
    @Id private UUID id;
    @Column(name="model_name",nullable=false,length=100) private String modelName;
    @Column(name="daily_rate",nullable=false,precision=12,scale=2) private BigDecimal dailyRate;
    @Column(nullable=false,length=3) private String currency;
    @Column(nullable=false,length=80) private String city;
    @Column(name="image_url",length=500) private String imageUrl;
    @Column(nullable=false) private boolean active;
    @Column(length=40) private String generation;
    @Column(name="edition_note",length=500) private String editionNote;
    @Column(name="weekly_rate",precision=12,scale=2) private BigDecimal weeklyRate;
    @Column(name="monthly_rate",precision=12,scale=2) private BigDecimal monthlyRate;
    @Column(columnDefinition="text") private String specifications;
    @Column(name="rental_conditions",columnDefinition="text") private String rentalConditions;
    @Column(name="contact_information",length=200) private String contactInformation;
    @Column(name="delivery_fee",nullable=false,precision=12,scale=2) private BigDecimal deliveryFee;
    @Column(name="image_credit",length=300) private String imageCredit;
    @Column(name="image_source_url",length=700) private String imageSourceUrl;
    @Column(name="edition_note_ru",columnDefinition="text") private String editionNoteRu;
    @Column(name="edition_note_ky",columnDefinition="text") private String editionNoteKy;
    @Column(name="specifications_ru",columnDefinition="text") private String specificationsRu;
    @Column(name="specifications_ky",columnDefinition="text") private String specificationsKy;
    @Column(name="conditions_ru",columnDefinition="text") private String conditionsRu;
    @Column(name="conditions_ky",columnDefinition="text") private String conditionsKy;
    @Column(name="contact_ru",columnDefinition="text") private String contactRu;
    @Column(name="contact_ky",columnDefinition="text") private String contactKy;
    protected RentalVehicle(){}
    public UUID getId(){return id;} public String getModelName(){return modelName;} public BigDecimal getDailyRate(){return dailyRate;} public String getCurrency(){return currency;} public String getCity(){return city;} public String getImageUrl(){return imageUrl;}
    public String getGeneration(){return generation;} public String getEditionNote(){return editionNote;} public BigDecimal getWeeklyRate(){return weeklyRate;} public BigDecimal getMonthlyRate(){return monthlyRate;} public String getSpecifications(){return specifications;} public String getRentalConditions(){return rentalConditions;} public String getContactInformation(){return contactInformation;}
    public BigDecimal getDeliveryFee(){return deliveryFee;}
    public String getImageCredit(){return imageCredit;} public String getImageSourceUrl(){return imageSourceUrl;}
    public void updateRates(BigDecimal daily, BigDecimal weekly, BigDecimal monthly, BigDecimal delivery) {
        dailyRate=daily; weeklyRate=weekly; monthlyRate=monthly; deliveryFee=delivery;
    }
    public String localized(String language, String en, String ru, String ky) {
        String value = switch (language) { case "ru" -> ru; case "ky" -> ky; default -> en; };
        return value == null ? en : value;
    }
    public String edition(String lang){return localized(lang,editionNote,editionNoteRu,editionNoteKy);}
    public String specs(String lang){return localized(lang,specifications,specificationsRu,specificationsKy);}
    public String conditions(String lang){return localized(lang,rentalConditions,conditionsRu,conditionsKy);}
    public String contact(String lang){return localized(lang,contactInformation,contactRu,contactKy);}
    public BigDecimal quote(long days){
        if(days<1) throw new IllegalArgumentException("Rental duration must be positive.");
        long months=days/30, remaining=days%30;
        long weeks=remaining/7, extraDays=remaining%7;
        return monthlyRate.multiply(BigDecimal.valueOf(months))
            .add(weeklyRate.multiply(BigDecimal.valueOf(weeks)))
            .add(dailyRate.multiply(BigDecimal.valueOf(extraDays)));
    }
}
