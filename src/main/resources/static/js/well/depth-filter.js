// US-14: limit the plots (and statistics) to one zone or a depth interval.
// The filter is sent to the backend as ?zoneId=3 or ?from=1200&to=1400.

const depthFilterBar = document.getElementById("depth-filter");
const filterZoneSelect = document.getElementById("filter-zone");
const filterFromInput = document.getElementById("filter-from");
const filterToInput = document.getElementById("filter-to");
const filterApplyButton = document.getElementById("filter-apply");
const filterClearButton = document.getElementById("filter-clear");
const filterStatus = document.getElementById("filter-status");

let depthFilter = { zoneId: null, from: null, to: null };
let depthFilterWellId = null;       // the well the filter was made for (zones belong to one well)
let filteredData = null;            // { datasetId, query, data } for the selected dataset
let filteredDataLoading = null;     // the query being loaded, so it is only requested once
let filterZoneOptionsKey = null;    // which well and zones the dropdown was filled for

// A zone and an interval can not be used together, so choosing one clears the other
filterZoneSelect.onchange = () => {
    const hasZone = filterZoneSelect.value !== "";
    filterFromInput.disabled = hasZone;
    filterToInput.disabled = hasZone;
    if (hasZone) {
        filterFromInput.value = "";
        filterToInput.value = "";
    }
};
filterApplyButton.onclick = applyDepthFilter;
filterClearButton.onclick = () => {
    clearDepthFilter();
    render();
};

function isDepthFilterActive() {
    return depthFilter.zoneId !== null || depthFilter.from !== null || depthFilter.to !== null;
}

// e.g. "?zoneId=3" or "?from=1200&to=1400", or "" without a filter.
// Use depthFilterQuery("&") when the URL already has other parameters.
function depthFilterQuery(prefix = "?") {
    const params = new URLSearchParams();
    if (depthFilter.zoneId !== null) {
        params.set("zoneId", depthFilter.zoneId);
    } else {
        if (depthFilter.from !== null) params.set("from", depthFilter.from);
        if (depthFilter.to !== null) params.set("to", depthFilter.to);
    }
    const text = params.toString();
    return text ? prefix + text : "";
}

// The data the plots should use: the filtered data when a filter is set, otherwise all data
function plotData() {
    if (!isDepthFilterActive()) {
        return curvesByDataset[selectedDatasetId];
    }
    const current = filteredData;
    if (current && current.datasetId === selectedDatasetId && current.query === depthFilterQuery()) {
        return current.data;
    }
    return undefined;   // still loading, the plots show "Loading curves…"
}

async function applyDepthFilter() {
    const zoneId = filterZoneSelect.value === "" ? null : Number(filterZoneSelect.value);
    const from = numberOrNull(filterFromInput.value);
    const to = numberOrNull(filterToInput.value);

    if ((filterFromInput.value.trim() !== "" && from === null) || (filterToInput.value.trim() !== "" && to === null)) {
        showFilterStatus("From and To must be numbers.", true);
        return;
    }
    if (from !== null && to !== null && from > to) {
        showFilterStatus("From must not be greater than To.", true);
        return;
    }
    depthFilter = { zoneId, from: zoneId === null ? from : null, to: zoneId === null ? to : null };
    depthFilterWellId = wellIdOfDataset(selectedDatasetId);
    filteredData = null;
    render();
}

function clearDepthFilter() {
    depthFilter = { zoneId: null, from: null, to: null };
    filteredData = null;
    filterZoneSelect.value = "";
    filterFromInput.value = "";
    filterToInput.value = "";
    filterFromInput.disabled = false;
    filterToInput.disabled = false;
    showFilterStatus("", false);
}

// Called from render() in well-list.js
function renderDepthFilter() {
    depthFilterBar.hidden = selectedDatasetId === null;
    if (selectedDatasetId === null) return;

    const wellId = wellIdOfDataset(selectedDatasetId);
    // A zone from another well is not valid for this dataset, so the filter is cleared
    if (isDepthFilterActive() && wellId !== depthFilterWellId) {
        clearDepthFilter();
    }
    fillZoneOptions(wellId);

    if (!isDepthFilterActive()) return;
    if (!plotData()) {
        loadFilteredData();
        showFilterStatus("Loading…", false);
        return;
    }
    if (plotData().depths.length === 0) {
        showFilterStatus("No measurements in this interval.", true);
    } else {
        showFilterStatus(`Showing ${describeFilter()} (${plotData().depths.length} depths).`, false);
    }
}

async function loadFilteredData() {
    const datasetId = selectedDatasetId;
    const query = depthFilterQuery();
    if (filteredDataLoading === `${datasetId}${query}`) return;
    filteredDataLoading = `${datasetId}${query}`;
    try {
        const response = await fetch(`/api/datasets/${datasetId}/curves${query}`);
        if (!response.ok) {
            const problem = await response.json().catch(() => ({}));
            clearDepthFilter();
            showFilterStatus(problem.detail ?? "Could not apply the filter.", true);
            render();
            return;
        }
        filteredData = { datasetId, query, data: await response.json() };
    } catch {
        showFilterStatus("Could not reach the server. Try again.", true);
        return;
    } finally {
        filteredDataLoading = null;
    }
    render();
}

// Rebuilds the dropdown only when another well is shown or its zones change, so the choice is kept
function fillZoneOptions(wellId) {
    const zones = zonesByWell[wellId] ?? [];
    const key = `${wellId}:${zones.map(zone => zone.id).join(",")}`;
    if (filterZoneOptionsKey === key) return;
    filterZoneOptionsKey = key;

    const options = [new Option("All depths", "")];
    for (const zone of zones) {
        options.push(new Option(`${zone.name} (${zone.topDepth}–${zone.bottomDepth})`, zone.id));
    }
    filterZoneSelect.replaceChildren(...options);
    filterZoneSelect.value = depthFilter.zoneId === null ? "" : String(depthFilter.zoneId);
    filterZoneSelect.disabled = zones.length === 0;
}

function describeFilter() {
    if (depthFilter.zoneId !== null) {
        const zones = zonesByWell[depthFilterWellId] ?? [];
        const zone = zones.find(candidate => candidate.id === depthFilter.zoneId);
        return zone ? `zone ${zone.name}` : "the chosen zone";
    }
    if (depthFilter.from !== null && depthFilter.to !== null) return `${depthFilter.from} – ${depthFilter.to}`;
    if (depthFilter.from !== null) return `from ${depthFilter.from}`;
    return `down to ${depthFilter.to}`;
}

function numberOrNull(text) {
    if (text.trim() === "") return null;
    const number = Number(text.replace(",", "."));
    return Number.isFinite(number) ? number : null;
}

function showFilterStatus(text, isError) {
    filterStatus.textContent = text;
    filterStatus.classList.toggle("error", isError);
}
