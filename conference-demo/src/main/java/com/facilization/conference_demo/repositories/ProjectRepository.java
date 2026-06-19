package com.facilization.conference_demo.repositories;

import com.facilization.conference_demo.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

}
