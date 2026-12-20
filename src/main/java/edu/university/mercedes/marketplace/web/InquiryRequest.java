package edu.university.mercedes.marketplace.web;
import jakarta.validation.constraints.AssertTrue;import jakarta.validation.constraints.NotBlank;import jakarta.validation.constraints.Size;
public record InquiryRequest(@NotBlank @Size(min=10,max=1200) String message,boolean shareEmail){@AssertTrue(message="Confirm that your account email may be shared with the seller.") public boolean isShareEmail(){return shareEmail;}}
