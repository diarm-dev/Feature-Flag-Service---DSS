// Te dhenat e UBT Mail: email-et ruhen vetem ne memorien e shfletuesit

const ALL_TAB = "Te gjitha";
const TABS = [ALL_TAB, "Universiteti", "Projekti", "Njoftim"];

const FOLDERS = [
  { key: "inbox", label: "Inbox" },
  { key: "sent",  label: "Te derguarat" },
  { key: "trash", label: "Te fshirat" }
];

// Cfare po shikon perdoruesi tani
const ui = {
  folder: "inbox",
  selectedId: null,
  tab: ALL_TAB,
  query: ""
};

let nextId = 7;

let mails = [
  {
    id: 1,
    folder: "inbox",
    from: "Prof. Greta Ahma",
    subject: "Afati per dorezimin e projektit",
    tag: "Universiteti",
    time: "09:12",
    read: false,
    body: "Pershendetje,\n\nJu kujtoj qe projekti Feature Flag Service duhet te dorezohet deri me 20 janar.\nPrezantimi behet ne oren e ushtrimeve.\n\nGreta Ahma"
  },
  {
    id: 2,
    folder: "inbox",
    from: "Rinor Kabashi",
    subject: "Controller-i i evaluimit",
    tag: "Projekti",
    time: "10:40",
    read: false,
    body: "Hej Diar,\n\nE shtova EvaluationService dhe RuleService. Controller-in e kryej sonte.\n\nRinor"
  },
  {
    id: 3,
    folder: "inbox",
    from: "Amin Bislimaj",
    subject: "Testet e Audit kalojne",
    tag: "Projekti",
    time: "11:05",
    read: true,
    body: "Te gjitha testet e AuditService dhe AuditListener kalojne.\nRollback funksionon edhe nga paneli."
  },
  {
    id: 4,
    folder: "inbox",
    from: "UBT Studenti",
    subject: "Orari i provimeve per janar",
    tag: "Njoftim",
    time: "Dje",
    read: true,
    body: "Orari i provimeve per afatin e janarit eshte publikuar ne platformen UBT Studenti."
  },
  {
    id: 5,
    folder: "inbox",
    from: "Biblioteka UBT",
    subject: "Libri juaj duhet kthyer",
    tag: "Njoftim",
    time: "Dje",
    read: false,
    body: "Libri \"Software Architecture in Practice\" duhet kthyer deri te premten."
  },
  {
    id: 6,
    folder: "sent",
    from: "Une",
    to: "amin@ubt-uni.net",
    subject: "Takimi per projektin",
    tag: "Projekti",
    time: "E hene",
    read: true,
    body: "Takohemi te enjten ne 14:00 per te provuar demon."
  }
];

function findMail(id) {
  return mails.find(mail => mail.id === id);
}

function countUnread(folder) {
  return mails.filter(mail => mail.folder === folder && !mail.read).length;
}

// Email-et e dosjes se hapur, te filtruara sipas kerkimit dhe kategorise
function visibleMails() {
  const query = ui.query.toLowerCase();

  return mails.filter(mail => {
    const text = (mail.from + mail.subject + mail.body).toLowerCase();
    const inFolder = mail.folder === ui.folder;
    const matchesQuery = text.includes(query);
    // Kategorite ekzistojne vetem ne inbox-in e ri
    const matchesTab = !isOn("new-inbox") || ui.tab === ALL_TAB || mail.tag === ui.tab;

    return inFolder && matchesQuery && matchesTab;
  });
}
