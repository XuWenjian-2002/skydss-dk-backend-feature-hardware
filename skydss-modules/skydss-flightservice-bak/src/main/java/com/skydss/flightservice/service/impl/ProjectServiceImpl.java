package com.skydss.flightservice.service.impl;

import com.skydss.flightservice.domain.entity.Project;
import com.skydss.flightservice.mapper.ProjectMapper;
import com.skydss.flightservice.service.IProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectServiceImpl  implements IProjectService {

    @Autowired
    private ProjectMapper projectMapper;

    @Override
    public List<Project> getProjectList(Project project) {

        return  projectMapper.getProjectList(project);
    }

    public int insertProject(Project project) {
        return  projectMapper.insertProject(project);
    }

    @Override
    public int updateProject(Project project) {
        return projectMapper.updateProject(project);
    }

    @Override
    public int deleteProjectId(String projectId) {
        return projectMapper.deleteProjectId(projectId);
    }

    @Override
    public int updateStatus(Project project) {
        return projectMapper.updateStatus(project);
    }


}
