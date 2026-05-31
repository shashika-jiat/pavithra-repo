package lk.jiat.slsmartfashion.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "address")
public class Address extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "line_one", nullable = false, length = 200)
    private String lineOne;

    @Column(name = "line_two", length = 200)
    private String lineTwo = "";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @Column(name = "postal_code", nullable = false, length = 10)
    private String postalCode;

    @Column(nullable = false, length = 15)
    private String mobile;

    @Column(name = "is_primary")
    private boolean isPrimary = false;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getLineOne() { return lineOne; }
    public void setLineOne(String lineOne) { this.lineOne = lineOne; }
    public String getLineTwo() { return lineTwo; }
    public void setLineTwo(String lineTwo) { this.lineTwo = lineTwo; }
    public City getCity() { return city; }
    public void setCity(City city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public boolean isPrimary() { return isPrimary; }
    public void setPrimary(boolean primary) { isPrimary = primary; }
}
