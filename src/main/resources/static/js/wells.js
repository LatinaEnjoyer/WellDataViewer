const API_URL = "/api/wells";

document.addEventListener("DOMContentLoaded", loadWells);

async function loadWells() {
    const status = document.getElementById("status");

    try {
        const response = await fetch(API_URL);
        if (!response.ok) {
            throw new Error(`Server responded ${response.status}`);
        }

        const wells = await response.json();

        if (wells.length === 0) {
            status.textContent = "Der er ikke importeret nogen brønde endnu.";
            return;
        }

        renderWells(wells);
        status.hidden = true;
    } catch (error) {
        console.error("Could not load wells:", error);
        status.textContent = "Kunne ikke hente brønde. Prøv igen senere.";
        status.className = "error";
    }
}

function renderWells(wells) {
    const tbody = document.getElementById("wells-body");
    tbody.innerHTML = "";

    for (const well of wells) {
        const row = document.createElement("tr");
        row.appendChild(createCell(well.name));
        row.appendChild(createCell(well.field ?? "–"));
        tbody.appendChild(row);
    }

    document.getElementById("wells-table").hidden = false;
}

// textContent instead of innerHTML so names from LAS files can't inject HTML
function createCell(text) {
    const td = document.createElement("td");
    td.textContent = text;
    return td;
}