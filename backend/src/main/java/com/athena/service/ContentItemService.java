package com.athena.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.athena.dto.ContentItemDto;
import com.athena.dto.ContentItemRequest;
import com.athena.model.ContentItem;
import com.athena.model.Topic;
import com.athena.repository.ContentItemRepository;
import com.athena.repository.TopicRepository;
import com.athena.security.CurrentUserService;

/**
 * Business logic for ContentItems (notes/chapters/lessons). Ownership is checked
 * through the chain ContentItem -> Topic -> Subject -> owner.
 */
@Service
@Transactional
public class ContentItemService {

    private final ContentItemRepository contentItems;
    private final TopicRepository topics;
    private final CurrentUserService currentUser;

    public ContentItemService(ContentItemRepository contentItems, TopicRepository topics,
                              CurrentUserService currentUser) {
        this.contentItems = contentItems;
        this.topics = topics;
        this.currentUser = currentUser;
    }

    public List<ContentItemDto> listByTopic(Long topicId) {
        requireOwnedTopic(topicId);
        return contentItems.findByTopicIdOrderByOrderIndexAsc(topicId)
                .stream().map(this::toDto).toList();
    }

    public ContentItemDto get(Long id) {
        return toDto(requireOwned(id));
    }

    public ContentItemDto create(ContentItemRequest request) {
        Topic topic = requireOwnedTopic(request.topicId());
        ContentItem item = new ContentItem();
        apply(item, request);
        item.setTopic(topic);
        return toDto(contentItems.save(item));
    }

    public ContentItemDto update(Long id, ContentItemRequest request) {
        ContentItem item = requireOwned(id);
        apply(item, request);
        return toDto(contentItems.save(item));
    }

    public void delete(Long id) {
        contentItems.delete(requireOwned(id));
    }

    // Copies request fields onto the entity (shared by create + update).
    private void apply(ContentItem item, ContentItemRequest request) {
        item.setTitle(request.title());
        item.setKind(request.kind());
        item.setContentType(request.contentType());
        item.setContent(request.content());
        item.setOrderIndex(request.orderIndex());
    }

    private Topic requireOwnedTopic(Long topicId) {
        Topic topic = topics.findById(topicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));
        if (!topic.getSubject().getOwner().getId().equals(currentUser.get().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found");
        }
        return topic;
    }

    private ContentItem requireOwned(Long id) {
        ContentItem item = contentItems.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Content not found"));
        if (!item.getTopic().getSubject().getOwner().getId().equals(currentUser.get().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Content not found");
        }
        return item;
    }

    private ContentItemDto toDto(ContentItem c) {
        return new ContentItemDto(c.getId(), c.getTopic().getId(), c.getTitle(),
                c.getKind(), c.getContentType(), c.getContent(), c.getOrderIndex());
    }
}
