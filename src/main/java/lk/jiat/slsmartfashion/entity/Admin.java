package lk.jiat.slsmartfashion.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "admins")
@NamedQuery(name = "Admin.getByEmail", query = "FROM Admin a WHERE a.email = :email")
public class Admin implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 150, unique = true)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "created_at", updatable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }
    public String getFullName()      { return fullName; }
    public void setFullName(String v){ this.fullName = v; }
    public String getEmail()         { return email; }
    public void setEmail(String v)   { this.email = v; }
    public String getPassword()      { return password; }
    public void setPassword(String v){ this.password = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
