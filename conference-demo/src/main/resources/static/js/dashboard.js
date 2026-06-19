const BASE_URL = "http://localhost:8081/api";
const userId = sessionStorage.getItem("userId");  // global we can use it in every function

// --------------------
// INIT DASHBOARD
// --------------------
window.onload = function () {

    const auth = sessionStorage.getItem("auth");
    const email = sessionStorage.getItem("email");
    const role = sessionStorage.getItem("role"); // we need to know the role of the user

    if (!auth) {
        window.location.href = "login.html";
        return;
    }

    // NOW role is defined
    if (role !== "ADMIN") {
        window.location.href = "user.html";
        return;
    }

        if (!userId) {
            console.warn("No userId found in session — re-login required.");
            window.location.href = "login.html";
            return;
        }

    if (email) {
        const el = document.getElementById("userEmail");
        if (el) el.innerText = email;
    }

    loadProjects(0);
    loadAllTasks();
    loadStats();
};
// --------------------
// AUTH HEADER
// --------------------
function getAuthHeader() {
    return sessionStorage.getItem("auth");
}

// --------------------
// LOAD STATS (temporary)
// --------------------
function loadStats() {

    Promise.all([
        fetch(`${BASE_URL}/tasks/due-today`, {
            method: "GET",
            headers: { "Authorization": getAuthHeader() }
        }).then(res => res.json()),

        fetch(`${BASE_URL}/projects?page=0&size=1000`, {
            method: "GET",
            headers: { "Authorization": getAuthHeader() }
        }).then(res => res.json())
    ])
    .then(([tasksResponse, projects]) => {

        // ✅ FIX: extract array safely
        const tasks = Array.isArray(tasksResponse)
            ? tasksResponse
            : (tasksResponse.content || []);

        // TOTAL TASKS
        document.getElementById("totalTasks").innerText = tasks.length;

        // TOTAL PROJECTS
        document.getElementById("totalProjects").innerText = projects.totalElements || 0;

        // TODAY
        const today = new Date();
        today.setHours(0, 0, 0, 0);

        const dueTodayCount = tasks.filter(t => {
            if (!t.dueDate) return false;

            const taskDate = new Date(t.dueDate);
            taskDate.setHours(0, 0, 0, 0);

            return taskDate.getTime() === today.getTime();
        }).length;

        document.getElementById("dueToday").innerText = dueTodayCount;
    })
    .catch(err => console.log("Stats error:", err));
}
// --------------------
// LOAD PROJECTS (PAGINATION)
// --------------------
function loadProjects(page = 0) {

    fetch(`${BASE_URL}/projects?page=${page}&size=10`, {
        method: "GET",
        headers: {
            "Authorization": getAuthHeader()
        }
    })
    .then(res => res.json())
    .then(data => {

        const projects = data.content;

        document.getElementById("totalProjects").innerText = data.totalElements;

           // SAVE PAGE INFO FIRST
                window.currentPage = data.number;
                window.totalPages = data.totalPages;

        const container = document.getElementById("projectsList");


        container.innerHTML = "";

        if (!projects || projects.length === 0) {
            container.innerHTML = `<div class="empty"><i class="ti ti-folder-off"></i>No projects yet</div>`;
            return;
        }

        projects.forEach(p => {
            const div = document.createElement("div");
            div.className = "project-card";

         div.innerHTML = `
             <div>
                 <div class="project-name">${p.name}</div>
                 <div class="project-meta">${p.description || ""}</div>
             </div>
             <div class="project-actions">
                <button class="icon-btn" onclick="openProjectTasksModal(${p.id}, \`${p.name}\`)">
                                <i class="ti ti-list"></i>
                            </button>
                 <button class="icon-btn" onclick="openEditProject(${p.id}, '${p.name}', '${p.description || ''}')" title="Edit project">
                     <i class="ti ti-pencil"></i>
                 </button>
                 <button class="icon-btn danger" onclick="deleteProject(${p.id})" title="Delete project">
                     <i class="ti ti-trash"></i>
                 </button>
             </div>
         `;

            container.appendChild(div);
        });

        renderPagination();
    })
    .catch(err => console.log("Projects error:", err));
}

//Pagination function

function renderPagination() {
    const container = document.getElementById("projectPagination");
    container.innerHTML = "";

    const page = window.currentPage || 0;
    const total = window.totalPages || 0;

    const prev = document.createElement("button");
    prev.innerText = "Prev";
    prev.disabled = page === 0;
    prev.onclick = () => loadProjects(page - 1);

    const info = document.createElement("span");
    info.innerText = ` Page ${page + 1} of ${total} `;

    const next = document.createElement("button");
    next.innerText = "Next";
    next.disabled = page >= total - 1;
    next.onclick = () => loadProjects(page + 1);

    container.appendChild(prev);
    container.appendChild(info);
    container.appendChild(next);
}

// --------------------
// LOAD TASKS
// --------------------

function loadAllTasks() {

    fetch(`${BASE_URL}/users/${userId}/tasks`, {
        headers: {
            "Authorization": getAuthHeader()
        }
    })
    .then(res => res.json())
    .then(data => {

        const tasks = Array.isArray(data)
            ? data
            : (data.content || []);

        window.allTasks = tasks;

        renderTasks(tasks);
    })
    .catch(err => console.log("Tasks error:", err));
}

function renderTasks(tasks) {

    const container = document.getElementById("tasksList");
    container.innerHTML = "";

    if (!tasks || tasks.length === 0) {
        container.innerHTML = `<div class="empty">No tasks found</div>`;
        return;
    }

    tasks.forEach(task => {

        const priorityClass = {
            LOW: "badge-low",
            MEDIUM: "badge-medium",
            HIGH: "badge-high"
        }[task.priority] || "badge-low";

        const statusClass = {
            TODO: "badge-todo",
            IN_PROGRESS: "badge-progress",
            COMPLETED: "badge-completed"
        }[task.status] || "badge-todo";

        const div = document.createElement("div");
        div.className = "task-card";

        div.innerHTML = `
            <div class="task-top">
                <span class="task-title">${task.title}</span>
                <div class="task-badges">
                    <span class="badge ${priorityClass}">${task.priority}</span>
                    <span class="badge ${statusClass}">${task.status}</span>
                </div>
            </div>
            <div class="task-desc">${task.description || ""}</div>
            <div class="task-footer">
                <span><i class="ti ti-calendar"></i> ${task.dueDate || "-"}</span>
                <div style="margin-left:auto; display:flex; gap:4px;">
                    <button class="icon-btn" onclick="openEditTask(${task.id})" title="Edit task">
                        <i class="ti ti-pencil"></i>
                    </button>
                    <button class="icon-btn danger" onclick="deleteTask(${task.id})" title="Delete task">
                        <i class="ti ti-trash"></i>
                    </button>
                    <button class="icon-btn" onclick="openComments(${task.id})" title="Comments">
                        <i class="ti ti-message-circle"></i>
                    </button>
                </div>
            </div>
        `;

        container.appendChild(div);
    });
}

// --------------------
// DELETE TASK
// --------------------
function deleteTask(id) {
    if (!confirm("Delete this task? This cannot be undone.")) return;

    fetch(`${BASE_URL}/tasks/${id}`, {
        method: "DELETE",
        headers: { "Authorization": getAuthHeader() }
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to delete task");
        loadAllTasks();
        loadStats();
        alert("Task deleted.");
    })
    .catch(err => {
        console.error(err);
        alert(err.message);
    });
}

// --------------------
// EDIT TASK
// --------------------
function openEditTask(id) {
    const task = (window.allTasks || []).find(t => t.id === id);
    if (!task) return;

    document.getElementById("editTaskId").value = task.id;
    document.getElementById("editTaskTitle").value = task.title || "";
    document.getElementById("editTaskDescription").value = task.description || "";
    document.getElementById("editTaskPriority").value = task.priority || "LOW";
    document.getElementById("editTaskStatus").value = task.status || "TODO";
    document.getElementById("editTaskDueDate").value = task.dueDate ? task.dueDate.split("T")[0] : "";

    document.getElementById("editTaskModal").classList.add("open");
}

function closeEditTaskModal() {
    document.getElementById("editTaskModal").classList.remove("open");
}

function submitEditTask() {
    const id = document.getElementById("editTaskId").value;

    const task = {
        title: document.getElementById("editTaskTitle").value,
        description: document.getElementById("editTaskDescription").value,
        priority: document.getElementById("editTaskPriority").value,
        status: document.getElementById("editTaskStatus").value,
        dueDate: document.getElementById("editTaskDueDate").value
    };

    fetch(`${BASE_URL}/tasks/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            "Authorization": getAuthHeader()
        },
        body: JSON.stringify(task)
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to update task");
        return res.json();
    })
    .then(() => {
        loadAllTasks();
        loadStats();
        closeEditTaskModal();
        alert("Task updated.");
    })
    .catch(err => {
        console.error(err);
        alert(err.message);
    });
}


// --------------------
// FILTER TASKS
// --------------------
function filterTasks(status, btn) {

    const tasks = window.allTasks || [];

    // ALL
    if (status === "ALL") {
        renderTasks(tasks);
        return;
    }

    // STATUS FILTERS
    if (status === "TODO" ||
        status === "IN_PROGRESS" ||
        status === "COMPLETED") {

        const filtered = tasks.filter(t => t.status === status);
        renderTasks(filtered);
        return;
    }

    // DUE TODAY FILTER
    if (status === "DUE_TODAY") {

        const todayStr = new Date().toISOString().split("T")[0];

        const filtered = tasks.filter(t =>
            String(t.dueDate).split("T")[0] === todayStr
        );

        renderTasks(filtered);
        return;
    }
}

// --------------------
// DUE TODAY
// --------------------
function loadDueToday() {

    const tasks = window.allTasks || [];

    const today = new Date();
    const todayStr = today.toISOString().split("T")[0];

    const filtered = tasks.filter(t => {

        if (!t.dueDate) return false;

        // normalize both to YYYY-MM-DD string
        const taskDateStr = String(t.dueDate).split("T")[0];

        return taskDateStr === todayStr;
    });

    renderTasks(filtered);
}

// --------------------
// CREATE TASK
// --------------------
function createTask() {

    const projectId = document.getElementById("taskProjectId").value;
    const userId = document.getElementById("taskAssigneeId").value;

    const task = {
        title: document.getElementById("taskTitle").value,
        description: document.getElementById("taskDescription").value,
        priority: document.getElementById("taskPriority").value,
        dueDate: document.getElementById("taskDueDate").value,
        status: "TODO"
    };

    fetch(`${BASE_URL}/projects/${projectId}/tasks?userId=${userId}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": getAuthHeader()
        },
        body: JSON.stringify(task)
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to create task");
        return res.json(); // NOW SAFE because DTO
    })
    .then(data => {
        console.log("Created task:", data);

        loadAllTasks();
        loadStats();

        // ✅ CLEAR FORM AFTER SUCCESS
        document.getElementById("taskTitle").value = "";
        document.getElementById("taskDescription").value = "";
        document.getElementById("taskPriority").value = "LOW";
        document.getElementById("taskDueDate").value = "";
        document.getElementById("taskProjectId").value = "";
        document.getElementById("taskAssigneeId").value = "";

        alert("Task created successfully!");
    })
    .catch(err => {
        console.error(err);
        alert(err.message);
    });
}

// --------------------
// CREATE PROJECT PLACEHOLDER
// --------------------
function openCreateProject() {
    alert("Next step: implement project creation modal + API");
}

function filterTasksByStatus(status, btn) {
    filterTasks(status);
}
 // add project modal
function openCreateProject() {
    document.getElementById("projectModal").classList.add("open");
}

function closeProjectModal() {
    document.getElementById("projectModal").classList.remove("open");
}

// click outside modal closes it
document.addEventListener("click", function (e) {
    const modal = document.getElementById("projectModal");

    if (e.target === modal) {
        closeProjectModal();
    }
});

// needed to create a project
function submitCreateProject() {

    const name = document.getElementById("projectName").value;
    const description = document.getElementById("projectDescription").value;
    const userId = document.getElementById("projectOwnerId").value;

    if (!name) {
        alert("Project name is required");
        return;
    }

    const project = {
        name: name,
        description: description
    };

    fetch(`${BASE_URL}/projects?userId=${userId}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": getAuthHeader()
        },
        body: JSON.stringify(project)
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to create project");
        return res.json();
    })
    .then(data => {

        loadProjects(0);
        loadStats();
        closeProjectModal();

        document.getElementById("projectName").value = "";
        document.getElementById("projectDescription").value = "";
        document.getElementById("projectOwnerId").value = "";

        alert("Project created successfully!");
    })
    .catch(err => {
        console.error(err);
        alert(err.message);
    });
}

// to delete a project

function deleteProject(id) {
    if (!confirm("Delete this project? This cannot be undone.")) return;

    fetch(`${BASE_URL}/projects/${id}`, {
        method: "DELETE",
        headers: { "Authorization": getAuthHeader() }
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to delete project");
        loadProjects(window.currentPage || 0);
        loadStats();
        alert("Project deleted.");
    })
    .catch(err => {
        console.error(err);
        alert(err.message);
    });
}

// --------------------
// EDIT PROJECT
// --------------------
function openEditProject(id, name, description) {
    document.getElementById("editProjectId").value = id;
    document.getElementById("editProjectName").value = name;
    document.getElementById("editProjectDescription").value = description;

    document.getElementById("editProjectModal").classList.add("open");
}

function closeEditProjectModal() {
    document.getElementById("editProjectModal").classList.remove("open");
}

function submitEditProject() {
    const id = document.getElementById("editProjectId").value;

    const project = {
        name: document.getElementById("editProjectName").value,
        description: document.getElementById("editProjectDescription").value
    };

    if (!project.name) {
        alert("Project name is required");
        return;
    }

    fetch(`${BASE_URL}/projects/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            "Authorization": getAuthHeader()
        },
        body: JSON.stringify(project)
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to update project");
        return res.json();
    })
    .then(() => {
        loadProjects(window.currentPage || 0);
        closeEditProjectModal();
        alert("Project updated.");
    })
    .catch(err => {
        console.error(err);
        alert(err.message);
    });
}

function logout() {
    sessionStorage.removeItem("auth");
    sessionStorage.removeItem("email");
    sessionStorage.removeItem("role");

    // optional cleanup if you store anything else
    sessionStorage.clear();

    window.location.href = "login.html";
}

function openComments(taskId) {
    document.getElementById("currentTaskId").value = taskId;
    document.getElementById("commentsModal").classList.add("open");

    loadComments(taskId);
}

function loadComments(taskId) {

    fetch(`${BASE_URL}/tasks/${taskId}/comments`, {
        headers: { "Authorization": getAuthHeader() }
    })
    .then(res => res.json())
    .then(data => {

        const comments = Array.isArray(data) ? data : (data.content || []);

        const container = document.getElementById("commentsList");
        container.innerHTML = "";

        if (comments.length === 0) {
            container.innerHTML = "<div class='empty'>No comments yet</div>";
            return;
        }

        comments.forEach(c => {
            const div = document.createElement("div");
            div.style.marginBottom = "10px";
            div.style.padding = "8px";
            div.style.background = "#fff";
            div.style.borderRadius = "8px";

            div.innerHTML = `
                <div style="font-size:12px;color:#888;">
                    ${c.username || "User"} • ${c.createdAt || ""}
                </div>
                <div style="font-size:13px;">
                    ${c.text}
                </div>
            `;

            container.appendChild(div);
        });
    })
    .catch(err => console.log(err));
}

function sendComment() {

    const taskId = document.getElementById("currentTaskId").value;
    console.log("CURRENT TASK ID:", taskId);
    const input = document.getElementById("commentInput");
    const message = input.value.trim();

    if (!message) return;

    const dto = {
            text: message
    };

    fetch(`${BASE_URL}/tasks/${taskId}/comments`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": getAuthHeader()
        },
        body: JSON.stringify(dto)
    })
    .then(res => res.json())
    .then(() => {
        input.value = "";
        loadComments(taskId); // refresh chat
    })
    .catch(err => console.log(err));
}
function closeComments() {
    const modal = document.getElementById("commentsModal");
    if (modal) {
        modal.classList.remove("open");
    }

}
    function searchTasks() {

        const query = document.getElementById("searchQuery").value;
        const status = document.getElementById("searchStatus").value;
        const priority = document.getElementById("searchPriority").value;

        let url = `${BASE_URL}/tasks/search?`;

        if (query)
            url += `query=${encodeURIComponent(query)}&`;

        if (status)
            url += `status=${status}&`;

        if (priority)
            url += `priority=${priority}&`;

        fetch(url, {
            headers: {
                "Authorization": getAuthHeader()
            }
        })
        .then(res => res.json())
        .then(tasks => {
            renderTasks(tasks);
        })
        .catch(err => console.log(err));
    }

    // open modal for showing all users
    function openCreateUserPage() {
        document.getElementById("userModal").classList.add("open");
        loadUsers(0);
    }
    function loadUsers(page = 0) {

        fetch(`${BASE_URL}/users?page=${page}&size=10`, {
            method: "GET",
            headers: {
                "Authorization": getAuthHeader()
            }
        })
        .then(res => res.json())
        .then(data => {

            const users = data.content;

            window.userCurrentPage = data.number;
            window.userTotalPages = data.totalPages;

            const container = document.getElementById("usersList");
            container.innerHTML = "";

            if (!users || users.length === 0) {
                container.innerHTML = "<div class='empty'>No users found</div>";
                return;
            }

            users.forEach(user => {

                const div = document.createElement("div");
                div.className = "project-card";

                div.innerHTML = `
                    <div>
                        <strong>${user.username || user.email}</strong>
                        <div>${user.email}</div>
                    </div>
                `;

                container.appendChild(div);
            });

            renderUserPagination();
        })
        .catch(err => console.error("Users error:", err));
    }
    function renderUserPagination() {

        const container = document.getElementById("userPagination");
        container.innerHTML = "";

        const page = window.userCurrentPage || 0;
        const total = window.userTotalPages || 0;

        const prev = document.createElement("button");
        prev.innerText = "Prev";
        prev.disabled = page === 0;
        prev.onclick = () => loadUsers(page - 1);

        const next = document.createElement("button");
        next.innerText = "Next";
        next.disabled = page >= total - 1;
        next.onclick = () => loadUsers(page + 1);

        const info = document.createElement("span");
        info.innerText = ` Page ${page + 1} of ${total} `;

        container.appendChild(prev);
        container.appendChild(info);
        container.appendChild(next);
    }
    // close modal for useres
    function closeUserModal() {
        document.getElementById("userModal").classList.remove("open");
    }

   let currentProjectId = null;
   let currentProjectStatus = "";
   let currentProjectPage = 0;

   function openProjectTasksModal(projectId, projectName) {

       currentProjectId = projectId;
       currentProjectStatus = "";
       currentProjectPage = 0;

       document.getElementById("projectTasksTitle").innerText =
           "Tasks for: " + projectName;

       document.getElementById("projectTasksModal").classList.add("open");

       loadProjectTasks();
   }
   function loadProjectTasks() {

       let url = `${BASE_URL}/projects/${currentProjectId}/tasks?page=${currentProjectPage}&size=10`;

       if (currentProjectStatus) {
           url += `&status=${currentProjectStatus}`;
       }

       fetch(url, {
           headers: {
               "Authorization": getAuthHeader()
           }
       })
       .then(res => res.json())
       .then(data => {

           const tasks = data.content || [];

           const container = document.getElementById("projectTasksList");
           container.innerHTML = "";

           if (!tasks.length) {
               container.innerHTML = "<div class='empty'>No tasks found</div>";
               return;
           }

           tasks.forEach(task => {
               const div = document.createElement("div");
               div.className = "task-card";

               div.innerHTML = `
                   <div class="task-top">
                       <span class="task-title">${task.title}</span>
                       <span>${task.status}</span>
                   </div>
                   <div class="task-desc">${task.description || ""}</div>
                   <div class="task-footer">
                       <span>Due: ${task.dueDate || "-"}</span>
                   </div>
               `;

               container.appendChild(div);
           });

           renderProjectTaskPagination(data);
       })
       .catch(err => console.log("Project tasks error:", err));
   }

   function filterProjectTasks(status) {
       currentProjectStatus = status;
       currentProjectPage = 0;
       loadProjectTasks();
   }

   function renderProjectTaskPagination(data) {

       const container = document.getElementById("projectTasksPagination");
       container.innerHTML = "";

       const page = data.number;
       const total = data.totalPages;

       const prev = document.createElement("button");
       prev.innerText = "Prev";
       prev.disabled = page === 0;
       prev.onclick = () => {
           currentProjectPage--;
           loadProjectTasks();
       };

       const next = document.createElement("button");
       next.innerText = "Next";
       next.disabled = page >= total - 1;
       next.onclick = () => {
           currentProjectPage++;
           loadProjectTasks();
       };

       container.appendChild(prev);
       container.appendChild(document.createTextNode(` Page ${page + 1} of ${total} `));
       container.appendChild(next);
   }

   function closeProjectTasksModal() {
       document.getElementById("projectTasksModal").classList.remove("open");
   }