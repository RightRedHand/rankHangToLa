package com.rankhangtola.backend.service;

import com.rankhangtola.backend.entity.RankProject;

import java.util.List;

public interface RankProjectService {
    Long createProject(RankProject project);
    int updateProject(RankProject project);
    int deleteProject(Long id);
    RankProject getProjectById(Long id);
    List<RankProject> getAllProjects();
}