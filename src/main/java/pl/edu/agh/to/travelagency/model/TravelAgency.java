package pl.edu.agh.to.travelagency.model;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class TravelAgency {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String taxId;

    private String name;
    private String email;
    private String phone;
    private String address;

    @OneToMany(mappedBy = "travelAgency")
    private Set<Contract> contracts =  new HashSet<>();

    protected TravelAgency() {}

    public TravelAgency(String taxId) {
        this.taxId = Objects.requireNonNull(taxId);
    }

    public TravelAgency(String taxId, String name, String email, String phone, String address) {
        this(taxId);
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
        this.phone = Objects.requireNonNull(phone);
        this.address = Objects.requireNonNull(address);
    }

    public UUID getId() {
        return id;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = Objects.requireNonNull(taxId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
        TravelAgency that = (TravelAgency) o;
        return getTaxId() != null && Objects.equals(getTaxId(), that.getTaxId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getTaxId());
    }
}
