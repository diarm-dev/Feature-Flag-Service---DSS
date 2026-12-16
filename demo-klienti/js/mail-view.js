// Pamja e UBT Mail: kthen te dhenat ne HTML. Ketu nuk ndryshohet asnje e dhene.

const AVATAR_COLORS = ["#2f6fed", "#1f9d55", "#d97706", "#8b5cf6", "#d64545", "#0891b2"];
const NO_MAILS = `<div class="empty">Nuk ka email ketu.</div>`;

function render() {
  $("folders").innerHTML = FOLDERS.map(renderFolder).join("");

  // Ketu Feature Flag Service vendos cilin version te inbox-it e sheh perdoruesi
  $("main").innerHTML = isOn("new-inbox") ? renderNewInbox() : renderOldInbox();
}

function renderFolder({ key, label }) {
  const active = ui.folder === key ? "active" : "";
  return `
    <div class="folder ${active}" onclick="openFolder('${key}')">
      <span>${label}</span>
      <span>${countUnread(key) || ""}</span>
    </div>`;
}

// ---------- Inbox-i i vjeter: tabele, email-i hapet ne vend te listes ----------

function renderOldInbox() {
  const selected = findMail(ui.selectedId);
  if (selected) return renderOldReader(selected);

  const list = visibleMails();
  if (!list.length) return NO_MAILS;

  return `
    <div class="old">
      <table>
        <tr>
          <th>${ui.folder === "sent" ? "Per" : "Nga"}</th>
          <th>Tema</th>
          <th>Ora</th>
        </tr>
        ${list.map(renderOldRow).join("")}
      </table>
    </div>`;
}

function renderOldRow(mail) {
  return `
    <tr class="row ${mail.read ? "" : "unread"}" onclick="openMail(${mail.id})">
      <td>${contactOf(mail)}</td>
      <td>${mail.subject}</td>
      <td>${mail.time}</td>
    </tr>`;
}

function renderOldReader(mail) {
  return `
    <div class="old">
      <div class="reader">
        <button onclick="closeMail()">← Kthehu</button>${renderActions(mail)}
        <h3>${mail.subject}</h3>
        <div>${contactLine(mail)} — ${mail.time}</div>
        <hr>
        <p>${mail.body}</p>
      </div>
    </div>`;
}

// ---------- Inbox-i i ri: kategori, karta dhe email-i hapet ne te djathte ----------

function renderNewInbox() {
  const list = visibleMails();
  const selected = findMail(ui.selectedId);

  return `
    <div class="new">
      <div class="tabs">${TABS.map(renderTab).join("")}</div>
      <div class="split">
        <div>${list.length ? list.map(renderCard).join("") : NO_MAILS}</div>
        <div class="pane">${renderPane(selected)}</div>
      </div>
    </div>`;
}

function renderTab(tab) {
  const selected = ui.tab === tab ? "selected" : "";
  return `<div class="tab ${selected}" onclick="setTab('${tab}')">${tab}</div>`;
}

function renderCard(mail) {
  const unread = mail.read ? "" : "unread";
  const selected = mail.id === ui.selectedId ? "selected" : "";
  const color = AVATAR_COLORS[mail.id % AVATAR_COLORS.length];
  const contact = contactOf(mail);

  return `
    <div class="card ${unread} ${selected}" onclick="openMail(${mail.id})">
      <div class="pic" style="background:${color}">${contact[0].toUpperCase()}</div>
      <div>
        <div class="who">${contact}</div>
        <div class="subject">${mail.subject}</div>
      </div>
      <div class="tag">${mail.tag}</div>
    </div>`;
}

function renderPane(mail) {
  if (!mail) return `<div class="empty">Zgjidh nje email per ta lexuar.</div>`;

  return `
    <h2>${mail.subject}</h2>
    <div class="meta">${contactLine(mail)} · ${mail.time} · ${mail.tag}</div>
    <div class="actions">${renderActions(mail, "act")}</div>
    <p>${mail.body}</p>`;
}

// ---------- Pjeset e perbashketa ----------

// Te email-et e derguara shfaqet marresi, te tjerat derguesi
function contactOf(mail) {
  return mail.folder === "sent" ? mail.to : mail.from;
}

function contactLine(mail) {
  return (mail.folder === "sent" ? "Per: " : "Nga: ") + contactOf(mail);
}

// Butonat e nje email-i. Inbox-i i vjeter i perdor pa klase CSS.
function renderActions(mail, cssClass = "") {
  const dangerClass = cssClass && `${cssClass} danger`;

  if (mail.folder === "trash") {
    return `<button class="${cssClass}" onclick="restoreMail(${mail.id})">↩ Riktheje</button>
      <button class="${dangerClass}" onclick="deleteForever(${mail.id})">Fshi pergjithmone</button>`;
  }

  const reply = `<button class="${cssClass}" onclick="replyMail(${mail.id})">↪ Pergjigju</button>`;

  return `${mail.folder === "inbox" ? reply : ""}
    <button class="${cssClass}" onclick="markUnread(${mail.id})">Shenjo si te palexuar</button>
    <button class="${dangerClass}" onclick="deleteMail(${mail.id})">🗑 Fshi</button>`;
}
