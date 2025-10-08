// src/api/workspaces.js
import { api } from "./client";

export const fetchWorkspaces = () => api.get("/api/workspaces");

export const createWorkspace = (name) =>
  api.post("/api/workspaces", { name });

export const addMember = (workspaceId, email, role = "VIEWER") =>
  api.post(`/api/workspaces/${workspaceId}/members`, { email, role });
