// Nisja e panelit: lidhja e formulareve me veprimet dhe ngarkimi i pare i te dhenave

onSubmit("createFlagForm", createFlag);
onSubmit("variationForm", addVariation);
onSubmit("envForm", createEnvironment);

$("saveConfig").onclick = saveConfiguration;
$("envSelect").onchange = () => run(loadSelectedFlag);

async function refresh() {
  await loadFlags();
  await loadSelectedFlag();
}

run(async () => {
  await loadEnvironments();
  await refresh();
});
