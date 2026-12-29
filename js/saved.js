document.addEventListener("DOMContentLoaded", function () {
    const grid = document.querySelector(".card-grid");
    if (!grid) return;

    function loadSaved() {
        fetch("api/saved")
            .then(function (res) {
                if (res.status === 401) {
                    grid.innerHTML = '<p>Please <a href="login.html">login</a> to view your saved courses and jobs.</p>';
                    return null;
                }
                return res.json();
            })
            .then(function (items) {
                if (!items) return;
                if (!items.length) {
                    grid.innerHTML = "<p>You haven't saved any courses or jobs yet.</p>";
                    return;
                }
                grid.innerHTML = items.map(function (item) {
                    const btnText = item.item_type === "job" ? "Apply Now" : "Start Learning";
                    return (
                        '<div class="card course-card">' +
                            '<span class="tag">' + item.tag + '</span>' +
                            '<h3>' + item.title + '</h3>' +
                            '<p>' + item.description + '</p>' +
                            '<div style="display:flex; gap:10px; flex-wrap:wrap; margin-top:12px;">' +
                                '<a href="' + item.link + '" target="_blank" class="btn-primary">' + btnText + '</a>' +
                                '<button type="button" class="btn-outline remove-btn" data-type="' + item.item_type + '" data-id="' + item.id + '">Remove</button>' +
                            '</div>' +
                        '</div>'
                    );
                }).join("");

                document.querySelectorAll(".remove-btn").forEach(function (btn) {
                    btn.addEventListener("click", function () {
                        const itemType = btn.getAttribute("data-type");
                        const itemId = btn.getAttribute("data-id");

                        fetch("api/saved?item_type=" + encodeURIComponent(itemType) + "&item_id=" + encodeURIComponent(itemId) + "&action=remove", {
                            method: "POST"
                        })
                        .then(function (res) { return res.json(); })
                        .then(function () { loadSaved(); });
                    });
                });
            })
            .catch(function (err) {
                console.error("Failed to load saved items:", err);
            });
    }

    loadSaved();
});