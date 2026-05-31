package lk.jiat.slsmartfashion.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "status")
@NamedQuery(name = "Status.findByValue", query = "FROM Status s WHERE s.value = :value")
public class Status {
    public enum Type {
        PENDING, VERIFIED, APPROVED, REJECTED, INACTIVE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 30)
    private String value;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}
