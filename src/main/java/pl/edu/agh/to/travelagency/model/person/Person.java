package pl.edu.agh.to.travelagency.model.person;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String personalId;

    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;

    @OneToOne(mappedBy = "person")
    private Client clientProfile;

    protected Person() {}

    public Person(String personalId) {
        this.personalId = Objects.requireNonNull(personalId);
    }

    public Person(String personalId, String firstName, String lastName, LocalDate dateOfBirth) {
        this(personalId);
        this.firstName = Objects.requireNonNull(firstName);
        this.lastName = Objects.requireNonNull(lastName);
        this.dateOfBirth = Objects.requireNonNull(dateOfBirth);
    }

    public UUID getId() {
        return id;
    }

    public String getPersonalId() {
        return personalId;
    }

    public void setPersonalId(String personalId) {
        this.personalId = Objects.requireNonNull(personalId);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Client getClientProfile() {
        return clientProfile;
    }

    public void setClientProfile(Client clientProfile) {
        this.clientProfile = clientProfile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Person person = (Person) o;
        return getPersonalId() != null && Objects.equals(getPersonalId(), person.getPersonalId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getPersonalId());
    }
}
