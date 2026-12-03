const wellList = document.getElementById("well-list");
const wellTitle = document.getElementById("well-title");
const message = document.getElementById("message");
const plot = document.getElementById("plot");
const importInput = document.getElementById("import-input");

let wells = [];             // from GET /api/wells
let selectedWellName = null;
const logs = {};            // well name -> imported LAS data
const visibleCurves = {};   // well name -> Set of curve mnemonics

document.getElementById("add-well-button").onclick = addWell;
document.getElementById("import-button").onclick = () => importInput.click();
importInput.onchange = importFile;

loadWells();

// ---------- Server ----------

async function loadWells() {
    const response = await fetch("/api/wells");
    wells = await response.json();
    render();
}

function saveWell(name) {
    return fetch("/api/well/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name })
    });
}

async function addWell() {
    const name = prompt("Name of the new well:")?.trim();
    if (!name) return;

    const response = await saveWell(name);
    if (response.status === 409) {
        alert("A well with that name already exists.");
        return;
    }
    if (!response.ok) {
        alert("Could not save the well.");
        return;
    }
    selectedWellName = name;
    await loadWells();
}

// ---------- Import ----------

async function importFile() {
    const file = importInput.files[0];
    importInput.value = "";
    if (!file) return;

    const log = parseLas(await file.text());
    if (log.curves.length === 0) {
        alert(`Could not find any curves in ${file.name}.`);
        return;
    }

    await saveWell(log.wellName);   // 409 just means the well already exists
    logs[log.wellName] = log;
    visibleCurves[log.wellName] = new Set(log.curves.slice(0, 3).map(curve => curve.mnemonic));
    selectedWellName = log.wellName;
    await loadWells();
}

// Reads a LAS 2.0 file. The first curve is the depth.
function parseLas(text) {
    let section = "";
    let wellName = "Unnamed well";
    let nullValue = null;
    const curveInfo = [];
    const rows = [];

    for (const rawLine of text.split(/\r?\n/)) {
        const line = rawLine.trim();
        if (!line || line.startsWith("#")) continue;

        if (line.startsWith("~")) {
            section = line[1].toUpperCase();
        } else if (section === "A") {
            rows.push(line.split(/\s+/).map(Number));
        } else {
            // MNEM.UNIT  VALUE : DESCRIPTION
            const match = line.match(/^([^.]+)\.(\S*)\s*(.*?)\s*:\s*(.*)$/);
            if (!match) continue;
            const [, mnemonic, unit, value, description] = match.map(part => part.trim());

            if (section === "W" && mnemonic === "WELL") wellName = value;
            if (section === "W" && mnemonic === "NULL") nullValue = Number(value);
            if (section === "C") curveInfo.push({ mnemonic, unit, description });
        }
    }

    const column = index => rows.map(row =>
        row[index] === nullValue || Number.isNaN(row[index]) ? null : row[index]);

    const [depthInfo, ...logInfo] = curveInfo;
    return {
        wellName,
        depthUnit: depthInfo?.unit || "m",
        depth: column(0),
        curves: logInfo.map((info, index) => ({ ...info, values: column(index + 1) }))
    };
}

// ---------- Page ----------

function render() {
    renderWellList();
    renderPlot();
}

function renderWellList() {
    wellList.replaceChildren();

    for (const well of wells) {
        const item = document.createElement("li");
        const button = document.createElement("button");
        button.textContent = well.name;
        button.className = well.name === selectedWellName ? "well selected" : "well";
        button.onclick = () => {
            selectedWellName = well.name;
            render();
        };
        item.appendChild(button);

        if (well.name === selectedWellName) {
            item.appendChild(createCurveList(well.name));
        }
        wellList.appendChild(item);
    }
}

function createCurveList(wellName) {
    const box = document.createElement("div");
    box.className = "curves";
    const log = logs[wellName];

    if (!log) {
        const hint = document.createElement("p");
        hint.textContent = "No curves yet – import a LAS file.";
        box.appendChild(hint);
        return box;
    }

    for (const curve of log.curves) {
        const label = document.createElement("label");
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.checked = visibleCurves[wellName].has(curve.mnemonic);
        checkbox.onchange = () => {
            if (checkbox.checked) {
                visibleCurves[wellName].add(curve.mnemonic);
            } else {
                visibleCurves[wellName].delete(curve.mnemonic);
            }
            renderPlot();
        };
        label.append(checkbox, ` ${curve.mnemonic} – ${curve.description}`);
        box.appendChild(label);
    }
    return box;
}

function renderPlot() {
    wellTitle.textContent = selectedWellName ?? "No well selected";
    const log = logs[selectedWellName];
    const curves = log ? log.curves.filter(curve => visibleCurves[selectedWellName].has(curve.mnemonic)) : [];

    if (curves.length === 0) {
        Plotly.purge(plot);
        message.hidden = false;
        if (!selectedWellName) message.textContent = "Select a well or import a LAS file.";
        else if (!log) message.textContent = "No curve data for this well. Import its LAS file.";
        else message.textContent = "Tick curves on the left to show them.";
        return;
    }
    message.hidden = true;

    // One track per curve, side by side, sharing the depth axis
    const trackWidth = 1 / curves.length;
    const layout = {
        paper_bgcolor: "#0f1115",
        plot_bgcolor: "#161a21",
        font: { color: "#8b93a1" },
        showlegend: false,
        dragmode: "pan",
        margin: { l: 60, r: 10, t: 50, b: 10 },
        yaxis: { autorange: "reversed", title: { text: `Depth (${log.depthUnit})` }, gridcolor: "#2a303b" }
    };

    const traces = curves.map((curve, index) => {
        const axis = index === 0 ? "" : index + 1;
        layout[`xaxis${axis}`] = {
            domain: [index * trackWidth + 0.01, (index + 1) * trackWidth - 0.01],
            side: "top",
            title: { text: `${curve.mnemonic} (${curve.unit})` },
            gridcolor: "#2a303b",
            fixedrange: true
        };
        return { x: curve.values, y: log.depth, xaxis: `x${axis}`, mode: "lines", name: curve.mnemonic };
    });

    Plotly.react(plot, traces, layout, { scrollZoom: true, responsive: true });
}