package edu.university.mercedes.marketplace.domain;
import edu.university.mercedes.account.domain.UserAccount;import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="marketplace_inquiries") public class MarketplaceInquiry{
 @Id private UUID id;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="listing_id",nullable=false) private MarketplaceListing listing;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="buyer_id",nullable=false) private UserAccount buyer;
 @Column(nullable=false,length=1200) private String message;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 protected MarketplaceInquiry(){}
 public MarketplaceInquiry(MarketplaceListing listing,UserAccount buyer,String message){id=UUID.randomUUID();this.listing=listing;this.buyer=buyer;this.message=message;createdAt=Instant.now();}
 public UUID getId(){return id;}public MarketplaceListing getListing(){return listing;}public UserAccount getBuyer(){return buyer;}public String getMessage(){return message;}public Instant getCreatedAt(){return createdAt;}
}
