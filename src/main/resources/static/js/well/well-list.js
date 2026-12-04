const tree = document.getElementById("well-list");
const wellTitle = document.getElementById("well-title");
const message = document.getElementById("message");
const plot = document.getElementById("plot");
const importInput = document.getElementById("import-input");

let wells = [];                     // GET /api/wells -> [{ id, name }]
const datasetsByWell = {};          // well id -> datasets, loaded when the well is opened
const curvesByDataset = {};         // dataset id -> { depths, depthUnit, nullValue, curves }, loaded when the dataset is opened
const openWellIds = new Set();
const openDatasetIds = new Set();
const visibleCurveIds = {};         // dataset id -> Set of ticked curve ids
let selectedDatasetId = null;
let selectedTitle = null;
// ?well=<name> in the URL opens that well (used after creating a new well)
const wellNameFromUrl = new URLSearchParams(location.search).get("well");

document.getElementById("new-well-button").onclick = () => location.href = "/create-well.html";
document.getElementById("import-button").onclick = () => importInput.click();
importInput.onchange = importFile;

loadWells();

// ---------- Server ----------

async function getJson(url) {
    const response = await fetch(url);
    if (!response.ok) throw new Error(`${url} answered ${response.status}`);
    return response.json();
}

async function loadWells() {
    try {
        wells = await getJson("/api/wells");
    } catch {
        message.textContent = "Could not load wells.";
        return;
    }
    const wellFromUrl = wells.find(well => well.name === wellNameFromUrl);
    if (wellFromUrl && !openWellIds.has(wellFromUrl.id)) {
        await toggleWell(wellFromUrl);
    } else {
        render();
    }
}

async function loadDatasets(wellId) {
    if (datasetsByWell[wellId]) return;
    datasetsByWell[wellId] = await getJson(`/api/wells/${wellId}/datasets`);
}

async function loadCurves(datasetId) {
    if (curvesByDataset[datasetId]) return;
    const data = await getJson(`/api/datasets/${datasetId}/curves`);
    curvesByDataset[datasetId] = data;
    visibleCurveIds[datasetId] = new Set(data.curves.slice(0, 3).map(curve => curve.id));
}

function saveWell(name) {
    return fetch("/api/well/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name })
    });
}

// ---------- Folders ----------

async function toggleWell(well) {
    if (openWellIds.has(well.id)) {
        openWellIds.delete(well.id);
        render();
        return;
    }
    openWellIds.add(well.id);
    render();                               // shows "Loading…" until the datasets arrive
    try {
        await loadDatasets(well.id);
    } catch {
        openWellIds.delete(well.id);
        alert(`Could not load the datasets for ${well.name}.`);
    }
    render();
}

async function toggleDataset(well, dataset) {
    if (openDatasetIds.has(dataset.id)) {
        openDatasetIds.delete(dataset.id);
        render();
        return;
    }
    openDatasetIds.add(dataset.id);
    selectedDatasetId = dataset.id;
    selectedTitle = `${well.name} / ${dataset.name}`;
    render();                               // shows "Loading…" until the curves arrive
    try {
        await loadCurves(dataset.id);
    } catch {
        openDatasetIds.delete(dataset.id);
        alert(`Could not load the curves for ${dataset.name}.`);
    }
    render();
}

// ---------- Import ----------

async function importFile() {
    const file = importInput.files[0];
    importInput.value = "";
    if (!file) return;

    const wellName = readWellName(await file.text());
    await saveWell(wellName);               // 409 just means the well already exists
    wells = await getJson("/api/wells");
    const well = wells.find(candidate => candidate.name === wellName);

    const form = new FormData();
    form.append("file", file);
    form.append("type", "LOG");
    const response = await fetch(`/api/wells/${well.id}/datasets`, { method: "POST", body: form });
    if (!response.ok) {
        alert(`Could not import ${file.name}.`);
        return;
    }
    const result = await response.json();

    delete datasetsByWell[well.id];         // reload so the new dataset shows up
    openWellIds.add(well.id);
    await loadDatasets(well.id);
    const dataset = datasetsByWell[well.id].find(candidate => candidate.id === result.datasetId);
    await toggleDataset(well, dataset);
}

// Reads the WELL value from the ~W section: "WELL.   RIGS-1  : WELL NAME"
function readWellName(text) {
    const match = text.match(/^\s*WELL\s*\.\S*\s+(.*?)\s*:/m);
    return match?.[1] || "Unnamed well";
}

// ---------- Page ----------

function render() {
    renderTree();
    renderPlot();
}

function renderTree() {
    tree.replaceChildren();
    if (wells.length === 0) {
        tree.append(hint("No wells yet."));
        return;
    }
    for (const well of wells) {
        const item = document.createElement("li");
        const isOpen = openWellIds.has(well.id);
        item.append(folderButton(well.name, isOpen, "well", () => toggleWell(well)));
        if (isOpen) item.append(createDatasetList(well));
        tree.append(item);
    }
}

function createDatasetList(well) {
    const datasets = datasetsByWell[well.id];
    if (!datasets) return hint("Loading datasets…");
    if (datasets.length === 0) return hint("No datasets – import a LAS file.");

    const list = document.createElement("ul");
    for (const dataset of datasets) {
        const item = document.createElement("li");
        const isOpen = openDatasetIds.has(dataset.id);
        const button = folderButton(dataset.name, isOpen, "dataset", () => toggleDataset(well, dataset));
        if (dataset.id === selectedDatasetId) button.classList.add("selected");
        item.append(button);
        if (isOpen) item.append(createCurveList(dataset.id));
        list.append(item);
    }
    return list;
}

function createCurveList(datasetId) {
    const data = curvesByDataset[datasetId];
    if (!data) return hint("Loading curves…");
    if (data.curves.length === 0) return hint("This dataset has no curves.");

    const box = document.createElement("div");
    box.className = "curves";
    const visible = visibleCurveIds[datasetId];
    for (const curve of data.curves) {
        const label = document.createElement("label");
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.checked = visible.has(curve.id);
        checkbox.onchange = () => {
            if (checkbox.checked) {
                visible.add(curve.id);
            } else {
                visible.delete(curve.id);
            }
            selectedDatasetId = datasetId;
            render();
        };
        label.append(checkbox, ` ${curve.mnemonic} (${curve.unit ?? ""})`);
        box.append(label);
    }
    return box;
}

function folderButton(text, isOpen, className, onClick) {
    const button = document.createElement("button");
    button.className = className;
    button.textContent = `${isOpen ? "▾" : "▸"} ${text}`;
    button.onclick = onClick;
    return button;
}

function hint(text) {
    const paragraph = document.createElement("p");
    paragraph.className = "hint";
    paragraph.textContent = text;
    return paragraph;
}

function renderPlot() {
    wellTitle.textContent = selectedTitle ?? "No dataset selected";
    const data = curvesByDataset[selectedDatasetId];
    const curves = data ? data.curves.filter(curve => visibleCurveIds[selectedDatasetId].has(curve.id)) : [];

    if (curves.length === 0) {
        Plotly.purge(plot);
        message.hidden = false;
        if (selectedDatasetId === null) message.textContent = "Open a well and pick a dataset.";
        else if (!data) message.textContent = "Loading curves…";
        else message.textContent = "Tick curves on the left to show them.";
        return;
    }
    message.hidden = true;

    const clean = values => values.map(value => value === data.nullValue ? null : value);

    // One track per curve, side by side, sharing the depth axis
    const trackWidth = 1 / curves.length;
    const layout = {
        paper_bgcolor: "#0f1115",
        plot_bgcolor: "#161a21",
        font: { color: "#8b93a1" },
        showlegend: false,
        dragmode: "pan",
        margin: { l: 60, r: 10, t: 50, b: 10 },
        yaxis: { autorange: "reversed", title: { text: `Depth (${data.depthUnit ?? "m"})` }, gridcolor: "#2a303b" }
    };

    const traces = curves.map((curve, index) => {
        const axis = index === 0 ? "" : index + 1;
        layout[`xaxis${axis}`] = {
            domain: [index * trackWidth + 0.01, (index + 1) * trackWidth - 0.01],
            side: "top",
            title: { text: `${curve.mnemonic} (${curve.unit ?? ""})` },
            gridcolor: "#2a303b",
            fixedrange: true
        };
        return { x: clean(curve.values), y: data.depths, xaxis: `x${axis}`, mode: "lines", name: curve.mnemonic };
    });

    Plotly.react(plot, traces, layout, { scrollZoom: true, responsive: true });
}