package com.athena.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A single piece of study material under a Topic.
 *
 * The same upload mechanism serves every purpose: the user picks a free-text
 * "kind" label (Chapter, Notes, Info, Lesson, ...) and the body is markdown or
 * HTML. This keeps the model flexible instead of having separate tables per type.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ContentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    // Free-text label chosen by the user: "Chapter", "Notes", "Lesson", etc.
    @Column(nullable = false)
    private String kind;

    // How to render "content": as markdown or as raw HTML.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentType contentType = ContentType.MARKDOWN;

    // The actual study material. @Lob = large text, so long notes are fine.
    @Lob
    @Column(nullable = false)
    private String content;

    @Column(nullable = false)
    private int orderIndex = 0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id")
    private Topic topic;
}
