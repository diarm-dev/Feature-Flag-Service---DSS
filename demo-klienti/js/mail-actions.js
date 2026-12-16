// Veprimet e perdoruesit: cdo veprim ndryshon te dhenat dhe pastaj rifreskon pamjen

// ---------- Navigimi ----------

function openFolder(folder) {
  ui.folder = folder;
  closeMail();
}

function setTab(tab) {
  ui.tab = tab;
  render();
}

function searchMails(query) {
  ui.query = query;
  closeMail();
}

function openMail(id) {
  ui.selectedId = id;
  findMail(id).read = true;
  render();
}

function closeMail() {
  ui.selectedId = null;
  render();
}

// ---------- Ndryshimi i email-eve ----------

function markUnread(id) {
  findMail(id).read = false;
  closeMail();
  toast("U shenjua si i palexuar");
}

function deleteMail(id) {
  findMail(id).folder = "trash";
  closeMail();
  toast("Email-i u zhvendos te Te fshirat");
}

function restoreMail(id) {
  const mail = findMail(id);
  mail.folder = mail.from === "Une" ? "sent" : "inbox";
  closeMail();
  toast("Email-i u riktheu");
}

function deleteForever(id) {
  mails = mails.filter(mail => mail.id !== id);
  closeMail();
  toast("Email-i u fshi pergjithmone");
}
