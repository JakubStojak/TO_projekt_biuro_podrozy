package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;
import pl.edu.agh.to.travelagency.model.vacation.VacationType;

import java.util.Objects;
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
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceProvider serviceProvider;
    @Enumerated(EnumType.STRING)
    private ServiceOption serviceOption;

    protected TravelService() {}

    public TravelService(String name, String description, String category, VacationType dedicatedVacationType, ServiceProvider serviceProvider) {
        this(name, description, category, dedicatedVacationType, serviceProvider, null);
    }

    public TravelService(String name, String description, String category, VacationType dedicatedVacationType,
                         ServiceProvider serviceProvider, ServiceOption serviceOption) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.dedicatedVacationType = dedicatedVacationType;
        this.serviceProvider = Objects.requireNonNull(serviceProvider);
        this.serviceOption = serviceOption;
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

    public ServiceProvider getServiceProvider() {
        return serviceProvider;
    }

    public ServiceOption getServiceOption() {
        return serviceOption;
    }

    public void setServiceOption(ServiceOption serviceOption) {
        this.serviceOption = serviceOption;
    }

    public void setName(String name) { this.name = name; }

    public void setDescription(String description) { this.description = description; }

    public void setCategory(String category) { this.category = category; }

    public void setDedicatedVacationType(VacationType dedicatedVacationType) {
        this.dedicatedVacationType = dedicatedVacationType;
    }

    public void setServiceProvider(ServiceProvider serviceProvider) {
        this.serviceProvider = Objects.requireNonNull(serviceProvider);
    }

    public ServiceProvider providerFor(VacationType vacationType) {
        return serviceOption != null ? serviceOption.providerFor(vacationType) : serviceProvider;
    }

    public boolean isExternalFor(VacationType vacationType) {
        if (serviceOption != null) {
            return serviceOption.isExternalFor(vacationType);
        }
        return vacationType == VacationType.DYNAMIC_PACKAGING || serviceProvider.isExternal();
    }

    @PrePersist
    void fillMissingProvider() {
        if (serviceProvider == null) {
            serviceProvider = serviceOption != null ? serviceOption.getDefaultProvider() : ServiceProvider.LOCAL_TOUR_COMPANY;
        }
    }
}