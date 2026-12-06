package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.repository.CrudRepository;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;

import java.util.UUID;

public interface VacationRepository extends CrudRepository<Vacation, UUID> {
}
