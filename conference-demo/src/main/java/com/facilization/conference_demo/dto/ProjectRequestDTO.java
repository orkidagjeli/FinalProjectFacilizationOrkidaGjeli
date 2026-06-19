package com.facilization.conference_demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for creating/updating a project")
public class ProjectRequestDTO {
    @Schema(description = "Project name", example = "Website Redesign")
    @NotBlank
    @Size(min = 3, max = 50, message = "Project name must be between 3 and 50 characters")
    private String name;
    @Schema(description = "Project description", example = "Frontend redesign for landing page")
    private String description;


    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    //public Long getOwnerId() { return ownerId; }
  //  public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}