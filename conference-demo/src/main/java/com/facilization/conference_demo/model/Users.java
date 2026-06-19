package com.facilization.conference_demo.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.List;
@Entity   // markes a class as a database table
@Table(name = "users")
public class Users {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY) //IDENTITY = “Database handles ID auto-increment for me
        private Long id;

        @NotBlank
        @Size(min = 3)
        private String username;

        @NotBlank
        @Email
        private String email;

        @NotBlank
        @Size(min = 8)
        private String password;

        private LocalDateTime createdAt = LocalDateTime.now();

        // Relationships
        @JsonIgnore
        @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY)
        private List<Project> ownedProjects;

        @JsonIgnore
        @OneToMany(mappedBy = "assignee", fetch = FetchType.LAZY)
        private List<Task> assignedTasks;

        // -------------------------
        // GETTERS AND SETTERS
        // -------------------------
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public List<Project> getOwnedProjects() {
            return ownedProjects;
        }

        public void setOwnedProjects(List<Project> ownedProjects) {
            this.ownedProjects = ownedProjects;
        }

        public List<Task> getAssignedTasks() {
            return assignedTasks;
        }

        public void setAssignedTasks(List<Task> assignedTasks) {
            this.assignedTasks = assignedTasks;
        }
    }

