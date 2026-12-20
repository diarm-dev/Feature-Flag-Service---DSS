// Te dhenat e demos per aplikacionin UBT Mail
//
// Krijon ambientin "prod", 3 flag-e me variacionet on/off dhe 2 segmente.
// Ne fund flag-et mbeten DISABLED, pra ne UBT Mail te gjitha funksionet jane te fikura.
// Gjate prezantimit: Activate = ndiz funksionin e ri, Disable = kill switch.

const DEMO_ENVIRONMENT = { key: "prod", name: "Production", production: true };

// Segmentet per demon e targetimit (moduli Targeting & Evaluation)
const DEMO_SEGMENTS = [
  { key: "kosova",    name: "Perdoruesit nga Kosova", attribute: "country", operator: "IN", values: ["XK"] },
  { key: "testuesit", name: "Testuesit",              attribute: "role",    operator: "IN", values: ["tester"] }
];

const DEMO_FLAGS = [
  { key: "dark-mode",    name: "Dark mode",     description: "Tema e erret ne UBT Mail" },
  { key: "new-inbox",    name: "Inbox-i i ri",  description: "Dizajni i ri i inbox-it" },
  { key: "promo-banner", name: "Njoftimi lart", description: "Banner me njoftim per studentet" }
];

async function setupDemo() {
  await apiIgnoringErrors("POST", "/environments", DEMO_ENVIRONMENT);
  for (const flag of DEMO_FLAGS) {
    await createDemoFlag(flag);
  }
  for (const segment of DEMO_SEGMENTS) {
    await apiIgnoringErrors("POST", "/segments", segment);
  }
  await loadSegments();

  await loadEnvironments();
  $("envSelect").value = DEMO_ENVIRONMENT.key;
  await refresh();
  toast("Te dhenat e demos u krijuan");
}

async function createDemoFlag(flag) {
  const url = `/flags/${flag.key}`;

  await apiIgnoringErrors("POST", "/flags", flag);
  await apiIgnoringErrors("POST", `${url}/variations`, { key: "on", value: "true" });
  await apiIgnoringErrors("POST", `${url}/variations`, { key: "off", value: "false" });
  await apiIgnoringErrors("POST", `${url}/activate`);
  await apiIgnoringErrors("PUT", `${url}/configurations/${DEMO_ENVIRONMENT.key}`,
    { enabled: true, defaultVariationKey: "on" });
  await apiIgnoringErrors("POST", `${url}/disable`);
}

// Nese e dhena ekziston tashme, serveri kthen gabim dhe ne vazhdojme
async function apiIgnoringErrors(method, url, body) {
  try {
    await api(method, url, body);
  } catch (error) {
    // gabimi shihet te karta "Thirrjet REST"
  }
}
