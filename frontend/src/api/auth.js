import { api } from "./client";

// --- Token storage helpers (the token lives in the browser's localStorage) ---
export function saveToken(token) {
  localStorage.setItem("token", token);
}

export function clearToken() {
  localStorage.removeItem("token");
}

export function isLoggedIn() {
  return Boolean(localStorage.getItem("token"));
}

// --- API calls ---
export async function register(name, email, password) {
  const res = await api.post("/auth/register", { name, email, password });
  saveToken(res.data.token);
  return res.data;
}

export async function login(email, password) {
  const res = await api.post("/auth/login", { email, password });
  saveToken(res.data.token);
  return res.data;
}

export async function getMe() {
  const res = await api.get("/me");
  return res.data;
}
