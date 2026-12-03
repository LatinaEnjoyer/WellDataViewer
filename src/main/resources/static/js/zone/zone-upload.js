const form = document.getElementById("zone-upload-form");
const wellSelect = document.getElementById("well-select");
const fileInput = document.getElementById("zone-file");
const uploadButton = document.getElementById("upload-button");
const message = document.getElementById("message");
const zoneTableBody = document.getElementById("zone-table-body");
const noZones = document.getElementById("no-zones");

// Henter alle brønde og fylder dropdown'en
async function loadWells() {
    const response = await fetch("/api/wells");
    if (!response.ok) {
        showMessage("Could not load wells.", true);
        return;
    }
    const wells = await response.json();

    wellSelect.innerHTML = "";
    for (const well of wells) {
        const option = document.createElement("option");
        option.value = well.id;
        option.textContent = well.name;
        wellSelect.appendChild(option);
    }

    if (wells.length === 0) {
        showMessage("No wells exist yet. Create a well first.", true);
        uploadButton.disabled = true;
        return;
    }
    await loadZones();
}

// Henter zonerne for den valgte brønd og viser dem i tabellen
async function loadZones() {
    zoneTableBody.innerHTML = "";
    noZones.hidden = true;

    const response = await fetch(`/api/wells/${wellSelect.value}/zones`);
    if (!response.ok) {
        showMessage(await errorText(response), true);
        return;
    }
    const zones = await response.json();

    for (const zone of zones) {
        const row = document.createElement("tr");
        row.appendChild(createCell(zone.name));
        row.appendChild(createCell(zone.topDepth));
        row.appendChild(createCell(zone.bottomDepth));
        zoneTableBody.appendChild(row);
    }
    noZones.hidden = zones.length > 0;
}

// textContent i stedet for innerHTML, så tekst fra filen aldrig bliver kørt som HTML
function createCell(text) {
    const cell = document.createElement("td");
    cell.textContent = text;
    return cell;
}

// Sender den valgte fil til backend
async function uploadZones(event) {
    event.preventDefault();

    const file = fileInput.files[0];
    if (!file) {
        showMessage("Choose a CSV file first.", true);
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    uploadButton.disabled = true;
    showMessage("Uploading...", false);

    try {
        // Ingen Content-Type header: browseren sætter selv multipart/form-data med boundary
        const response = await fetch(`/api/wells/${wellSelect.value}/zones`, {
            method: "POST",
            body: formData
        });

        if (!response.ok) {
            showMessage(await errorText(response), true);
            return;
        }

        const importedZones = await response.json();
        showMessage(`${importedZones.length} zone(s) imported.`, false);
        fileInput.value = "";
        await loadZones();
    } catch (error) {
        showMessage("Could not reach the server. Try again.", true);
    } finally {
        uploadButton.disabled = false;
    }
}

// Bruger serverens fejlbesked (fx "Line 3: top ... must be less than bottom ...") hvis den findes
async function errorText(response) {
    try {
        const problem = await response.json();
        if (problem.detail) {
            return problem.detail;
        }
    } catch (error) {
        // Svaret var ikke JSON. Falder tilbage til en generel besked nedenfor.
    }

    switch (response.status) {
        case 400: return "The file is not valid.";
        case 404: return "The well no longer exists.";
        case 413: return "The file is too large.";
        default: return "Something went wrong. Try again.";
    }
}

function showMessage(text, isError) {
    message.textContent = text;
    message.style.color = isError ? "red" : "green";
}

wellSelect.addEventListener("change", () => {
    showMessage("", false);
    loadZones();
});
form.addEventListener("submit", uploadZones);
loadWells();