package com.athena.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.athena.dto.SubjectDto;
import com.athena.dto.SubjectRequest;
import com.athena.model.Subject;
import com.athena.model.Topic;
import com.athena.repository.ContentItemRepository;
import com.athena.repository.SubjectRepository;
import com.athena.repository.TopicRepository;
import com.athena.security.CurrentUserService;

/**
 * Business logic for Subjects. Every method works only on the current user's
 * own data - requireOwned() is the single gate that enforces that.
 *
 * @Transactional at class level keeps one DB session open per method, so lazy
 * associations (like subject.owner) can be read safely (open-in-view is off).
 */
@Service
@Transactional
public class SubjectService {

    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final ContentItemRepository contentItems;
    private final CurrentUserService currentUser;

    public SubjectService(SubjectRepository subjects, TopicRepository topics,
                          ContentItemRepository contentItems, CurrentUserService currentUser) {
        this.subjects = subjects;
        this.topics = topics;
        this.contentItems = contentItems;
        this.currentUser = currentUser;
    }

    public List<SubjectDto> listMine() {
        return subjects.findByOwnerId(currentUser.get().getId())
                .stream().map(this::toDto).toList();
    }

    public SubjectDto get(Long id) {
        return toDto(requireOwned(id));
    }

    public SubjectDto create(SubjectRequest request) {
        Subject subject = new Subject();
        subject.setTitle(request.title());
        subject.setDescription(request.description());
        subject.setOwner(currentUser.get());
        return toDto(subjects.save(subject));
    }

    public SubjectDto update(Long id, SubjectRequest request) {
        Subject subject = requireOwned(id);
        subject.setTitle(request.title());
        subject.setDescription(request.description());
        return toDto(subjects.save(subject));
    }

    public void delete(Long id) {
        Subject subject = requireOwned(id);
        // No DB-level cascade, so remove children first: each topic's content, then topics.
        for (Topic topic : topics.findBySubjectIdOrderByOrderIndexAsc(id)) {
            contentItems.deleteByTopicId(topic.getId());
        }
        topics.deleteAll(topics.findBySubjectIdOrderByOrderIndexAsc(id));
        subjects.delete(subject);
    }

    /** Loads a subject and confirms it belongs to the current user, else 404. */
    private Subject requireOwned(Long id) {
        Subject subject = subjects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found"));
        if (!subject.getOwner().getId().equals(currentUser.get().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found");
        }
        return subject;
    }

    private SubjectDto toDto(Subject s) {
        return new SubjectDto(s.getId(), s.getTitle(), s.getDescription());
    }
}
