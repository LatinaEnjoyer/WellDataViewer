const tree = document.getElementById("well-list");
const wellTitle = document.getElementById("well-title");
const message = document.getElementById("message");
const plot = document.getElementById("plot");
const importInput = document.getElementById("import-input");
const importButton = document.getElementById("import-button");
const overlayButton = document.getElementById("overlay-button");
const curveHeader = document.getElementById("curve-header");
const histogramPanel = document.getElementById("histogram-panel");
const histogramCurveSelect = document.getElementById("histogram-curve");
const histogramBinsInput = document.getElementById("histogram-bins");
const histogramPlot = document.getElementById("histogram");

let selectedWellId = null;
let wells = [];                     // GET /api/wells -> [{ id, name }]
const datasetsByWell = {};          // well id -> datasets, loaded when the well is opened
const curvesByDataset = {};// dataset id -> { depths, depthUnit, nullValue, curves }, loaded when the dataset is opened
const zonesByWell = {}; // well id -> zones, loaded when a dataset of the well is opened
const openWellIds = new Set();
const openDatasetIds = new Set();
const visibleCurveIds = {};         // dataset id -> Set of ticked curve ids
let selectedDatasetId = null;
let selectedTitle = null;
let overlay = false;
// ?well=<name> in the URL opens that well (used after creating a new well)
const wellNameFromUrl = new URLSearchParams(location.search).get("well");
importButton.onclick = () => importInput.click();
document.getElementById("new-well-button").onclick = () => location.href = "/create-well.html";
importInput.onchange = importFile;
window.onresize = renderPlot;
overlayButton.onclick = () => {
    overlay = !overlay;
    overlayButton.textContent = overlay ? "Separate tracks" :
        "Overlay curves";
    renderPlot();
};
histogramCurveSelect.onchange = renderHistogram;
histogramBinsInput.oninput = renderHistogram;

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
async function loadZones(wellId){
    if (zonesByWell[wellId]) return;
    try{
        zonesByWell[wellId] = await getJson(`/api/wells/${wellId}/zones`);
    } catch {
        zonesByWell[wellId]=[];// the curves can still be shown without zones
    }
}


// ---------- Folders ----------

async function toggleWell(well) {
    selectedWellId = well.id;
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
    selectedWellId = well.id;
    selectedDatasetId = dataset.id;
    selectedTitle = `${well.name} / ${dataset.name}`;
    render();                               // shows "Loading…" until the curves arrive
    try {
        await Promise.all([loadCurves(dataset.id), loadZones(well.id)]);
    } catch {
        openDatasetIds.delete(dataset.id);
        alert(`Could not load the curves for ${dataset.name}.`);
    }
    render();
}

async function deleteWell(well, button) {
    if (!confirm(`Delete "${well.name}" and all its datasets and curves?`)) return;
    if (!await requestDeletion(`/api/${well.id}`, well.name, button)) return;

    for (const dataset of datasetsByWell[well.id] ?? []) {
        clearDataset(dataset.id);
    }
    delete datasetsByWell[well.id];
    delete zonesByWell[well.id];
    openWellIds.delete(well.id);
    wells = wells.filter(candidate => candidate.id !== well.id);
    if (selectedWellId === well.id) selectedWellId = null;
    render();
}

async function deleteDataset(well, dataset, button) {
    if (!confirm(`Delete "${dataset.name}" and all its curves?`)) return;
    if (!await requestDeletion(`/api/datasets/${dataset.id}`, dataset.name, button)) return;

    const datasets = datasetsByWell[well.id];
    if (datasets) {
        datasetsByWell[well.id] = datasets.filter(candidate => candidate.id !== dataset.id);
    }
    clearDataset(dataset.id);
    render();
}

async function requestDeletion(url, name, button) {
    button.disabled = true;
    try {
        const response = await fetch(url, { method: "DELETE" });
        if (!response.ok) throw new Error(`Delete returned ${response.status}`);
        return true;
    } catch {
        button.disabled = false;
        alert(`Could not delete ${name}.`);
        return false;
    }
}

function clearDataset(datasetId) {
    openDatasetIds.delete(datasetId);
    delete curvesByDataset[datasetId];
    delete visibleCurveIds[datasetId];
    if (selectedDatasetId === datasetId) {
        selectedDatasetId = null;
        selectedTitle = null;
    }
}

// ---------- Import ----------

async function importFile() {
    const file = importInput.files[0];
    importInput.value = "";
    const well = wells.find(candidate => candidate.id === selectedWellId);
    if (!file || !well) return;

    const form = new FormData();
    form.append("file", file);
    form.append("type", "LOG");
    const response = await fetch(`/api/wells/${well.id}/datasets`, { method: "POST", body: form });
    if (!response.ok) {
        alert(`Could not import ${file.name} into ${well.name}.`);
        return;
    }
    const result = await response.json();
    if (result.warnings.length > 0) {
        alert(`Imported with warnings:\n${result.warnings.join("\n")}`);
    }

    delete datasetsByWell[well.id];         // reload so the new dataset shows up
    openWellIds.add(well.id);
    await loadDatasets(well.id);
    const dataset = datasetsByWell[well.id].find(candidate => candidate.id === result.datasetId);
    await toggleDataset(well, dataset);
}

// ---------- Page ----------

function render() {
    renderTree();
    renderImportButton();
    renderPlot();
    renderHistogram();

}
function renderImportButton() {
    const well = wells.find(candidate => candidate.id === selectedWellId);
    importButton.disabled = !well;
    importButton.textContent = well ? `Import into ${well.name}` : "Import file";
    importButton.title = well ? "" : "Select a well first";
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
        const wellButton = folderButton(well.name, isOpen, "well", () => toggleWell(well));
        if (well.id === selectedWellId) wellButton.classList.add("selected");
        item.append(folderRow(wellButton, `Delete well ${well.name}`, button => deleteWell(well, button)));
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
        item.append(folderRow(button, `Delete dataset ${dataset.name}`, deleteButton =>
            deleteDataset(well, dataset, deleteButton)));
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

function folderRow(folderButton, deleteLabel, onDelete) {
    const row = document.createElement("div");
    row.className = "folder-row";

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.textContent = "Delete";
    deleteButton.setAttribute("aria-label", deleteLabel);
    deleteButton.onclick = () => onDelete(deleteButton);
    row.append(folderButton, deleteButton);
    return row;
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
function headerRow(curve,[min,max],color){
    const row = document.createElement("div");
    row.className = "curve-row";
    row.style.borderBottomColor = color;
    const text = value => Object.assign(document.createElement("span"), {textContent: value});
    row.append(text(+min.toPrecision(3)),text(`${curve.mnemonic} ${curve.unit ?? ""}`), text(+max.toPrecision(3)));
    return row;
}

function wellIdOfDataset(datasetId) {
    return wells.find(well => datasetsByWell[well.id]?.some(dataset => dataset.id === datasetId))?.id;
}

// Plotly settings that always show the download button and give the PNG a readable name
function downloadOptions(...nameParts) {
    return {
        displayModeBar: true,
        displaylogo: false,
        toImageButtonOptions: {format: "png", filename: fileName(...nameParts), scale: 2}
    };
}
// Turns e.g. "Test / RRS-SYN-0001 (1)" and "log-plot" into "Test-RRS-SYN-0001-1_log-plot"
function fileName(...parts) {
    return parts
        .map(part => part.replace(/[^\p{L}\p{N}_-]+/gu, "-").replace(/^-+|-+$/g, ""))
        .join("_");
}

function renderPlot() {
    if (crossplot) { renderCrossPlot(); return;}

    wellTitle.textContent = selectedTitle ?? "No dataset selected";
    const data = curvesByDataset[selectedDatasetId];
    const curves = data ? data.curves.filter(curve => visibleCurveIds[selectedDatasetId].has(curve.id)) : [];

    if (curves.length === 0) {
        Plotly.purge(plot);
        curveHeader.replaceChildren();
        message.hidden = false;
        if (selectedDatasetId === null) message.textContent = "Open a well and pick a dataset.";
        else if (!data) message.textContent = "Loading curves…";
        else message.textContent = "Tick curves on the left to show them.";
        return;
    }
    message.hidden = true;

    const clean = values => values.map(value => value === data.nullValue ? null : value);

    const colors = ["#4cc9f0", "#f72585", "#ffd166", "#06d6a0", "#b388ff"];
    const trackCount = overlay ? 1 : curves.length;
    const trackPx = Math.min(500, (plot.clientWidth - 70) / trackCount);
    const trackWidth = 1 / curves.length;
    //extra x axis in overlay mode
    const layout = {
        paper_bgcolor: "#0f1115",
        plot_bgcolor: "#161a21",
        font: { color: "#8b93a1" },
        showlegend: false,
        dragmode: "pan",
        modebar: { bgcolor: "transparent", color: "#8b93a1", activecolor: "#e6e8eb" },
        margin: { l: 60, r: 10, t: overlay ? 10 : 50, b: 40 },
        width: 70 + trackCount * trackPx,
        yaxis: { autorange: "reversed", title: { text: `Depth (${data.depthUnit ?? "m"})` }, gridcolor: "#2a303b" }
    };
    curveHeader.replaceChildren();
    curveHeader.style.width = `${trackPx}px`;
    const traces = curves.map((curve, index) => {
        const axis = index === 0 ? "" : index + 1;
        const color = colors[index % colors.length];
        const x = clean(curve.values);
        if (overlay) {
            const numbers = x.filter(value => value !== null);
            const range = [numbers.reduce((a, b) => Math.min(a, b), Infinity), numbers.reduce((a, b) => Math.max(a, b), -Infinity)];
            curveHeader.append(headerRow(curve, range, color));
            layout[`xaxis${axis}`] = { range, showticklabels: false, showgrid: index === 0, gridcolor: "#2a303b",
                fixedrange: true, ...(index > 0 && { overlaying: "x" }) };
        } else {
            layout[`xaxis${axis}`] = { title: { text: `${curve.mnemonic} (${curve.unit ?? ""})` }, side: "top",
                domain: [index * trackWidth + 0.01, (index + 1) * trackWidth - 0.01], gridcolor: "#2a303b", fixedrange: true };
        }
        return { x, y: data.depths, xaxis: `x${axis}`, mode: "lines", name: curve.mnemonic, line: { color } };
    });

    const zones = zonesByWell[wellIdOfDataset(selectedDatasetId)] ?? [];
    layout.shapes = zones.map(zone => ({
        type: "rect",
            xref: "paper", x0: 0, x1: 1,
            yref: "y", y0: zone.topDepth, y1: zone.bottomDepth,
            fillcolor: zone.color,
            opacity: 0.25,
            line: { width: 0 },
        layer: "below"
    }));
    layout.annotations = zones.map(zone => ({
        xref: "paper", x: 0, xanchor: "left",
        yref: "y", y: zone.topDepth, yanchor: "top",
        text: zone.name,
        showarrow: false,
        font: { size: 11, color: "#e6e9ef" }
    }));

    Plotly.react(plot, traces, layout, {
        scrollZoom: true, responsive: true, ...downloadOptions(selectedTitle, "log-plot" )});
}
// ---------- Histogram ----------

let histogramDatasetId = null;  // the dataset the curve dropdown was filled for

function renderHistogram(){
    const data = curvesByDataset[selectedDatasetId];
    if (!data || data.curves.length === 0) {
        histogramPanel.hidden = true;
        Plotly.purge(histogramPlot);
        return;
    }
    histogramPanel.hidden = false;
    fillHistogramCurveSelect(selectedDatasetId, data.curves);

    const curve = data.curves.find(candidate => String(candidate.id)=== histogramCurveSelect.value);
    const values = curve.values.filter(value => value !== null && value !== data.nullValue);
    if (values.length === 0){
        Plotly.purge(histogramPlot);
        return;
    }

    // Exact bin count: Plotly's nbinsx is only a maximum, so the bins are set by hand
    const binCount = Math.min(200, Math.max(1, Math.round(Number(histogramBinsInput.value))|| 20));
    const min = values.reduce((a,b)=> Math.min(a,b), Infinity);
    const max = values.reduce((a,b)=> Math.max(a,b), -Infinity);
    const size = max > min ? (max -min) /binCount * 1.000001 : 1; // tiny extra so max lands in the last bin

    const trace = {
        type: "histogram",
        x: values,
        xbins: { start: min, end: min + size * binCount, size },
        marker: { color: "#4cc9f0", line: { color: "#0f1115", width: 1 } }
    };
    const layout ={
        paper_bgcolor: "#0f1115",
        plot_bgcolor: "#161a21",
        font: { color: "#8b93a1" },
        margin: { l: 60, r: 10, t: 10, b: 45 },
        bargap: 0.02,
        xaxis: { title: { text: `${curve.mnemonic} (${curve.unit ?? ""})` }, gridcolor: "#2a303b" },
        yaxis: { title: { text: "Count" }, gridcolor: "#2a303b" }
    };
    Plotly.react(histogramPlot,  [trace], layout, {
        responsive: true, ...downloadOptions(selectedTitle, curve.mnemonic, "histogram")});


    // Rebuilds the dropdown only when another dataset is shown, so the user's choice is kept
    function fillHistogramCurveSelect(datasetId, curves){
        if (histogramDatasetId === datasetId) return;
        histogramDatasetId = datasetId;
        histogramCurveSelect.replaceChildren(
            ...curves.map(curve => new Option(`${curve.mnemonic} (${curve.unit ?? ""})`, curve.id)));
    }
}

