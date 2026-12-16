// Ambientet: lista, zgjedhja dhe krijimi

function currentEnvironment() {
  return $("envSelect").value;
}

async function loadEnvironments() {
  const environments = await api("GET", "/environments");

  // Ruaj ambientin e zgjedhur, sepse lista ndertohet nga e para
  const selected = currentEnvironment();
  $("envSelect").innerHTML = environments.map(renderEnvironmentOption).join("");
  if (selected) $("envSelect").value = selected;

  $("envBody").innerHTML = environments.map(renderEnvironmentRow).join("")
    || emptyRow(3, "Nuk ka ambiente. Shto nje me poshte.");
}

function renderEnvironmentOption({ key, name }) {
  return `<option value="${key}">${name} (${key})</option>`;
}

function renderEnvironmentRow({ key, name, production }) {
  return `
    <tr>
      <td>${key}</td>
      <td>${name}</td>
      <td>${production ? "po" : "jo"}</td>
    </tr>`;
}

function createEnvironment(form) {
  run(async () => {
    await api("POST", "/environments", {
      key: $("eKey").value,
      name: $("eName").value,
      production: $("eProd").checked
    });
    form.reset();
    await loadEnvironments();
    await loadSelectedFlag();
  });
}
