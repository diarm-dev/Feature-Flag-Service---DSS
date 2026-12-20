// Konfigurimi: adresa e Feature Flag Service dhe flag-at qe perdor UBT Mail

const FFS_URL = "http://localhost:8080";
const ENVIRONMENT = "prod";
const POLL_INTERVAL_MS = 2000;

// Perdoruesi i kycur ne UBT Mail; me keto te dhena vleresohen rregullat e targetimit
const CURRENT_USER = { userId: "diar@ubt-uni.net", country: "XK", role: "student" };

const FEATURES = [
  { flag: "new-inbox",    name: "Inbox-i i ri" },
  { flag: "dark-mode",    name: "Dark mode" },
  { flag: "promo-banner", name: "Njoftimi lart" }
];
