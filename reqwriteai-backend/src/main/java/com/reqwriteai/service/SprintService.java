package com.reqwriteai.service;

import com.reqwriteai.entity.Project;
import com.reqwriteai.entity.Sprint;
import com.reqwriteai.entity.UserStory;
import com.reqwriteai.exception.ResourceNotFoundException;
import com.reqwriteai.repository.ProjectRepository;
import com.reqwriteai.repository.SprintRepository;
import com.reqwriteai.repository.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final UserStoryRepository userStoryRepository;

    public Sprint createSprint(UUID projectId, String name, LocalDate startDate, LocalDate endDate, String goal) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        Sprint sprint = new Sprint();
        sprint.setProject(project);
        sprint.setName(name);
        sprint.setStartDate(startDate);
        sprint.setEndDate(endDate);
        sprint.setGoal(goal);
        sprint.setStatus(Sprint.SprintStatus.PLANNED);

        return sprintRepository.save(sprint);
    }

    public List<Sprint> getSprintsByProject(UUID projectId) {
        return sprintRepository.findByProjectId(projectId);
    }

    @Transactional
    public Sprint addStoriesToSprint(UUID sprintId, List<UUID> storyIds) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", sprintId));

        List<UserStory> stories = userStoryRepository.findAllById(storyIds);

        for (UserStory story : stories) {
            story.setSprint(sprint);
        }

        userStoryRepository.saveAll(stories);
        return sprint;
    }

    @Transactional
    public Sprint removeStoriesFromSprint(List<UUID> storyIds) {
        List<UserStory> stories = userStoryRepository.findAllById(storyIds);

        // İlk story'den sprinti bul (dönüş değeri için)
        Sprint sprint = null;
        if (!stories.isEmpty()) {
            sprint = stories.get(0).getSprint();
        }

        for (UserStory story : stories) {
            story.setSprint(null);
        }

        userStoryRepository.saveAll(stories);
        return sprint;
    }

    @Transactional
    public Sprint startSprint(UUID sprintId) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", sprintId));

        sprint.setStatus(Sprint.SprintStatus.ACTIVE);
        return sprintRepository.save(sprint);
    }

    @Transactional
    public Sprint completeSprint(UUID sprintId) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", sprintId));

        sprint.setStatus(Sprint.SprintStatus.COMPLETED);

        // Tamamlanmamış storyleri boşa çıkar veya backlog'a at
        // (Şimdilik sprintte kalıyorlar ama statüleri 'DONE' değilse backlog'a
        // atılabilir)

        return sprintRepository.save(sprint);
    }
}
