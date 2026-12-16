// Flag-et: lista, krijimi, zgjedhja dhe ndryshimi i gjendjes (moduli Flag Lifecycle)

// Celesi i flag-ut te zgjedhur ne tabele, ose null
let selectedFlag = null;

async function loadFlags() {
  const flags = await api("GET", "/flags");
  $("flagsBody").innerHTML = flags.map(renderFlagRow).join("")
    || emptyRow(5, "Nuk ka flag-e. Krijo nje me poshte.");
}

function renderFlagRow({ key, name, state, variations }) {
  const selected = selectedFlag === key ? "selected" : "";
  const variationList = variations.map(v => `${v.key}=${v.value}`).join(", ");

  // stopPropagation: klikimi i nje butoni nuk duhet ta zgjedhe rreshtin
  return `
    <tr class="clickable ${selected}" onclick="selectFlag('${key}')">
      <td><b>${key}</b></td>
      <td>${name}</td>
      <td><span class="badge ${state}">${state}</span></td>
      <td>${variationList || `<span class="muted">asnje</span>`}</td>
      <td onclick="event.stopPropagation()">
        <button class="small green" onclick="changeFlagState('${key}', 'activate')">Activate</button>
        <button class="small orange" onclick="changeFlagState('${key}', 'disable')">Disable</button>
        <button class="small dark" onclick="changeFlagState('${key}', 'archive')">Archive</button>
      </td>
    </tr>`;
}

function createFlag(form) {
  run(async () => {
    const flag = await api("POST", "/flags", {
      key: $("fKey").value,
      name: $("fName").value,
      description: $("fDesc").value
    });
    form.reset();
    selectedFlag = flag.key;
    await refresh();
  });
}

function selectFlag(key) {
  selectedFlag = key;
  run(refresh);
}

// operation: "activate", "disable" ose "archive"
function changeFlagState(key, operation) {
  run(async () => {
    await api("POST", `/flags/${key}/${operation}`);
    toast(`${key}: ${operation} u krye`);
    await refresh();
  });
}
