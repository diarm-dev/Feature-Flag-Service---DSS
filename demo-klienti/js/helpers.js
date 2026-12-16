// Ndihmesit qe perdoren nga te gjithe skedaret e tjere

const TOAST_DURATION_MS = 3000;
let toastTimer;

function $(id) {
  return document.getElementById(id);
}

// Shfaq nje mesazh te shkurter lart. Mesazhet nga Feature Flag Service jane te gjelbra.
function toast(message, fromFfs = false) {
  const box = $("toast");
  box.textContent = message;
  box.className = fromFfs ? "ffs-msg" : "";
  box.style.display = "block";

  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { box.style.display = "none"; }, TOAST_DURATION_MS);
}
