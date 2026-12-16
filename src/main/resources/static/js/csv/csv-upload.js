const form = document.getElementById("csv-upload-form");
const wellSelect = document.getElementById("well-select");
const fileInput = document.getElementById("csv-file");
const previewSection = document.getElementById("preview-section");
const previewInfo = document.getElementById("preview-info");
const previewHead = document.getElementById("preview-head");
const previewBody = document.getElementById("preview-body");
const depthSelect = document.getElementById("depth-select");
const importButton = document.getElementById("import-button");
const message = document.getElementById("message");

// Column names that usually mean depth, used to pre-select the depth column
const DEPTH_NAMES = ["depth", "dybde", "dept", "md"];

// Loads all wells and fills the dropdown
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
        fileInput.disabled = true;
        return;
    }

    // The overview page sends the selected well as ?wellId=3, so it is chosen already
    const requestedWellId = new URLSearchParams(window.location.search).get("wellId");
    if (wells.some(well => String(well.id) === requestedWellId)) {
        wellSelect.value = requestedWellId;
    }
}

// Sends the chosen file to the preview endpoint and shows the result. Nothing is saved yet.
async function loadPreview() {
    previewSection.hidden = true;
    showMessage("", false);

    const file = fileInput.files[0];
    if (!file) {
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
        const response = await fetch("/api/csv-previews", {
            method: "POST",
            body: formData
        });
        if (!response.ok) {
            showMessage(await errorText(response), true);
            return;
        }
        showPreview(await response.json());
    } catch (error) {
        showMessage("Could not reach the server. Try again.", true);
    }
}

function showPreview(preview) {
    previewInfo.textContent = `Showing ${preview.rows.length} of ${preview.rowCount} rows.`;

    previewHead.innerHTML = "";
    previewHead.appendChild(createRow(preview.columns, "th"));
    if (preview.units.length > 0) {
        previewHead.appendChild(createRow(preview.units, "th"));
    }

    previewBody.innerHTML = "";
    for (const row of preview.rows) {
        previewBody.appendChild(createRow(row, "td"));
    }

    depthSelect.innerHTML = "";
    for (const column of preview.columns) {
        const option = document.createElement("option");
        option.value = column;
        option.textContent = column;
        depthSelect.appendChild(option);
    }
    depthSelect.value = guessDepthColumn(preview.columns);

    previewSection.hidden = false;
}

// textContent instead of innerHTML, so text from the file is never run as HTML
function createRow(values, cellTag) {
    const row = document.createElement("tr");
    for (const value of values) {
        const cell = document.createElement(cellTag);
        cell.textContent = value;
        row.appendChild(cell);
    }
    return row;
}

// Picks the first column whose name looks like depth, otherwise the first column
function guessDepthColumn(columns) {
    const match = columns.find(column =>
        DEPTH_NAMES.some(name => column.toLowerCase().includes(name)));
    return match ?? columns[0];
}

// Imports the file as a dataset on the chosen well
async function importCsv(event) {
    event.preventDefault();

    const file = fileInput.files[0];
    if (!file) {
        showMessage("Choose a CSV file first.", true);
        return;
    }

    const formData = new FormData();
    formData.append("file", file);
    formData.append("type", "LOG");
    formData.append("depthColumn", depthSelect.value);

    importButton.disabled = true;
    showMessage("Importing...", false);

    try {
        // No Content-Type header: the browser sets multipart/form-data with a boundary itself
        const response = await fetch(`/api/wells/${wellSelect.value}/datasets`, {
            method: "POST",
            body: formData
        });
        if (!response.ok) {
            showMessage(await errorText(response), true);
            return;
        }

        const result = await response.json();
        let text = `Imported ${result.curveCount} curves with ${result.sampleCount} samples.`;
        if (result.warnings.length > 0) {
            text += " Warning: " + result.warnings.join(" ");
        }
        showMessage(text, false);

        // Clears the form, so the same file is not imported twice by accident
        fileInput.value = "";
        previewSection.hidden = true;
    } catch (error) {
        showMessage("Could not reach the server. Try again.", true);
    } finally {
        importButton.disabled = false;
    }
}

// Uses the server's error message (e.g. "Line 5: 'abc' is not a valid number ...") if there is one
async function errorText(response) {
    try {
        const problem = await response.json();
        if (problem.detail) {
            return problem.detail;
        }
    } catch (error) {
        // The response was not JSON. Falls back to a general message below.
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

fileInput.addEventListener("change", loadPreview);
form.addEventListener("submit", importCsv);
loadWells();
