const histogramPanel = document.getElementById("histogram-panel");
const histogramCurveSelect = document.getElementById("histogram-curve");
const histogramBinsInput = document.getElementById("histogram-bins");
const histogramPlot = document.getElementById("histogram");

histogramCurveSelect.onchange = renderHistogram;
histogramBinsInput.oninput = renderHistogram;

let histogramDatasetId = null;  // the dataset the curve dropdown was filled for

function renderHistogram() {
    if (view !== "histogram") {
        histogramPanel.hidden = true;
        return;
    }
    const data = curvesByDataset[selectedDatasetId];
    if (!data || data.curves.length === 0) {
        histogramPanel.hidden = true;
        Plotly.purge(histogramPlot);
        return;
    }
    histogramPanel.hidden = false;
    const histogramPanel = document.getElementById("histogram-panel");
    const histogramCurveSelect = document.getElementById("histogram-curve");
    const histogramBinsInput = document.getElementById("histogram-bins");
    const histogramPlot = document.getElementById("histogram");

    histogramCurveSelect.onchange = renderHistogram;
    histogramBinsInput.oninput = renderHistogram;

    let histogramDatasetId = null;  // the dataset the curve dropdown was filled for

    function renderHistogram() {
        if (view !== "histogram") {
            histogramPanel.hidden = true;
            return;
        }
        const data = curvesByDataset[selectedDatasetId];
        if (!data || data.curves.length === 0) {
            histogramPanel.hidden = true;
            Plotly.purge(histogramPlot);
            return;
        }
        histogramPanel.hidden = false;
        fillHistogramCurveSelect(selectedDatasetId, data.curves);

        const curve = data.curves.find(candidate => String(candidate.id) === histogramCurveSelect.value);
        const values = curve.values.filter(value => value !== null && value !== data.nullValue);
        if (values.length === 0) {
            Plotly.purge(histogramPlot);
            return;
        }

        // Exact bin count: Plotly's nbinsx is only a maximum, so the bins are set by hand
        const binCount = Math.min(200, Math.max(1, Math.round(Number(histogramBinsInput.value)) || 20));
        const min = values.reduce((a, b) => Math.min(a, b), Infinity);
        const max = values.reduce((a, b) => Math.max(a, b), -Infinity);
        const size = max > min ? (max - min) / binCount * 1.000001 : 1; // tiny extra so max lands in the last bin

        const trace = {
            type: "histogram",
            x: values,
            xbins: {start: min, end: min + size * binCount, size},
            marker: {color: "#4cc9f0", line: {color: "#0f1115", width: 1}}
        };
        const layout = {
            paper_bgcolor: "#0f1115",
            plot_bgcolor: "#161a21",
            font: {color: "#8b93a1"},
            margin: {l: 60, r: 10, t: 10, b: 45},
            bargap: 0.02,
            xaxis: {title: {text: `${curve.mnemonic} (${curve.unit ?? ""})`}, gridcolor: "#2a303b"},
            yaxis: {title: {text: "Count"}, gridcolor: "#2a303b"}
        };
        Plotly.react(histogramPlot, [trace], layout, {
            responsive: true, ...downloadOptions(selectedTitle, curve.mnemonic, "histogram")
        });

        // US-12: statistics box next to the histogram
        showHistogramStatistics(curve.id, curve.mnemonic, curve.unit);


        // Rebuilds the dropdown only when another dataset is shown, so the user's choice is kept
        function fillHistogramCurveSelect(datasetId, curves) {
            if (histogramDatasetId === datasetId) return;
            histogramDatasetId = datasetId;
            histogramCurveSelect.replaceChildren(
                ...curves.map(curve => new Option(`${curve.mnemonic} (${curve.unit ?? ""})`, curve.id)));
        }
    }

// US-12: gets statistics for one curve from GET /api/stats and puts them in the box
    async function showHistogramStatistics(curveId, curveName, unit) {
        const response = await fetch("/api/stats?curveId=" + curveId);
        const stats = await response.json();

        document.getElementById("hist-title").textContent = "Statistics · " + curveName + " (" + (unit ?? "") + ")";
        document.getElementById("hist-count").textContent = stats.count;
        document.getElementById("hist-min").textContent = formatStatistic(stats.min);
        document.getElementById("hist-max").textContent = formatStatistic(stats.max);
        document.getElementById("hist-mean").textContent = formatStatistic(stats.mean);
        document.getElementById("hist-median").textContent = formatStatistic(stats.median);
        document.getElementById("hist-std").textContent = formatStatistic(stats.standardDeviation);
        document.getElementById("hist-p10").textContent = formatStatistic(stats.p10);
        document.getElementById("hist-p90").textContent = formatStatistic(stats.p90);
    }

// Big numbers (like GR 84.0) get 1 decimal, small numbers (like NPHI 0.294) get 3. No value is "-".
    function formatStatistic(value) {
        if (value === null) {
            return "-";
        }
        if (Math.abs(value) >= 10) {
            return value.toFixed(1);
        }
        return value.toFixed(3);
    }
}