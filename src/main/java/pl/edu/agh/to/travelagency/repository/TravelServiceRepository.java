package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.TravelService;

import java.util.UUID;

public interface TravelServiceRepository extends JpaRepository<TravelService, UUID> {
}