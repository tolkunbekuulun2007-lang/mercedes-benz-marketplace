package edu.university.mercedes.marketplace.domain;

import edu.university.mercedes.account.domain.UserAccount;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="seller_profiles")
public class SellerProfile {
    @Id @Column(name="user_id") private UUID id;
    @MapsId @OneToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="user_id") private UserAccount user;
    @Column(nullable=false,length=80) private String city;
    @Column(nullable=false,length=1000) private String biography;
    @Column(name="public_contact",length=200) private String publicContact;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected SellerProfile() { }
    public SellerProfile(UserAccount user) { this.user=user; this.id=user.getId(); }
    public void update(String city,String biography,String publicContact) {
        this.city=city.trim(); this.biography=biography.trim();
        this.publicContact=publicContact==null||publicContact.isBlank()?null:publicContact.trim(); this.updatedAt=Instant.now();
    }
    public UUID getId(){return id;} public UserAccount getUser(){return user;} public String getCity(){return city;}
    public String getBiography(){return biography;} public String getPublicContact(){return publicContact;}
    public Instant getUpdatedAt(){return updatedAt;}
}
