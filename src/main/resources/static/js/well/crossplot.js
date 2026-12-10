const crossplotButton = document.getElementById("crossplot-button");
const pickers = document.getElementById("crossplot-pickers");

let crossplot = false;
let xCurveId = null;
let yCurveId = null;

crossplotButton.onclick = () => {
    crossplot = !crossplot;
    pickers.hidden = !crossplot;
    overlayButton.hidden = crossplot;
    crossplotButton.textContent = crossplot ? "Logplot" :
        "Crossplot";
    renderPlot();
};

function renderCurvePickers(){
    pickers.replaceChildren();
    const data = curvesByDataset[selectedDatasetId];
    if (!data) return;
    const curves = data.curves;
    if (!curves.some(curve => curve.id === xCurveId)) xCurveId = null;
    if (!curves.some(curve => curve.id === yCurveId)) yCurveId = null;
    if (curves.length === 0) return;
    const xLabel = createCurveSelect(curves, "X: ", "Choose X curve",
        xCurveId, id => { xCurveId = id; renderPlot(); });
    const yLabel = createCurveSelect(curves, "Y: ", "Choose Y curve",
        yCurveId, id => { yCurveId = id; renderPlot(); })
    pickers.append(xLabel,yLabel);
}

function createCurveSelect(curves, labelText, placeholderText, selectedId, onChange){
    const placeholder = document.createElement("option");

    placeholder.value = "";
    placeholder.textContent = placeholderText;
    const select = document.createElement("select");

    select.append(placeholder);
    for(const curve of curves){
        const item = document.createElement("option");
        item.value = curve.id;
        item.textContent = curve.mnemonic;
        select.append(item);
    }

    select.value = selectedId ?? "";
    select.onchange = () => {
        const id = select.value === "" ? null : Number(select.value);
        onChange(id);
    }
    const label = document.createElement("label");
    label.append(labelText, select);
    return label;
}

async function renderCrossPlot(){
    renderCurvePickers();
    wellTitle.textContent = selectedTitle ?? "No dataset selected";
    const data = curvesByDataset[selectedDatasetId];
    if (xCurveId === null || yCurveId === null || selectedDatasetId === null || !data) {
        Plotly.purge(plot);
        curveHeader.replaceChildren();
        message.hidden = false;
        if (selectedDatasetId === null) message.textContent = "Open a well and pick a dataset.";
        else if (!data) message.textContent = "Loading curves…";
        else message.textContent = "Choose curves for X and Y axis.";
        return;
    }
    message.hidden = true;
    let result;
    try{result = await getJson(`/api/datasets/${selectedDatasetId}/crossplot?xCurveId=${xCurveId}&yCurveId=${yCurveId}`)
    }catch (e) {
        message.hidden = false;
        message.textContent = "Could not load crossplot.";
        Plotly.purge(plot);
        return;
    }
    const trace = {
        x: result.xAxis,
        y: result.yAxis,
        customdata: result.depths,
        type: "scatter",
        mode: "markers",
        marker: {
            size: 5,
            color: result.depths,
            colorscale: "Viridis",
            reversescale: true,
            colorbar: { title: { text: "Depth" } }
        },
        hovertemplate: `${result.xMnemonic}: %{x}<br>${result.yMnemonic}: %{y}<br>Depth: %{customdata}<extra></extra>`
    };
    const layout = {
        paper_bgcolor: "#0f1115",
        plot_bgcolor: "#161a21",
        font: { color: "#8b93a1" },
        showlegend: false,
        dragmode: "pan",
        modebar: { bgcolor: "transparent", color: "#8b93a1", activecolor: "#e6e8eb" },
        margin: { l: 70, r: 20, t: 20, b: 60 },
        xaxis: { title: { text: `${result.xMnemonic} (${result.xUnit ?? ""})` }, gridcolor: "#2a303b" },
        yaxis: { title: { text: `${result.yMnemonic} (${result.yUnit ?? ""})` }, gridcolor: "#2a303b" }
    };
    curveHeader.replaceChildren();
    Plotly.react(plot, [trace], layout, { scrollZoom: true, responsive: true });
}