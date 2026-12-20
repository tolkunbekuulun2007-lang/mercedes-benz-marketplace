package edu.university.mercedes.marketplace.web;
import edu.university.mercedes.marketplace.application.MarketplaceInquiryService;import jakarta.validation.Valid;import org.springframework.http.HttpStatus;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import java.util.List;import java.util.UUID;
@RestController @RequestMapping("/api/v1") public class MarketplaceInquiryController{
 private final MarketplaceInquiryService service;public MarketplaceInquiryController(MarketplaceInquiryService service){this.service=service;}
 @PostMapping("/listings/{id}/inquiries") @ResponseStatus(HttpStatus.CREATED) public InquiryResponse send(Authentication a,@PathVariable UUID id,@Valid @RequestBody InquiryRequest request){return InquiryResponse.from(service.send(a,id,request.message()));}
 @GetMapping("/marketplace/inquiries") public List<InquiryResponse> inbox(Authentication a){return service.inbox(a).stream().map(InquiryResponse::from).toList();}
}
