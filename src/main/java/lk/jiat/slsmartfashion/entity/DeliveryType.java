package lk.jiat.slsmartfashion.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "delivery_type")
@NamedQuery(name = "DeliveryType.findByName", query = "FROM DeliveryType d WHERE d.name = :name")
public class DeliveryType {
    public enum Value {
        WITHIN_CITY, OUT_OF_CITY
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private double price;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
