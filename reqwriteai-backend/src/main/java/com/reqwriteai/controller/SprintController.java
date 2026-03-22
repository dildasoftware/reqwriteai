package com.reqwriteai.controller;

import com.reqwriteai.entity.Sprint;
import com.reqwriteai.service.SprintService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sprints")
@RequiredArgsConstructor
public class SprintController {

    private final SprintService sprintService;

    @PostMapping("/project/{projectId}")
    public ResponseEntity<Sprint> createSprint(
            @PathVariable UUID projectId,
            @RequestBody CreateSprintRequest request) {

        Sprint sprint = sprintService.createSprint(projectId, request.name(), request.startDate(), request.endDate(),
                request.goal());
        return ResponseEntity.ok(sprint);
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Sprint>> getSprints(@PathVariable UUID projectId) {
        return ResponseEntity.ok(sprintService.getSprintsByProject(projectId));
    }

    @PostMapping("/{sprintId}/stories")
    public ResponseEntity<Sprint> addStories(
            @PathVariable UUID sprintId,
            @RequestBody List<UUID> storyIds) {
        return ResponseEntity.ok(sprintService.addStoriesToSprint(sprintId, storyIds));
    }

    @DeleteMapping("/{sprintId}/stories")
    public ResponseEntity<Sprint> removeStories(
            @RequestBody List<UUID> storyIds) {
        return ResponseEntity.ok(sprintService.removeStoriesFromSprint(storyIds));
    }

    @PutMapping("/{sprintId}/start")
    public ResponseEntity<Sprint> startSprint(@PathVariable UUID sprintId) {
        return ResponseEntity.ok(sprintService.startSprint(sprintId));
    }

    @PutMapping("/{sprintId}/complete")
    public ResponseEntity<Sprint> completeSprint(@PathVariable UUID sprintId) {
        return ResponseEntity.ok(sprintService.completeSprint(sprintId));
    }

    // DTO (Inner Record)
    public record CreateSprintRequest(String name, LocalDate startDate, LocalDate endDate, String goal) {
    }
}
