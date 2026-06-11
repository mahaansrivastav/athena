package com.athena.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.athena.model.ContentItem;
import com.athena.model.ContentType;
import com.athena.model.Subject;
import com.athena.model.Topic;
import com.athena.model.User;
import com.athena.repository.ContentItemRepository;
import com.athena.repository.SubjectRepository;
import com.athena.repository.TopicRepository;
import com.athena.repository.UserRepository;

/**
 * Inserts a little sample data on startup so the app isn't empty while we build.
 *
 * - @Profile("local") means this runs ONLY in local development, never in prod.
 * - CommandLineRunner.run() executes once, right after the app starts.
 * - We only seed when the database is empty, so restarting won't duplicate data.
 */
@Component
@Profile("local")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final ContentItemRepository contentItems;

    // Spring injects the repositories through the constructor.
    public DataSeeder(UserRepository users, SubjectRepository subjects,
                      TopicRepository topics, ContentItemRepository contentItems) {
        this.users = users;
        this.subjects = subjects;
        this.topics = topics;
        this.contentItems = contentItems;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return; // already seeded
        }

        User user = new User();
        user.setName("Demo Learner");
        user.setEmail("demo@athena.local");
        user.setPasswordHash("(set in Phase 3)"); // real hashing comes later
        users.save(user);

        Subject subject = new Subject();
        subject.setTitle("Spring Boot Basics");
        subject.setDescription("Getting started with Spring Boot and JPA.");
        subject.setOwner(user);
        subjects.save(subject);

        Topic topic = new Topic();
        topic.setTitle("Introduction");
        topic.setOrderIndex(0);
        topic.setSubject(subject);
        topics.save(topic);

        ContentItem item = new ContentItem();
        item.setTitle("What is Spring Boot?");
        item.setKind("Notes");
        item.setContentType(ContentType.MARKDOWN);
        item.setContent("# Spring Boot\n\nSpring Boot makes it easy to create "
                + "stand-alone Spring applications with minimal configuration.");
        item.setOrderIndex(0);
        item.setTopic(topic);
        contentItems.save(item);

        System.out.println("[DataSeeder] Seeded sample subject/topic/content.");
    }
}
