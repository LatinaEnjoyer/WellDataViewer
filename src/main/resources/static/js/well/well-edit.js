const form = document.getElementById("well-edit-form");
const wellSelect = document.getElementById("well-select");
const nameInput = document.getElementById("well-name");
const message = document.getElementById("message");

let wells = [];

async function loadWells(){
    const response = await fetch("/api/wells");
    wells = await response.json();

    wellSelect.innerHTML = "";
    for (const well of wells){
        const option = document.createElement("option");
        option.value = well.id;
        option.textContent = well.name;
        wellSelect.appendChild(option);
    }
    fillNameInput();
}
function fillNameInput(){
    const selectWell = wells.find(well => well.id === Number(wellSelect.value));
    nameInput.value = selectWell ? selectWell.name : "";
}
async function saveWell(event) {
    event.preventDefault();

    const selectedId = wellSelect.value;
    const response = await fetch(`/api/well/${selectedId}`, {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({name: nameInput.value.trim()})
    });
    if (!response.ok) {
        showMessage(errorText(response.status), true);
        return;

    }

    showMessage("Brønden er gemt.", false)
    await loadWells();
    wellSelect.value = selectedId;
    fillNameInput();
}

function errorText(status) {
    switch (status) {
        case 400: return "Navnet må ikke være tomt.";
        case 404: return "Brønden findes ikke længere.";
        case 409: return "Der findes allerede en brønd med det navn.";
        default: return "Noget gik galt. Prøv igen.";
    }
}


function showMessage(text, isError){
    message.textContent = text;
    message.style.color = isError ? "red" : "green";
}

wellSelect.addEventListener("change", fillNameInput);
form.addEventListener("submit", saveWell);
loadWells();