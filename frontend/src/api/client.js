// Central place for talking to the backend API.
// Keeping the base URL here (not scattered in components) means we change it in
// ONE place when we deploy. Later we'll add auth headers here too.
export const API_BASE = "http://localhost:8080/api";

export async function getHealth() {
  const res = await fetch(`${API_BASE}/health`);
  if (!res.ok) {
    throw new Error(`Health check failed: ${res.status}`);
  }
  return res.json();
}
