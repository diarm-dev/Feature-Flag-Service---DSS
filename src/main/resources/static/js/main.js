// Nisja e panelit: lidhja e formulareve me veprimet dhe ngarkimi i pare i te dhenave

onSubmit("createFlagForm", createFlag);
onSubmit("variationForm", addVariation);
onSubmit("envForm", createEnvironment);
onSubmit("ruleForm", addRule);
onSubmit("segmentForm", createSegment);
onSubmit("evalForm", evaluateFlag);

$("saveConfig").onclick = saveConfiguration;
$("envSelect").onchange = () => run(loadSelectedFlag);
$("rType").onchange = updateRuleForm;
$("rolloutBtn").onclick = changeRollout;
updateRuleForm();

async function refresh() {
  await loadFlags();
  await loadSelectedFlag();
}

run(async () => {
  await loadEnvironments();
  await loadSegments();
  await refresh();
});
