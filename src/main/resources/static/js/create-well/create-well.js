const form = document.getElementById("create-well-form");
const message = document.getElementById("message");
const submitButton = form.querySelector("button[type=submit]");

form.addEventListener("submit", createWell);

async function createWell(event) {
    event.preventDefault();

    // { name: "...", field: "...", company: "", ... } – one entry per input
    const values = Object.fromEntries(new FormData(form));
    const name = values.name.trim();
    delete values.name;

    // Only send the header fields the user filled in
    const header = {};
    for (const [key, value] of Object.entries(values)) {
        if (value.trim() !== "") {
            header[key] = value.trim();
        }
    }

    submitButton.disabled = true;
    try {
        const response = await fetch("/api/well/create", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                name,
                createdAt: today(),
                header: Object.keys(header).length > 0 ? header : null
            })
        });

        if (!response.ok) {
            showMessage(errorText(response.status), true);
            return;
        }

        showMessage(`${name} was created.`, false);
        // Back to the list with the new well selected
        location.href = `/well-list.html?well=${encodeURIComponent(name)}`;
    } catch (error) {
        showMessage("Could not reach the server.", true);
    } finally {
        submitButton.disabled = false;
    }
}

// Today's date as YYYY-MM-DD in local time (the Swedish format happens to be ISO)
function today() {
    return new Date().toLocaleDateString("sv-SE");
}

function errorText(status) {
    switch (status) {
        case 400: return "Some of the values are not valid. Check the fields and try again.";
        case 409: return "A well with that name already exists.";
        default: return "Something went wrong. Please try again.";
    }
}

function showMessage(text, isError) {
    message.textContent = text;
    message.className = isError ? "error" : "success";
}