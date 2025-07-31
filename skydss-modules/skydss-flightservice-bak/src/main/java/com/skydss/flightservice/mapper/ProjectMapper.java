package com.skydss.flightservice.mapper;

import com.skydss.flightservice.domain.entity.Project;

import java.util.List;

public interface ProjectMapper {
    public List<Project> getProjectList(Project project);

    public int insertProject(Project project);

    public int updateProject(Project project);

    public int deleteProjectId(String projectId);

    public int updateStatus(Project project);
}
