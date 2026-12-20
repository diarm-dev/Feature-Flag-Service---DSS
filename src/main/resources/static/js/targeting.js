// Rregullat, rollout-i, segmentet dhe vleresimi (moduli Targeting & Evaluation)

// Shpjegimi i arsyes qe kthen GET /api/evaluate
const REASON_TEXT = {
  RULE_MATCH: "U perputh nje rregull targetimi; variacioni vjen nga rregulla.",
  DEFAULT: "Asnje rregull aktive nuk u perputh; kthehet variacioni default i konfigurimit.",
  FLAG_OFF: "Flag-u nuk eshte ACTIVE ose eshte i fikur ne kete ambient; kthehet variacioni default.",
  ERROR: "Flag-u ose konfigurimi nuk u gjet; aplikacioni klient vazhdon me default-in."
};

function rulesUrl() {
  return `/flags/${selectedFlag}/environments/${currentEnvironment()}/rules`;
}

// ---------- Rregullat ----------

async function loadRules() {
  const rules = await api("GET", rulesUrl());
  $("rulesBody").innerHTML = rules.map(renderRuleRow).join("")
    || emptyRow(6, "Nuk ka rregulla ne kete ambient. Pa rregulla kthehet variacioni default.");
}

function renderRuleRow({ id, type, priority, active, variationKey, percentage, segmentKey }) {
  const condition = type === "PERCENTAGE"
    ? `${percentage}% e perdoruesve`
    : `perdoruesit e segmentit <b>${segmentKey}</b>`;
  const button = active
    ? `<button class="small orange" onclick="changeRuleState(${id}, 'deactivate')">Caktivizo</button>`
    : `<button class="small green" onclick="changeRuleState(${id}, 'activate')">Aktivizo</button>`;

  return `
    <tr>
      <td>${priority}</td>
      <td>${type}</td>
      <td>${condition}</td>
      <td>${variationKey}</td>
      <td><span class="badge ${active ? "ACTIVE" : "DISABLED"}">${active ? "AKTIVE" : "JOAKTIVE"}</span></td>
      <td>${button}</td>
    </tr>`;
}

// Fusha e perqindjes ose e segmentit, sipas llojit te rregulles (Strategy)
function updateRuleForm() {
  const percentage = $("rType").value === "PERCENTAGE";
  $("rPercentage").style.display = percentage ? "" : "none";
  $("rSegment").style.display = percentage ? "none" : "";
}

function requireFlagAndEnvironment() {
  if (!selectedFlag) { toast("Zgjidh nje flag ne tabele"); return false; }
  if (!currentEnvironment()) { toast("Shto se pari nje ambient"); return false; }
  return true;
}

function addRule() {
  if (!requireFlagAndEnvironment()) return;

  const body = {
    type: $("rType").value,
    priority: Number($("rPriority").value),
    variationKey: $("rVariation").value
  };
  if (body.type === "PERCENTAGE") body.percentage = Number($("rPercentage").value);
  else body.segmentKey = $("rSegment").value;

  run(async () => {
    await api("POST", rulesUrl(), body);
    toast("Rregulla u shtua");
    await loadSelectedFlag();
  });
}

function changeRollout() {
  if (!requireFlagAndEnvironment()) return;

  run(async () => {
    const rule = await api("PUT", `/flags/${selectedFlag}/environments/${currentEnvironment()}/rollout`, {
      percentage: Number($("rolloutPercentage").value)
    });
    toast(`Rollout-i u ndryshua ne ${rule.percentage}%`);
    await loadSelectedFlag();
  });
}

// operation: "activate" ose "deactivate"
function changeRuleState(id, operation) {
  run(async () => {
    await api("POST", `/rules/${id}/${operation}`);
    toast(`Rregulla ${id}: ${operation} u krye`);
    await loadSelectedFlag();
  });
}

// ---------- Segmentet ----------

async function loadSegments() {
  const segments = await api("GET", "/segments");
  $("segmentsBody").innerHTML = segments.map(renderSegmentRow).join("")
    || emptyRow(3, "Nuk ka segmente. Krijo nje me poshte.");
  $("rSegment").innerHTML = segments.map(({ key }) => `<option value="${key}">${key}</option>`).join("");
}

function renderSegmentRow({ key, name, attribute, operator, values }) {
  return `
    <tr>
      <td><b>${key}</b></td>
      <td>${name}</td>
      <td>${attribute} ${operator} ${values.join(", ")}</td>
    </tr>`;
}

function createSegment(form) {
  run(async () => {
    await api("POST", "/segments", {
      key: $("sKey").value,
      name: $("sName").value,
      attribute: $("sAttribute").value,
      operator: $("sOperator").value,
      values: $("sValues").value.split(",").map(value => value.trim()).filter(Boolean)
    });
    form.reset();
    toast("Segmenti u krijua");
    await loadSegments();
  });
}

// ---------- Vleresimi (si e pyet nje aplikacion klient) ----------

function evaluateFlag() {
  if (!requireFlagAndEnvironment()) return;

  const params = new URLSearchParams({
    flagKey: selectedFlag,
    environment: currentEnvironment(),
    userId: $("evUser").value
  });
  if ($("evCountry").value) params.set("country", $("evCountry").value);
  if ($("evRole").value) params.set("role", $("evRole").value);

  run(async () => {
    const result = await api("GET", `/api/evaluate?${params}`);
    $("evResult").innerHTML = renderEvaluation(result);
  });
}

function renderEvaluation({ variationKey, value, reason }) {
  return `
    <span class="badge ${reason}">${reason}</span>
    variacioni <b>${variationKey || "-"}</b>, vlera <b>${value || "-"}</b>
    <p class="muted">${REASON_TEXT[reason] || ""}</p>`;
}
