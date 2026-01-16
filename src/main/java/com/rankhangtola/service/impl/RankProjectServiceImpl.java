package com.rankhangtola.backend.service.impl;

import com.rankhangtola.backend.entity.RankProject;
import com.rankhangtola.backend.mapper.RankProjectMapper;
import com.rankhangtola.backend.service.RankProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RankProjectServiceImpl implements RankProjectService {

    @Autowired
    private RankProjectMapper rankProjectMapper;

    @Override
    public Long createProject(RankProject project) {
        rankProjectMapper.insert(project);
        return project.getId();
    }

    @Override
    public int updateProject(RankProject project) {
        return rankProjectMapper.update(project);
    }

    @Override
    public int deleteProject(Long id) {
        return rankProjectMapper.deleteById(id);
    }

    @Override
    public RankProject getProjectById(Long id) {
        return rankProjectMapper.selectById(id);
    }

    @Override
    public List<RankProject> getAllProjects() {
        return rankProjectMapper.selectAll();
    }
}