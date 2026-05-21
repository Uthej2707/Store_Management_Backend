package com.backend.store.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "users")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique username for login
    @Column(unique = true, nullable = false)
    private String username;

    // Encrypted password (BCrypt)
    @Column(nullable = false)
    private String password;

    // 🔥 Multiple roles (RBAC)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Column(name = "role")
    private Set<String> roles;

    // Optional but useful in real systems
    @Column(nullable = false)
    private boolean enabled = true;
}