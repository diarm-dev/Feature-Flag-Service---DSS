// Shkrimi, pergjigjja dhe dergimi i email-eve

function openCompose() {
  $("composeBox").style.display = "block";
  $("cTo").focus();
}

function closeCompose() {
  $("composeBox").style.display = "none";
  $("cTo").value = "";
  $("cSubject").value = "";
  $("cBody").value = "";
}

function replyMail(id) {
  const mail = findMail(id);
  openCompose();
  $("cTo").value = mail.from;
  $("cSubject").value = "Re: " + mail.subject;
  $("cBody").focus();
}

function sendMail() {
  const to = $("cTo").value.trim();
  const subject = $("cSubject").value.trim();
  const body = $("cBody").value.trim();

  if (!to || !subject) {
    toast("Ploteso marresin dhe temen");
    return;
  }

  mails.push({
    id: nextId++,
    folder: "sent",
    from: "Une",
    to,
    subject,
    body,
    tag: "Projekti",
    time: new Date().toLocaleTimeString().slice(0, 5),
    read: true
  });

  closeCompose();
  render();
  toast("Email-i u dergua");
}
