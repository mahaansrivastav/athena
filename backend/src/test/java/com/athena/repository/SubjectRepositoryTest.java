package com.athena.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.athena.model.Subject;
import com.athena.model.User;

/**
 * Verifies that subjects are saved and can be looked up by their owner.
 */
@DataJpaTest
class SubjectRepositoryTest {

    @Autowired
    private UserRepository users;

    @Autowired
    private SubjectRepository subjects;

    @Test
    void savesSubjectAndFindsItByOwner() {
        // given: a saved user
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@athena.local");
        user.setPasswordHash("hash");
        users.save(user);

        // and: a subject owned by that user
        Subject subject = new Subject();
        subject.setTitle("Data Structures");
        subject.setOwner(user);
        subjects.save(subject);

        // when: we query subjects by owner id
        List<Subject> found = subjects.findByOwnerId(user.getId());

        // then: we get exactly that subject back
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getTitle()).isEqualTo("Data Structures");
        assertThat(found.get(0).getOwner().getEmail()).isEqualTo("test@athena.local");
    }
}
