package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;

import java.util.UUID;

public interface VacationRepository extends JpaRepository<Vacation, UUID> {
}