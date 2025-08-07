package com.retro.backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "username"),
                @UniqueConstraint(columnNames = "email")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 20)
    private String username;

    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    @Size(max = 120)  // BCrypt hashes are ~60 characters, giving extra room
    private String password;

    @NotBlank
    @Size(max = 2)
    private String country;
    
    // Additional location fields (auto-populated from IP)
    @Size(max = 100)
    private String city;
    
    @Size(max = 100)
    private String region;
    
    @Size(max = 50)
    private String timezone;
    
    private Double latitude;
    
    private Double longitude;

    public User(String username, String email, String password, String country) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.country = country;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getCountry() {
        return country;
    }
}