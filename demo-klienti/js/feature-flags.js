// Lidhja me Feature Flag Service (REST API)

// Gjendja e fundit e cdo flag-u, p.sh. { "dark-mode": true }
const features = {};

function isOn(flagKey) {
  return features[flagKey] === true;
}

// ---------- Kerkesat REST ----------

// Ben nje kerkese GET dhe e shenon ne listen "calls", qe te shfaqet ne panel.
// Kthen null nese pergjigjja nuk eshte e suksesshme.
async function getJson(path, calls) {
  const response = await fetch(FFS_URL + path);
  calls.push(`GET ${path} → ${response.status}`);
  return response.ok ? response.json() : null;
}

async function fetchFlagInfo(flagKey) {
  const info = { calls: [], state: "-", config: "-", reason: "-", on: false };

  const flag = await getJson(`/flags/${flagKey}`, info.calls);
  if (!flag) {
    info.state = "nuk ekziston";
    return info;
  }
  info.state = flag.state;

  const config = await getJson(`/flags/${flagKey}/configurations/${ENVIRONMENT}`, info.calls);
  if (!config) {
    info.config = "pa konfigurim";
    return info;
  }
  info.config = `enabled=${config.enabled}, variacioni=${config.defaultVariationKey}`;

  // Vendimin per kete perdorues e jep moduli Targeting & Evaluation (rregullat, segmentet, rollout-i)
  const query = new URLSearchParams({ flagKey, environment: ENVIRONMENT, ...CURRENT_USER });
  const result = await getJson(`/api/evaluate?${query}`, info.calls);
  if (!result) return info;
  info.reason = result.reason;

  // FLAG_OFF dhe ERROR kthejne default-in, por funksioni mbetet i fikur (kill switch)
  info.on = result.variationKey === "on" && result.reason !== "FLAG_OFF" && result.reason !== "ERROR";
  return info;
}

// Nese sherbimi nuk pergjigjet, funksioni konsiderohet i fikur
async function fetchFlagInfoSafely(flagKey) {
  try {
    return await fetchFlagInfo(flagKey);
  } catch (error) {
    return { calls: ["Feature Flag Service nuk pergjigjet"], state: "-", config: "-", on: false };
  }
}

// ---------- Pyetja e perseritur ----------

async function pollFeatureFlags() {
  const rows = [];
  let changed = false;

  for (const feature of FEATURES) {
    const info = await fetchFlagInfoSafely(feature.flag);
    if (updateFeature(feature, info.on)) changed = true;
    rows.push(renderFlagRow(feature, info));
  }

  $("ffsBody").innerHTML = rows.join("");
  $("lastCall").textContent = "Pyetja e fundit: " + new Date().toLocaleTimeString();

  applyFeatures();
  if (changed) render();
}

// Ruan gjendjen e re dhe kthen true nese ajo ka ndryshuar
function updateFeature({ flag, name }, on) {
  const previous = features[flag];
  if (previous === on) return false;

  features[flag] = on;

  // Heren e pare nuk ka gjendje te meparshme, prandaj nuk shfaqet mesazh
  if (previous !== undefined) {
    toast(`Feature Flag Service: "${name}" u ${on ? "NDEZ" : "FIK"}`, true);
  }
  return true;
}

// "new-inbox" zbatohet te render(), dy flag-at e tjere ketu
function applyFeatures() {
  document.body.classList.toggle("dark", isOn("dark-mode"));
  $("banner").style.display = isOn("promo-banner") ? "block" : "none";
}

// ---------- Paneli i prezantimit ----------

function renderFlagRow({ flag, name }, info) {
  return `
    <tr>
      <td>${name}<br><span class="dim">${flag}</span></td>
      <td class="dim">${info.calls.join("<br>")}</td>
      <td>${info.state}</td>
      <td class="dim">${info.config}</td>
      <td class="${info.on ? "on" : "off"}">${info.on ? "ON" : "OFF"}<br><span class="dim">${info.reason}</span></td>
    </tr>`;
}

function toggleFfsPanel() {
  const panel = $("ffs");
  panel.style.display = panel.style.display === "block" ? "none" : "block";
}
