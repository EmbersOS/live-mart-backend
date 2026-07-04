package com.spring.livemart.model;

import jakarta.persistence.*;


@Entity
@Table(name = "addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String street_address;
    private String city;
    private String state;
    private String postal_code;
    private String country;
    private Double latitude;
    private Double longitude;
    private String label;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Address() {}

    public Address(Long id, String street_address, String city, String state, String postal_code, String country, Double latitude, Double longitude, String label, User user) {
        this.id = id;
        this.street_address = street_address;
        this.city = city;
        this.state = state;
        this.postal_code = postal_code;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.label = label;
        this.user = user;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStreet_address() { return street_address; }
    public void setStreet_address(String street_address) { this.street_address = street_address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostal_code() { return postal_code; }
    public void setPostal_code(String postal_code) { this.postal_code = postal_code; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
