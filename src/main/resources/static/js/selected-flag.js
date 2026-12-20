// Flag-u i zgjedhur: variacionet dhe konfigurimi ne ambientin e zgjedhur

async function loadSelectedFlag() {
  $("selName").textContent = selectedFlag || "asnje";
  if (!selectedFlag) return;

  const flag = await api("GET", `/flags/${selectedFlag}`);
  $("cDefault").innerHTML = flag.variations.map(renderVariationOption).join("");
  $("rVariation").innerHTML = $("cDefault").innerHTML;

  if (!currentEnvironment()) {
    $("cInfo").textContent = "Shto se pari nje ambient.";
    return;
  }

  await loadConfiguration();
  await loadHistory();
  await loadRules();
}

function renderVariationOption({ key }) {
  return `<option value="${key}">${key}</option>`;
}

// Kthen gabim 404 kur flag-u ende nuk eshte konfiguruar ne kete ambient
async function loadConfiguration() {
  try {
    const config = await api("GET", configurationUrl());
    $("cEnabled").checked = config.enabled;
    if (config.defaultVariationKey) $("cDefault").value = config.defaultVariationKey;
    $("cInfo").textContent = `Versioni ${config.version}, ndryshuar me ${formatDate(config.updatedAt)}`;
  } catch (error) {
    $("cEnabled").checked = false;
    $("cInfo").textContent = "Ende pa konfigurim ne kete ambient.";
  }
}

function configurationUrl() {
  return `/flags/${selectedFlag}/configurations/${currentEnvironment()}`;
}

// "2026-12-15T20:36:00.123" -> "2026-12-15 20:36:00"
function formatDate(date) {
  return date ? date.replace("T", " ").slice(0, 19) : "-";
}

function addVariation(form) {
  if (!selectedFlag) return toast("Zgjidh nje flag ne tabele");

  run(async () => {
    await api("POST", `/flags/${selectedFlag}/variations`, {
      key: $("vKey").value,
      value: $("vValue").value
    });
    form.reset();
    await refresh();
  });
}

function saveConfiguration() {
  if (!selectedFlag) return toast("Zgjidh nje flag ne tabele");
  if (!currentEnvironment()) return toast("Shto se pari nje ambient");

  run(async () => {
    await api("PUT", configurationUrl(), {
      enabled: $("cEnabled").checked,
      defaultVariationKey: $("cDefault").value
    });
    toast("Konfigurimi u ruajt");
    await loadSelectedFlag();
  });
}
