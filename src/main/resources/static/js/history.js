// Historiku i ndryshimeve dhe rollback (moduli Audit & History)

async function loadHistory() {
  const environment = encodeURIComponent(currentEnvironment());
  const entries = await api("GET", `/flags/${selectedFlag}/history?environment=${environment}`);

  // Ndryshimi me i ri shfaqet i pari
  $("historyBody").innerHTML = entries.slice().reverse().map(renderHistoryRow).join("")
    || emptyRow(5, "Nuk ka histori ne kete ambient.");
}

function renderHistoryRow({ version, action, actor, newValue }) {
  return `
    <tr>
      <td>${version}</td>
      <td>${action}</td>
      <td>${actor || "-"}</td>
      <td class="muted">${newValue || "-"}</td>
      <td><button class="small" onclick="rollback(${version})">Rollback</button></td>
    </tr>`;
}

function rollback(version) {
  run(async () => {
    await api("POST", `/flags/${selectedFlag}/rollback`, {
      environment: currentEnvironment(),
      toVersion: version
    });
    toast(`Rollback ne versionin ${version} u krye`);
    await loadSelectedFlag();
  });
}
