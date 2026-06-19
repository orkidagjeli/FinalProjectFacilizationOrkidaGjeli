const BASE_URL = "http://localhost:8081/api/auth";

// REGISTER
function register() {

    const data = {
        username: document.getElementById("username").value,
        email: document.getElementById("email").value,
        password: document.getElementById("password").value
    };

    fetch(`${BASE_URL}/register`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(data)
    })
    .then(res => {
        if (!res.ok) {
            throw new Error("Registration failed");
        }
        return res.text();
    })
    .then(message => {

        document.getElementById("msg").innerText = message;

        setTimeout(() => {
            window.location.href = "login.html"; // optional page
        }, 1000);
    })
    .catch(err => {
        document.getElementById("msg").innerText = err.message;
    });
}

function login() {

    const ADMIN_EMAILS = [
        "admin@test.com",
        "orkidagjeli15@gmail.com"
        // add all your admin emails here
    ];

    const email = document.getElementById("loginEmail").value;
    const password = document.getElementById("loginPassword").value;

    const authHeader = "Basic " + btoa(email + ":" + password);

    fetch(`${BASE_URL}/me`, {
        method: "GET",
        headers: {
            "Authorization": authHeader
        }
    })
    .then(res => {

        if (!res.ok) {
            throw new Error("Invalid email or password");
        }

          return res.json();
    })
    .then(user => {

        const role = ADMIN_EMAILS.includes(email)
            ? "ADMIN"
            : "USER";

        sessionStorage.setItem("auth", authHeader);
        sessionStorage.setItem("email", email);
        sessionStorage.setItem("role", role);
        sessionStorage.setItem("userId", user.id);

        document.getElementById("loginMsg").innerText =
            "Login successful! Redirecting...";

        setTimeout(() => {

            if (role === "ADMIN") {
                window.location.href = "dashbord.html";
            } else {
                window.location.href = "user.html";
            }

        }, 1000);
    })
    .catch(err => {
        document.getElementById("loginMsg").innerText = err.message;
    });
}