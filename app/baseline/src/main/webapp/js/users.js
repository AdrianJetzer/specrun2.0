(function () {
    "use strict";

    var dialog = document.getElementById("deactivate-dialog");
    if (!dialog) {
        return;
    }
    var form = document.getElementById("deactivate-form");
    var select = document.getElementById("deactivate-target");
    var message = document.getElementById("deactivate-message");
    var submit = document.getElementById("deactivate-submit");
    var context = dialog.dataset.context || "";

    function close() {
        dialog.hidden = true;
    }

    window.openDeactivateDialog = function (button) {
        var id = button.dataset.userId;
        var name = button.dataset.userName;
        var team = button.dataset.team;
        var count = button.dataset.upcoming;
        var lead = button.dataset.leadId;
        message.textContent = name + " hat noch " + count
            + " kommende Schichten. An wen übergeben?";

        form.action = context + "/users/" + id + "/deactivate";
        var first = null;
        var leadOption = null;
        Array.prototype.forEach.call(select.options, function (option) {
            var visible = option.dataset.team === team && option.value !== id;
            option.hidden = !visible;
            option.disabled = !visible;
            if (visible) {
                if (!first) {
                    first = option;
                }
                if (lead && option.value === lead) {
                    leadOption = option;
                }
            }
        });
        if (leadOption) {
            select.value = leadOption.value;
        } else if (first) {
            select.value = first.value;
        }
        submit.disabled = !first;
        if (!first) {
            message.textContent = "Keine andere aktive Person im Team. Bitte zuerst jemanden aktivieren.";
        }
        dialog.hidden = false;
    };

    window.closeDeactivateDialog = close;
    dialog.addEventListener("click", function (event) {
        if (event.target === dialog) {
            close();
        }
    });
})();
