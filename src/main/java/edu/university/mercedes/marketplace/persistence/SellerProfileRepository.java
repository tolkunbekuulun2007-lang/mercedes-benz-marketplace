package edu.university.mercedes.marketplace.persistence;
import edu.university.mercedes.marketplace.domain.SellerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface SellerProfileRepository extends JpaRepository<SellerProfile,UUID> { }
