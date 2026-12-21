package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;
import org.hibernate.Hibernate;
import pl.edu.agh.to.travelagency.model.person.Client;
import pl.edu.agh.to.travelagency.model.person.Person;
import pl.edu.agh.to.travelagency.model.vacation.Vacation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_agency_id", nullable = false)
    private TravelAgency travelAgency;

    @Column(nullable = false, unique = true)
    private String contractNumber;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vacation_id", nullable = false, unique = true)
    private Vacation vacation;

    private LocalDate signingDate;

    private String status;

    @OneToOne(mappedBy = "contract", cascade = CascadeType.REMOVE)
    private PaymentDue paymentDue;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.REMOVE)
    private List<ContractServiceItem> serviceItems = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "contract_participants",
            joinColumns = @JoinColumn(name = "contract_id"),
            inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    private Set<Person> participants = new HashSet<>();

    protected Contract() {}

    public Contract(Client client, TravelAgency travelAgency, String contractNumber, Vacation vacation) {
        this.client = Objects.requireNonNull(client);
        this.travelAgency = Objects.requireNonNull(travelAgency);
        this.contractNumber = Objects.requireNonNull(contractNumber);
        this.vacation = Objects.requireNonNull(vacation);
        client.getContracts().add(this);
        travelAgency.getContracts().add(this);
    }

    public Contract(Client client, TravelAgency travelAgency, String contractNumber, Vacation vacation, LocalDate signingDate) {
        this(client, travelAgency, contractNumber, vacation);
        this.signingDate = signingDate;
        // TODO more fields
    }

    public UUID getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = Objects.requireNonNull(client);
    }

    public TravelAgency getTravelAgency() {
        return travelAgency;
    }

    public void setTravelAgency(TravelAgency travelAgency) {
        this.travelAgency = Objects.requireNonNull(travelAgency);
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = Objects.requireNonNull(contractNumber);
    }

    public LocalDate getSigningDate() {
        return signingDate;
    }

    public void setSigningDate(LocalDate signingDate) {
        this.signingDate = signingDate;
    }

    public Set<Person> getParticipants() {
        return participants;
    }

    public Vacation getVacation() { return vacation; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public PaymentDue getPaymentDue() { return paymentDue; }

    public void setPaymentDue(PaymentDue paymentDue) { this.paymentDue = paymentDue; }

    public List<ContractServiceItem> getServiceItems() { return serviceItems; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Contract that = (Contract) o;
        return getContractNumber() != null && Objects.equals(getContractNumber(), that.getContractNumber());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getContractNumber());
    }
}
