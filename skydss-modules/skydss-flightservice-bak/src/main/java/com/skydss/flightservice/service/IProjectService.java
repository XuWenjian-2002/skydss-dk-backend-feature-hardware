package com.skydss.flightservice.service;

import com.skydss.flightservice.domain.entity.Project;

import java.util.List;

public interface IProjectService {
    public List<Project> getProjectList(Project project);

    public int insertProject(Project project);
    public int updateProject(Project project);
    public int deleteProjectId(String projectId);

    public int updateStatus(Project project);

}
