package edu.university.mercedes.marketplace.web;
import edu.university.mercedes.marketplace.domain.MarketplaceInquiry;import java.time.Instant;import java.util.UUID;
public record InquiryResponse(UUID id,UUID listingId,String modelName,int year,String city,String message,String buyerName,String buyerEmail,Instant createdAt){static InquiryResponse from(MarketplaceInquiry i){var l=i.getListing();return new InquiryResponse(i.getId(),l.getId(),l.getModelName(),l.getYear(),l.getCity(),i.getMessage(),i.getBuyer().getDisplayName(),i.getBuyer().getEmail(),i.getCreatedAt());}}
