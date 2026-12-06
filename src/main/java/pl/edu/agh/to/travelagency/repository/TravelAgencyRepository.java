package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.repository.CrudRepository;
import pl.edu.agh.to.travelagency.model.TravelAgency;

import java.util.UUID;

public interface TravelAgencyRepository extends CrudRepository<TravelAgency, UUID> {
}
