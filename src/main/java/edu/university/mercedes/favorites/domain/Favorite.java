package edu.university.mercedes.favorites.domain;

import edu.university.mercedes.account.domain.UserAccount;
import edu.university.mercedes.marketplace.domain.MarketplaceListing;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "favorites")
public class Favorite {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "user_id", nullable = false) private UserAccount user;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "listing_id") private MarketplaceListing listing;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected Favorite() { }
    public Favorite(UserAccount user, MarketplaceListing listing) { this.id=UUID.randomUUID();this.user=user;this.listing=listing;this.createdAt=Instant.now(); }
    public UUID getId(){return id;} public UserAccount getUser(){return user;} public MarketplaceListing getListing(){return listing;}
}
