import axios from "axios";

// One configured axios instance for the whole app.
export const api = axios.create({
  baseURL: "http://localhost:8080/api",
});

// Interceptor: before every request, attach the saved JWT (if we have one).
// This means individual API calls never have to think about auth headers.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export async function getHealth() {
  const res = await api.get("/health");
  return res.data;
}
