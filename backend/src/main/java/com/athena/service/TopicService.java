package com.athena.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.athena.dto.TopicDto;
import com.athena.dto.TopicRequest;
import com.athena.model.Subject;
import com.athena.model.Topic;
import com.athena.repository.ContentItemRepository;
import com.athena.repository.SubjectRepository;
import com.athena.repository.TopicRepository;
import com.athena.security.CurrentUserService;

/**
 * Business logic for Topics. A topic is "owned" if its parent subject is owned
 * by the current user. @Transactional keeps the session open so lazy
 * associations (topic.subject.owner) resolve.
 */
@Service
@Transactional
public class TopicService {

    private final TopicRepository topics;
    private final SubjectRepository subjects;
    private final ContentItemRepository contentItems;
    private final CurrentUserService currentUser;

    public TopicService(TopicRepository topics, SubjectRepository subjects,
                        ContentItemRepository contentItems, CurrentUserService currentUser) {
        this.topics = topics;
        this.subjects = subjects;
        this.contentItems = contentItems;
        this.currentUser = currentUser;
    }

    public List<TopicDto> listBySubject(Long subjectId) {
        requireOwnedSubject(subjectId); // confirms the subject is ours before listing
        return topics.findBySubjectIdOrderByOrderIndexAsc(subjectId)
                .stream().map(this::toDto).toList();
    }

    public TopicDto create(TopicRequest request) {
        Subject subject = requireOwnedSubject(request.subjectId());
        Topic topic = new Topic();
        topic.setTitle(request.title());
        topic.setOrderIndex(request.orderIndex());
        topic.setSubject(subject);
        return toDto(topics.save(topic));
    }

    public TopicDto update(Long id, TopicRequest request) {
        Topic topic = requireOwnedTopic(id);
        topic.setTitle(request.title());
        topic.setOrderIndex(request.orderIndex());
        return toDto(topics.save(topic));
    }

    public void delete(Long id) {
        Topic topic = requireOwnedTopic(id);
        contentItems.deleteByTopicId(id); // remove children first
        topics.delete(topic);
    }

    private Subject requireOwnedSubject(Long subjectId) {
        Subject subject = subjects.findById(subjectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found"));
        if (!subject.getOwner().getId().equals(currentUser.get().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found");
        }
        return subject;
    }

    private Topic requireOwnedTopic(Long id) {
        Topic topic = topics.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));
        if (!topic.getSubject().getOwner().getId().equals(currentUser.get().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found");
        }
        return topic;
    }

    private TopicDto toDto(Topic t) {
        return new TopicDto(t.getId(), t.getSubject().getId(), t.getTitle(), t.getOrderIndex());
    }
}
