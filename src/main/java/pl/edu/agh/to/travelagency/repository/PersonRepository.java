package pl.edu.agh.to.travelagency.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.agh.to.travelagency.model.person.Person;

import java.util.UUID;

public interface PersonRepository extends JpaRepository<Person, UUID> {
}
