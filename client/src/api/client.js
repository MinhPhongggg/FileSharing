// src/api/client.js
import axios from "axios";

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";
export const api = axios.create({ baseURL: API_BASE });

// Gắn Bearer token tự động
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// (tuỳ chọn) log 401 để dễ debug
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err?.response?.status === 401) {
      console.warn("401 from", err.config?.url, "- missing/invalid token?");
    }
    throw err;
  }
);
