// Gets statistics for one curve and puts them in the table.
// column is "x" or "y"
async function showStatistics(column, curveId, curveName) {
    const response = await fetch("/api/stats?curveId=" + curveId);
    const stats = await response.json();

    document.getElementById(column + "-name").textContent = curveName;
    document.getElementById(column + "-count").textContent = stats.count;
    document.getElementById(column + "-min").textContent = formatNumber(stats.min);
    document.getElementById(column + "-max").textContent = formatNumber(stats.max);
    document.getElementById(column + "-mean").textContent = formatNumber(stats.mean);
    document.getElementById(column + "-median").textContent = formatNumber(stats.median);
    document.getElementById(column + "-std").textContent = formatNumber(stats.standardDeviation);
}

// Shows 3 decimals, or "-" if there is no value
function formatNumber(value) {
    if (value === null) {
        return "-";
    }
    return value.toFixed(3);
}