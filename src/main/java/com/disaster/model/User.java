package com.disaster.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    // ================== ROLE INFO ==================
    // Default role 'USER' rahega, Admin ke liye hum manually 'ADMIN' set karenge
    @Column(nullable = false)
    private String role = "USER"; 

    @Column(nullable = true)
    private String phone;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column(nullable = true)
    private String otp;

    @Column(nullable = false)
    private boolean active = true;

    // ================== CONSTRUCTORS ==================

    public User() {
    }

    // Constructor updated: Role handle karne ke liye
    public User(String name, String email, String password, String role, String phone) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = (role == null) ? "USER" : role; // Agar role null ho toh default USER
        this.phone = phone;
        this.enabled = false;
        this.active = true;
    }

    // ================== GETTERS & SETTERS ==================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    // ❌ REMOVED: isPresent() aur orElse() yahan nahi hone chahiye.
    // Ye methods Repository ke return type (Optional<User>) ke hote hain.
}	