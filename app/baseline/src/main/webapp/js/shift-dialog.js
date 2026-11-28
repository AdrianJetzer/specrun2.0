(function () {
    "use strict";

    var dialog = document.getElementById("shift-dialog");
    if (!dialog) {
        return;
    }
    var form = document.getElementById("shift-dialog-form");
    var teamSelect = document.getElementById("shift-dialog-team");
    var personSelect = document.getElementById("shift-dialog-person");
    var startDate = document.getElementById("shift-dialog-start-date");
    var startTime = document.getElementById("shift-dialog-start-time");
    var endDate = document.getElementById("shift-dialog-end-date");
    var endTime = document.getElementById("shift-dialog-end-time");
    var error = document.getElementById("shift-dialog-error");
    var context = dialog.dataset.context || "";
    var me = dialog.dataset.me;
    var meTeam = dialog.dataset.meTeam;
    var timesTouched = false;
    var endDateTouched = false;

    var businessHours = {
        zurich: ["08:00", "17:00"],
        singapore: ["07:00", "16:00"],
        denver: ["08:00", "17:00"]
    };

    function showError(text) {
        error.textContent = text;
        error.hidden = false;
    }

    function clearError() {
        error.hidden = true;
        error.textContent = "";
    }

    function setTimes(force) {
        if (!force && timesTouched) {
            return;
        }
        var hours = businessHours[teamSelect.value] || ["08:00", "17:00"];
        startTime.value = hours[0];
        endTime.value = hours[1];
    }

    function setPeople(force) {
        var team = teamSelect.value;
        var first = null;
        var meOption = null;
        var leadOption = null;
        Array.prototype.forEach.call(personSelect.options, function (option) {
            var visible = option.dataset.team === team;
            option.hidden = !visible;
            option.disabled = !visible;
            if (visible) {
                if (!first) {
                    first = option;
                }
                if (option.value === me) {
                    meOption = option;
                }
                if (option.dataset.role === "lead" && !leadOption) {
                    leadOption = option;
                }
            }
        });
        var current = personSelect.selectedOptions && personSelect.selectedOptions[0];
        if (force || !current || current.hidden) {
            var pick = meOption || leadOption || first;
            if (pick) {
                personSelect.value = pick.value;
            }
        }
    }

    window.openShiftDialog = function () {
        clearError();
        var date = dialog.dataset.date;
        if (!date) {
            date = new Date().toISOString().slice(0, 10);
        }
        startDate.value = date;
        endDate.value = date;
        endDateTouched = false;
        timesTouched = false;
        var team = dialog.dataset.team;
        if (!team || team === "all") {
            team = meTeam;
        }
        if (team) {
            teamSelect.value = team;
        }
        setPeople(true);
        setTimes(true);
        dialog.hidden = false;
        startDate.focus();
    };

    window.closeShiftDialog = function () {
        dialog.hidden = true;
    };

    teamSelect.addEventListener("change", function () {
        setPeople(true);
        setTimes(false);
    });
    [startTime, endTime].forEach(function (input) {
        input.addEventListener("input", function () {
            timesTouched = true;
        });
    });
    startDate.addEventListener("change", function () {
        if (!endDateTouched) {
            endDate.value = startDate.value;
        }
    });
    endDate.addEventListener("input", function () {
        endDateTouched = true;
    });

    form.addEventListener("submit", async function (event) {
        event.preventDefault();
        clearError();
        var start = startDate.value + " " + startTime.value;
        var end = endDate.value + " " + endTime.value;
        if (!startDate.value || !startTime.value || !endDate.value || !endTime.value) {
            showError("Bitte Start und Ende vollständig angeben.");
            return;
        }
        try {
            var response = await fetch(context + "/api/shifts", {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                credentials: "same-origin",
                body: JSON.stringify({
                    team: teamSelect.value,
                    assignee: Number(personSelect.value),
                    start: start,
                    end: end
                })
            });
            if (!response.ok) {
                var body = await response.json().catch(function () {
                    return {};
                });
                throw new Error((body.error && body.error.message) || ("HTTP " + response.status));
            }
            window.closeShiftDialog();
            window.location.reload();
        } catch (problem) {
            showError(problem.message);
        }
    });

    dialog.addEventListener("click", function (event) {
        if (event.target === dialog) {
            window.closeShiftDialog();
        }
    });
})();
