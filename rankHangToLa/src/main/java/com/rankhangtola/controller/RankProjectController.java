package com.rankhangtola.backend.controller;

import com.rankhangtola.backend.entity.RankProject;
import com.rankhangtola.backend.service.RankProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project")
public class RankProjectController {

    @Autowired
    private RankProjectService rankProjectService;

    @PostMapping
    public ResponseEntity<Long> createProject(@RequestBody RankProject project) {
        Long id = rankProjectService.createProject(project);
        return ResponseEntity.ok(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Integer> updateProject(@PathVariable Long id, @RequestBody RankProject project) {
        project.setId(id);
        int result = rankProjectService.updateProject(project);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> deleteProject(@PathVariable Long id) {
        int result = rankProjectService.deleteProject(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RankProject> getProjectById(@PathVariable Long id) {
        RankProject project = rankProjectService.getProjectById(id);
        return ResponseEntity.ok(project);
    }

    @GetMapping
    public ResponseEntity<List<RankProject>> getAllProjects() {
        List<RankProject> projects = rankProjectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }
}