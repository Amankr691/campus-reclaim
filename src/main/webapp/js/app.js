document.addEventListener("DOMContentLoaded", function () {
    // Mobile navbar toggle
    var navToggle = document.getElementById("navToggle");
    var navLinks = document.getElementById("navLinks");
    if (navToggle && navLinks) {
        navToggle.addEventListener("click", function () {
            navLinks.classList.toggle("open");
        });
    }

    // Show/hide optional 3rd verification question on Report Found form
    var toggleQ3Btn = document.getElementById("toggleQ3Btn");
    var q3Container = document.getElementById("q3Container");
    if (toggleQ3Btn && q3Container) {
        toggleQ3Btn.addEventListener("click", function () {
            var isHidden = q3Container.classList.toggle("hidden");
            toggleQ3Btn.textContent = isHidden
                ? "+ Add Optional 3rd Verification Question"
                : "- Remove 3rd Verification Question";
            if (isHidden) {
                var inputs = q3Container.querySelectorAll("input");
                inputs.forEach(function (inp) { inp.value = ""; });
            }
        });
    }

    // Basic client-side required check & password match check
    var forms = document.querySelectorAll("form[data-validate='true']");
    forms.forEach(function (form) {
        form.addEventListener("submit", function (e) {
            var pw = form.querySelector("input[name='password']");
            var cpw = form.querySelector("input[name='confirmPassword']");
            if (pw && cpw && pw.value !== cpw.value) {
                e.preventDefault();
                alert("Passwords do not match.");
                cpw.focus();
            }
        });
    });
});
