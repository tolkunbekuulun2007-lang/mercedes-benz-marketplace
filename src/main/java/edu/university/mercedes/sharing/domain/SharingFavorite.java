package edu.university.mercedes.sharing.domain;

import edu.university.mercedes.account.domain.UserAccount;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="sharing_favorites", uniqueConstraints=@UniqueConstraint(columnNames={"user_id","vehicle_id"}))
public class SharingFavorite {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="user_id",nullable=false) private UserAccount user;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="vehicle_id",nullable=false) private SharingVehicle vehicle;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected SharingFavorite() {}
    public SharingFavorite(UserAccount user, SharingVehicle vehicle){this.id=UUID.randomUUID();this.user=user;this.vehicle=vehicle;this.createdAt=Instant.now();}
    public SharingVehicle getVehicle(){return vehicle;}
}
