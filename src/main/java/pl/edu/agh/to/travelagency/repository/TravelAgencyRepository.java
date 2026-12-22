package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.TravelAgency;

import java.util.Optional;
import java.util.UUID;

public interface TravelAgencyRepository extends JpaRepository<TravelAgency, UUID> {
    Optional<TravelAgency> findByTaxId(String taxId);
}