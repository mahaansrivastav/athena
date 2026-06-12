package com.athena.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.athena.model.ContentItem;

public interface ContentItemRepository extends JpaRepository<ContentItem, Long> {

    List<ContentItem> findByTopicIdOrderByOrderIndexAsc(Long topicId);

    // Used when deleting a topic - removes its content items first (no cascade configured).
    void deleteByTopicId(Long topicId);
}
