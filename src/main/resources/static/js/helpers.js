// Ndihmesit qe perdoren nga te gjithe skedaret e tjere

const TOAST_DURATION_MS = 3500;
let toastTimer;

function $(id) {
  return document.getElementById(id);
}

// Shfaq nje mesazh te shkurter ne fund te faqes
function toast(message) {
  const box = $("toast");
  box.textContent = message;
  box.style.display = "block";

  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { box.style.display = "none"; }, TOAST_DURATION_MS);
}

// Kryen nje veprim dhe, nese deshton, ia shfaq gabimin perdoruesit
async function run(action) {
  try {
    await action();
  } catch (error) {
    toast(error.message);
  }
}

// Lidh nje formular me veprimin e tij, pa e rifreskuar faqen
function onSubmit(formId, action) {
  $(formId).onsubmit = event => {
    event.preventDefault();
    action(event.target);
  };
}

// Rreshti qe shfaqet kur nje tabele eshte bosh
function emptyRow(columns, message) {
  return `<tr><td colspan="${columns}" class="muted">${message}</td></tr>`;
}
