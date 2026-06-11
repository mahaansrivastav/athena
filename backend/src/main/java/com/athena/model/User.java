package com.athena.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * An account that owns subjects, content, and quizzes.
 * Table is named "users" because "user" is a reserved word in PostgreSQL.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    // Stores a hashed password (we add real hashing in Phase 3 - never plain text).
    @Column(nullable = false)
    private String passwordHash;

    // Simple role string for now, e.g. "USER". Kept minimal on purpose.
    @Column(nullable = false)
    private String role = "USER";
}
