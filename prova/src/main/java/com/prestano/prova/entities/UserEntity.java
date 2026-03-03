package com.prestano.prova.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * @ The @Data Annotation automatically creates the equals() and hashCode() methods,
 * getters and setters(), etc., avoiding boilerplate code.
 * @ If I hadn't used it I would have had to manually create the methods, and it'll be repetitive.
 */

@Entity
@Table(name = "users")
@Data
public class UserEntity implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = true)
    private String name;

    @Column(nullable = false, unique = true)
    @Email
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER; // By default it's USER

    // @ Hibernates requires an empty constructor
    public UserEntity() {}

    // User Details Methods
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // It converts the ENUM into a list of roles.
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() {
        // To Spring the "username" is the email.
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    // By default, these methods are all active.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
