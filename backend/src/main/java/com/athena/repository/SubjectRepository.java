package com.athena.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.athena.model.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    // All subjects belonging to one user (so each user sees only their own).
    List<Subject> findByOwnerId(Long ownerId);
}
