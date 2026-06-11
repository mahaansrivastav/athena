package com.athena.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.athena.model.Flashcard;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {

    List<Flashcard> findByTopicId(Long topicId);
}
