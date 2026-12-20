package pl.edu.agh.to.travelagency.model.person;

import jakarta.persistence.*;
import org.hibernate.Hibernate;
import pl.edu.agh.to.travelagency.model.Contract;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class Client {

    @Id
    private UUID id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "person_id")
    private Person person;

    private String email;
    private String phone;
    private String address;

    @OneToMany(mappedBy = "client")
    private Set<Contract> contracts = new HashSet<>();

    protected Client() {}

    public Client(Person person) {
        this.person = Objects.requireNonNull(person);
        person.setClientProfile(this);
    }

    public Client(Person person, String email, String phone, String address) {
        this(person);
        this.email = Objects.requireNonNull(email);
        this.phone = Objects.requireNonNull(phone);
        this.address = Objects.requireNonNull(address);
    }

    public UUID getId() {
        return id;
    }

    public Person getPerson() {
        return person;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Set<Contract> getContracts() {
        return contracts;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Client client = (Client) o;
        return getId() != null && Objects.equals(getId(), client.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
