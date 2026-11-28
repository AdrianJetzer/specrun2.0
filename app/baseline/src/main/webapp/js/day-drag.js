/*
 * Day view: move shifts in time and drag their start/end.
 *
 * A shift that is cut at midnight can still be moved: the whole shift moves,
 * the visible segment follows. The page reloads after such a move so the
 * segment, the lane layout and the counts are recomputed.
 *
 * The page may show a shared zone (Europe/Zurich, UTC, ...). The API stores
 * team-local text, so the new wall time is converted back to the team zone
 * before the PUT.
 */
(function () {
    "use strict";

    var timeline = document.querySelector(".timeline[data-date]");
    if (!timeline) {
        return;
    }

    var SNAP = 15;
    var DAY = 1440;
    var pageDate = timeline.dataset.date;
    var pageZone = timeline.dataset.zone;
    var pageDisplayZone = timeline.dataset.displayZone;
    var context = timeline.dataset.context || "";

    var tip = document.createElement("div");
    tip.className = "drag-tip";
    tip.hidden = true;
    document.body.appendChild(tip);

    var drag = null;

    function pad(value) {
        return String(value).padStart(2, "0");
    }

    function clamp(value, min, max) {
        return Math.max(min, Math.min(max, value));
    }

    function snap(value) {
        return Math.round(value / SNAP) * SNAP;
    }

    function clock(minutes) {
        return minutes === DAY
            ? "24:00"
            : pad(Math.floor(minutes / 60)) + ":" + pad(minutes % 60);
    }

    function label(start, end) {
        return clock(start) + "–" + clock(end);
    }

    function fullLabel(start, end) {
        function withDay(minutes) {
            var day = Math.floor(minutes / DAY);
            var rest = ((minutes % DAY) + DAY) % DAY;
            var prefix = day < 0 ? "−1 " : "";
            var suffix = day > 0 ? " +" + day : "";
            return prefix + clock(rest) + suffix;
        }
        return withDay(start) + "–" + withDay(end);
    }

    function wallParts(minutes) {
        var parts = pageDate.split("-").map(Number);
        var dayOffset = Math.floor(minutes / DAY);
        var rest = ((minutes % DAY) + DAY) % DAY;
        var date = new Date(Date.UTC(parts[0], parts[1] - 1, parts[2] + dayOffset));
        return {
            y: date.getUTCFullYear(),
            m: date.getUTCMonth() + 1,
            d: date.getUTCDate(),
            h: Math.floor(rest / 60),
            min: rest % 60
        };
    }

    function zoneOffset(zone, utcDate) {
        var formatter = new Intl.DateTimeFormat("en-US", {
            timeZone: zone,
            year: "numeric",
            month: "2-digit",
            day: "2-digit",
            hour: "2-digit",
            minute: "2-digit",
            second: "2-digit",
            hour12: false
        });
        var parts = {};
        formatter.formatToParts(utcDate).forEach(function (part) {
            parts[part.type] = part.value;
        });
        var hour = Number(parts.hour) % 24;
        var asUtc = Date.UTC(Number(parts.year), Number(parts.month) - 1,
            Number(parts.day), hour, Number(parts.minute), Number(parts.second));
        return (asUtc - utcDate.getTime()) / 60000;
    }

    function wallString(utc, zone) {
        var formatter = new Intl.DateTimeFormat("en-CA", {
            timeZone: zone,
            year: "numeric",
            month: "2-digit",
            day: "2-digit",
            hour: "2-digit",
            minute: "2-digit",
            hour12: false
        });
        var parts = {};
        formatter.formatToParts(new Date(utc)).forEach(function (part) {
            parts[part.type] = part.value;
        });
        var hour = Number(parts.hour) % 24;
        return parts.year + "-" + parts.month + "-" + parts.day + " "
            + pad(hour) + ":" + parts.minute;
    }

    function wallToUtc(wall, zone) {
        var naive = Date.UTC(wall.y, wall.m - 1, wall.d, wall.h, wall.min);
        var target = wall.y + "-" + pad(wall.m) + "-" + pad(wall.d) + " "
            + pad(wall.h) + ":" + pad(wall.min);
        var candidates = [];
        [naive - 86400000, naive, naive + 86400000].forEach(function (probe) {
            var offset = zoneOffset(zone, new Date(probe));
            var utc = naive - offset * 60000;
            if (wallString(utc, zone) === target) {
                candidates.push(utc);
            }
        });
        if (candidates.length) {
            return Math.min.apply(null, candidates);
        }
        // A time in the spring gap: shift forward like ZonedDateTime.of does.
        return naive - zoneOffset(zone, new Date(naive - 86400000)) * 60000;
    }

    function teamWall(bar, minutes) {
        var teamZone = bar.dataset.teamZone;
        var displayZone = pageZone === "team" ? teamZone : pageDisplayZone;
        var wall = wallParts(minutes);
        if (!displayZone || displayZone === teamZone) {
            return wall.y + "-" + pad(wall.m) + "-" + pad(wall.d) + " "
                + pad(wall.h) + ":" + pad(wall.min);
        }
        return wallString(wallToUtc(wall, displayZone), teamZone);
    }

    function updateBar(bar, visibleStart, visibleEnd, fullStart, fullEnd) {
        bar.style.left = (visibleStart * 100 / DAY) + "%";
        bar.style.width = ((visibleEnd - visibleStart) * 100 / DAY) + "%";
        bar.dataset.startMinute = String(visibleStart);
        bar.dataset.endMinute = String(visibleEnd);
        var time = bar.querySelector(".day-bar-time");
        if (time) {
            time.textContent = label(visibleStart, visibleEnd);
        }
        var person = bar.querySelector(".day-bar-person");
        bar.title = (person ? person.textContent : "") + " · " + fullLabel(fullStart, fullEnd);
    }

    function relayout(track) {
        var bars = Array.prototype.slice.call(track.querySelectorAll(".day-bar"));
        bars.sort(function (a, b) {
            var byStart = Number(a.dataset.startMinute) - Number(b.dataset.startMinute);
            if (byStart !== 0) {
                return byStart;
            }
            var byEnd = Number(a.dataset.endMinute) - Number(b.dataset.endMinute);
            return byEnd !== 0 ? byEnd : Number(a.dataset.shiftId) - Number(b.dataset.shiftId);
        });
        var laneEnds = [];
        bars.forEach(function (bar) {
            var start = Number(bar.dataset.startMinute);
            var end = Number(bar.dataset.endMinute);
            var lane = -1;
            for (var i = 0; i < laneEnds.length; i++) {
                if (laneEnds[i] <= start) {
                    lane = i;
                    break;
                }
            }
            if (lane < 0) {
                lane = laneEnds.length;
                laneEnds.push(end);
            } else {
                laneEnds[lane] = end;
            }
            bar.style.top = (lane * 38 + 4) + "px";
        });
        track.style.height = (Math.max(1, laneEnds.length) * 38 + 8) + "px";
    }

    function showTip(event, text) {
        tip.textContent = text;
        tip.style.left = (event.clientX + 14) + "px";
        tip.style.top = (event.clientY + 14) + "px";
        tip.hidden = false;
    }

    function hideTip() {
        tip.hidden = true;
    }

    function startDrag(event, bar, mode) {
        if (event.button !== undefined && event.button !== 0) {
            return;
        }
        if (mode !== "move") {
            event.preventDefault();
        }
        event.stopPropagation();
        var track = bar.parentElement;
        drag = {
            bar: bar,
            track: track,
            mode: mode,
            startX: event.clientX,
            origStart: Number(bar.dataset.startMinute),
            origEnd: Number(bar.dataset.endMinute),
            origFullStart: Number(bar.dataset.fullStartMinute),
            origFullEnd: Number(bar.dataset.fullEndMinute),
            fullSegment: bar.dataset.fullSegment === "true",
            start: Number(bar.dataset.startMinute),
            end: Number(bar.dataset.endMinute),
            fullStart: Number(bar.dataset.fullStartMinute),
            fullEnd: Number(bar.dataset.fullEndMinute),
            moved: false,
            rect: track.getBoundingClientRect(),
            pointerId: event.pointerId
        };
        bar.classList.add("dragging");
        document.body.classList.add("dragging-shift");
        if (bar.setPointerCapture) {
            bar.setPointerCapture(event.pointerId);
        }
        showTip(event, fullLabel(drag.fullStart, drag.fullEnd));
        window.addEventListener("pointermove", onMove);
        window.addEventListener("pointerup", onUp);
        window.addEventListener("pointercancel", onCancel);
    }

    function onMove(event) {
        if (!drag) {
            return;
        }
        event.preventDefault();
        var delta = (event.clientX - drag.startX) / drag.rect.width * DAY;
        if (Math.abs(event.clientX - drag.startX) > 2) {
            drag.moved = true;
        }
        var fullStart = drag.origFullStart;
        var fullEnd = drag.origFullEnd;
        if (drag.mode === "move") {
            var duration = drag.origFullEnd - drag.origFullStart;
            fullStart = clamp(snap(drag.origFullStart + delta), SNAP - duration, DAY - SNAP);
            fullEnd = fullStart + duration;
        } else if (drag.mode === "start") {
            fullStart = clamp(snap(drag.origFullStart + delta), 0,
                Math.min(drag.origFullEnd - SNAP, DAY - SNAP));
        } else {
            fullEnd = clamp(snap(drag.origFullEnd + delta), drag.origFullStart + SNAP, DAY);
        }
        var visibleStart = clamp(fullStart, 0, DAY);
        var visibleEnd = clamp(fullEnd, 0, DAY);
        drag.fullStart = fullStart;
        drag.fullEnd = fullEnd;
        drag.start = visibleStart;
        drag.end = visibleEnd;
        updateBar(drag.bar, visibleStart, visibleEnd, fullStart, fullEnd);
        showTip(event, fullLabel(fullStart, fullEnd));
    }

    function finishDrag() {
        window.removeEventListener("pointermove", onMove);
        window.removeEventListener("pointerup", onUp);
        window.removeEventListener("pointercancel", onCancel);
        if (drag) {
            drag.bar.classList.remove("dragging");
            if (drag.bar.releasePointerCapture) {
                drag.bar.releasePointerCapture(drag.pointerId);
            }
        }
        document.body.classList.remove("dragging-shift");
        hideTip();
    }

    async function onUp() {
        if (!drag) {
            return;
        }
        var current = drag;
        finishDrag();
        drag = null;
        if (!current.moved) {
            updateBar(current.bar, current.origStart, current.origEnd,
                current.origFullStart, current.origFullEnd);
            return;
        }
        current.bar.dataset.suppressClick = "1";
        setTimeout(function () {
            current.bar.dataset.suppressClick = "";
        }, 300);
        var startTeam = teamWall(current.bar, current.fullStart);
        var endTeam = teamWall(current.bar, current.fullEnd);
        try {
            var response = await fetch(context + "/api/shifts/" + current.bar.dataset.shiftId, {
                method: "PUT",
                headers: {"Content-Type": "application/json"},
                credentials: "same-origin",
                body: JSON.stringify({
                    team: current.bar.dataset.team,
                    assignee: Number(current.bar.dataset.assignee),
                    start: startTeam,
                    end: endTeam
                })
            });
            if (!response.ok) {
                var body = await response.json().catch(function () {
                    return {};
                });
                throw new Error((body.error && body.error.message) || ("HTTP " + response.status));
            }
            var data = await response.json();
            current.bar.dataset.start = data.start;
            current.bar.dataset.end = data.end;
            if (!current.fullSegment || current.fullStart < 0 || current.fullEnd > DAY) {
                window.location.reload();
                return;
            }
            current.bar.dataset.fullStartMinute = String(current.fullStart);
            current.bar.dataset.fullEndMinute = String(current.fullEnd);
            updateBar(current.bar, current.start, current.end,
                current.fullStart, current.fullEnd);
            relayout(current.track);
        } catch (error) {
            updateBar(current.bar, current.origStart, current.origEnd,
                current.origFullStart, current.origFullEnd);
            relayout(current.track);
            alert("Schicht konnte nicht gespeichert werden: " + error.message);
        }
    }

    function onCancel() {
        if (!drag) {
            return;
        }
        var current = drag;
        finishDrag();
        drag = null;
        updateBar(current.bar, current.origStart, current.origEnd,
            current.origFullStart, current.origFullEnd);
        relayout(current.track);
    }

    Array.prototype.forEach.call(document.querySelectorAll(".day-bar.can-drag"), function (bar) {
        bar.addEventListener("dragstart", function (event) {
            event.preventDefault();
        });
        bar.addEventListener("pointerdown", function (event) {
            if (event.target.closest(".bar-handle")) {
                return;
            }
            startDrag(event, bar, "move");
        });
        bar.addEventListener("click", function (event) {
            if (bar.dataset.suppressClick === "1") {
                event.preventDefault();
                event.stopPropagation();
                bar.dataset.suppressClick = "";
            }
        });
        var startHandle = bar.querySelector(".bar-handle-start");
        var endHandle = bar.querySelector(".bar-handle-end");
        if (startHandle) {
            startHandle.addEventListener("pointerdown", function (event) {
                startDrag(event, bar, "start");
            });
        }
        if (endHandle) {
            endHandle.addEventListener("pointerdown", function (event) {
                startDrag(event, bar, "end");
            });
        }
    });
})();
