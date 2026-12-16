// Nisja e aplikacionit

$("ffsUrl").textContent = FFS_URL;
$("search").oninput = event => searchMails(event.target.value);

render();
pollFeatureFlags();
setInterval(pollFeatureFlags, POLL_INTERVAL_MS);
