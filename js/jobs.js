document.addEventListener("DOMContentLoaded", function () {
    const grid = document.querySelector(".card-grid");
    if (!grid) return;

    fetch("api/jobs")
        .then(function (res) { return res.json(); })
        .then(function (jobs) {
            if (!jobs.length) {
                grid.innerHTML = "<p>No jobs available right now.</p>";
                return;
            }
            grid.innerHTML = jobs.map(function (job) {
                return (
                    '<div class="card course-card">' +
                        '<span class="tag">' + job.job_type + '</span>' +
                        '<h3>' + job.title + '</h3>' +
                        '<p>' + job.description + '</p>' +
                        '<div style="display:flex; gap:10px; flex-wrap:wrap; margin-top:12px;">' +
                            '<a href="' + job.apply_link + '" target="_blank" class="btn-primary">Apply Now</a>' +
                            '<button type="button" class="btn-outline save-btn" data-type="job" data-id="' + job.id + '">Save</button>' +
                        '</div>' +
                    '</div>'
                );
            }).join("");

            attachSaveHandlers();
        })
        .catch(function (err) {
            console.error("Failed to load jobs:", err);
        });
});

function attachSaveHandlers() {
    document.querySelectorAll(".save-btn").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const itemType = btn.getAttribute("data-type");
            const itemId = btn.getAttribute("data-id");
            const action = btn.classList.contains("saved") ? "remove" : "save";

            fetch("api/saved?item_type=" + encodeURIComponent(itemType) + "&item_id=" + encodeURIComponent(itemId) + "&action=" + action, {
                method: "POST"
            })
            .then(function (res) {
                if (res.status === 401) {
                    alert("Please login first to save items!");
                    window.location.href = "login.html";
                    return null;
                }
                return res.json();
            })
            .then(function (data) {
                if (!data) return;
                if (data.status === "saved") {
                    btn.textContent = "Saved ✓";
                    btn.classList.add("saved");
                } else if (data.status === "removed") {
                    btn.textContent = "Save";
                    btn.classList.remove("saved");
                }
            })
            .catch(function (err) {
                console.error("Save error:", err);
            });
        });
    });
}