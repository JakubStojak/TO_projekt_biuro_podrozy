package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.util.UUID;

@Entity
@Table(name = "service")
public class TravelService {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;
    private String description;
    private String category;
    @Enumerated(EnumType.STRING)
    private VacationType dedicatedVacationType;

    protected TravelService() {}

    public TravelService(String name, String description, String category, VacationType dedicatedVacationType) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.dedicatedVacationType = dedicatedVacationType;
    }

    public UUID getId() { return id; }

    public String getName() { return name; }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public VacationType getDedicatedVacationType() {
        return dedicatedVacationType;
    }
}