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

function showMessage(text, isError){
    message.textContent = text;
    message.style.color = isError ? "red" : "green";
}

wellSelect.addEventListener("change", fillNameInput);
form.addEventListener("submit", saveWell);
loadWells();

