const BASE_URL = "http://localhost:8081/api";

window.onload = function () {
    const auth = sessionStorage.getItem("auth");
    const role = sessionStorage.getItem("role");
    const email = sessionStorage.getItem("email");
    const userId = sessionStorage.getItem("userId");

    if (!auth) {
        window.location.href = "login.html";
        return;
    }

    if (role === "ADMIN") {
        window.location.href = "dashboard.html";
        return;
    }

    if (email) {
        const el = document.getElementById("userEmail");
        if (el) el.innerText = email;
    }

    loadUserProjects(userId);
    loadUserTasks(userId);
};

function getAuthHeader() {
    return sessionStorage.getItem("auth");
}

function logout() {
    sessionStorage.clear();
    window.location.href = "login.html";
}

// --------------------
// LOAD USER PROJECTS
// --------------------
function loadUserProjects() {

    const userId = Number(sessionStorage.getItem("userId"));

    fetch(`${BASE_URL}/projects?page=0&size=100`, {
        headers: { "Authorization": getAuthHeader() }
    })
    .then(res => res.json())
    .then(data => {

        const allProjects = data.content || [];

        console.log("ALL PROJECTS:", allProjects);
        console.log("USER ID:", userId);

        // ✅ FILTER BY USER
        const projects = allProjects.filter(p =>
            Number(p.userId) === userId
        );

        document.getElementById("totalProjects").innerText = projects.length;

        const container = document.getElementById("projectsList");
        container.innerHTML = "";

        if (projects.length === 0) {
            container.innerHTML = `<div class="empty">No projects yet</div>`;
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
            `;
            container.appendChild(div);
        });
    })
    .catch(err => console.log(err));
}

// --------------------
// LOAD USER TASKS
// --------------------
function loadUserTasks(userId) {
    fetch(`${BASE_URL}/tasks?assigneeId=${userId}`, {
        headers: { "Authorization": getAuthHeader() }
    })
    .then(res => res.json())
    .then(data => {
        const tasks = Array.isArray(data) ? data : (data.content || []);
        window.allTasks = tasks;

        const todayStr = new Date().toISOString().split("T")[0];
        const dueCount = tasks.filter(t => t.dueDate && String(t.dueDate).split("T")[0] === todayStr).length;
        document.getElementById("dueToday").innerText = dueCount;

        renderTasks(tasks);
    })
    .catch(err => console.log("Tasks error:", err));
}

// --------------------
// RENDER TASKS
// --------------------
function renderTasks(tasks) {
    const container = document.getElementById("tasksList");
    container.innerHTML = "";

    if (!tasks || tasks.length === 0) {
        container.innerHTML = `<div class="empty">No tasks found</div>`;
        return;
    }

    tasks.forEach(task => {
        const priorityClass = { LOW: "badge-low", MEDIUM: "badge-medium", HIGH: "badge-high" }[task.priority] || "badge-low";
        const statusClass = { TODO: "badge-todo", IN_PROGRESS: "badge-progress", COMPLETED: "badge-completed" }[task.status] || "badge-todo";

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
            </div>
        `;
        container.appendChild(div);
    });
}

// --------------------
// FILTER TASKS
// --------------------
function filterTasks(status, btn) {
    document.querySelectorAll(".filter-btn").forEach(b => b.classList.remove("active"));
    if (btn) btn.classList.add("active");

    const tasks = window.allTasks || [];

    if (status === "ALL") { renderTasks(tasks); return; }

    if (status === "DUE_TODAY") {
        const todayStr = new Date().toISOString().split("T")[0];
        renderTasks(tasks.filter(t => String(t.dueDate).split("T")[0] === todayStr));
        return;
    }

    renderTasks(tasks.filter(t => t.status === status));
}

function logout() {
    sessionStorage.removeItem("auth");
    sessionStorage.removeItem("email");
    sessionStorage.removeItem("role");

    // optional cleanup if you store anything else
    sessionStorage.clear();

    window.location.href = "login.html";
}