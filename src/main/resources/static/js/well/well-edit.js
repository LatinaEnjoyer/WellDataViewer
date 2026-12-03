const form = document.getElementById("well-edit-form");
const wellSelect = document.getElementById("well-select");
const nameInput = document.getElementById("well-name");
const message = document.getElementById("message");
const deleteButton = document.getElementById("delete-button");

let wells = [];

async function loadWells() {
    const response = await fetch("/api/wells");
    wells = await response.json();

    wellSelect.innerHTML = "";
    for (const well of wells) {
        const option = document.createElement("option");
        option.value = well.id;
        option.textContent = well.name;
        wellSelect.appendChild(option);
    }
    fillNameInput();
}

function fillNameInput() {
    const selectedWell = wells.find(well => well.id === Number(wellSelect.value));
    nameInput.value = selectedWell ? selectedWell.name : "";
}

async function saveWell(event) {
    event.preventDefault();

    const selectedId = wellSelect.value;
    const response = await fetch(`/api/well/${selectedId}`, {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({name: nameInput.value.trim()})
    });

    if (!response.ok) {
        showMessage(errorText(response.status), true);
        return;
    }
    showMessage("Well saved", false);
    await loadWells();
    wellSelect.value = selectedId;
    fillNameInput();
}

async function deleteWell() {
    const selectedWell = wells.find(well => well.id === Number(wellSelect.value));
    if (!selectedWell) {
        return;
    }

    if (!confirm(`Delete "${selectedWell.name}" and all its datasets and curves?`)) {
        return;
    }
    const response = await fetch(`/api/well/${selectedWell.id}`, {method: "DELETE"});

    if (!response.ok) {
        showMessage(errorText(response.status), true);
        return;
    }

    showMessage("Well deleted", false);
    await loadWells();
}

function errorText(status) {
    switch (status) {
        case 400:
            return "Name must not be empty.";
        case 404:
            return "The well no longer exists.";
        case 409:
            return "A well with that name already exists.";
        default:
            return "Something went wrong. Please try again.";
    }
}

function showMessage(text, isError) {
    message.textContent = text;
    message.style.color = isError ? "red" : "green";
}

wellSelect.addEventListener("change", fillNameInput);
form.addEventListener("submit", saveWell);
deleteButton.addEventListener("click", deleteWell);
loadWells();



