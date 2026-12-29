document.addEventListener("DOMContentLoaded", function () {
    fetch("session-user")
        .then(function (res) { return res.json(); })
        .then(function (data) {
            const navButtons = document.querySelector(".nav-buttons");
            if (!navButtons) return;

            if (data.loggedIn) {
                navButtons.innerHTML =
                    '<span class="user-greeting" style="margin-right: 12px; font-weight: 600; color: #3d2c35;">Hi, ' + data.name + '</span>' +
                    '<a href="logout" class="btn-outline">Logout</a>';
            }
        })
        .catch(function (err) { console.error("Session check failed:", err); });
});