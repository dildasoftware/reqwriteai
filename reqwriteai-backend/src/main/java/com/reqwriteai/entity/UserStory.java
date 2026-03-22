package com.reqwriteai.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "user_stories")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id")
    private Requirement requirement;

    @Column(nullable = false, length = 500)
    private String title;

    // "As a [asA], I want [iWant], so that [soThat]"
    @Column(name = "as_a", columnDefinition = "TEXT")
    private String asA;

    @Column(name = "i_want", columnDefinition = "TEXT")
    private String iWant;

    @Column(name = "so_that", columnDefinition = "TEXT")
    private String soThat;

    @ElementCollection
    @CollectionTable(name = "user_story_acceptance_criteria", joinColumns = @JoinColumn(name = "story_id"))
    @Column(columnDefinition = "TEXT")
    private List<String> acceptanceCriteria;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Priority priority;

    @Column(name = "story_points")
    private Integer storyPoints;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private StoryStatus status = StoryStatus.BACKLOG;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_id")
    private Sprint sprint;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public enum Priority {
        MUST, SHOULD, COULD, WONT
    }

    public enum StoryStatus {
        BACKLOG, TODO, IN_PROGRESS, IN_REVIEW, DONE
    }
}
