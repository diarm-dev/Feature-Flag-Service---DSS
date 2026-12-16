// Komunikimi me REST API-n e Feature Flag Service

// Dergon nje kerkese dhe kthen pergjigjen JSON. Hedh gabim nese kerkesa deshton.
async function api(method, url, body) {
  const response = await fetch(url, {
    method,
    headers: buildHeaders(method),
    body: body ? JSON.stringify(body) : undefined
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  logRequest(method, url, response);
  if (!response.ok) throw new Error(errorMessage(response.status, data));
  return data;
}

// Leximi (GET) eshte i hapur; cdo ndryshim kerkon kredencialet e administratorit
function buildHeaders(method) {
  const headers = { "Content-Type": "application/json" };
  if (method !== "GET") {
    headers["Authorization"] = "Basic " + btoa($("user").value + ":" + $("pass").value);
  }
  return headers;
}

function errorMessage(status, data) {
  if (status === 401) return "Kredencialet jane gabim";
  return (data && data.message) || "Gabim " + status;
}

// Shton kerkesen ne krye te kartes "Thirrjet REST"
function logRequest(method, url, { status, ok }) {
  const line = document.createElement("div");
  line.innerHTML = `<span class="${ok ? "ok" : "err"}">${status}</span> ${method} ${url}`;
  $("log").prepend(line);
}