import { createContext, useContext, useEffect, useState } from "react";
import { fetchWorkspaces, createWorkspace, addMember } from "../api/workspaces";

const WorkspaceCtx = createContext();
export const useWorkspace = () => useContext(WorkspaceCtx);

export default function WorkspaceProvider({ children }) {
  const [workspaces, setWorkspaces] = useState([]);
  const [activeId, setActiveId] = useState(
    () => localStorage.getItem("activeWorkspaceId") || ""
  );
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(""); // thêm để hiển thị nếu cần

  const hasToken = () => !!localStorage.getItem("token");

  const load = async () => {
    if (!hasToken()) {
      // chưa đăng nhập -> không gọi API để tránh 401
      setWorkspaces([]);
      return;
    }
    setLoading(true);
    setError("");
    try {
      const { data } = await fetchWorkspaces();
      setWorkspaces(data || []);
      if (!activeId && data?.length) {
        setActiveId(String(data[0].id));
        localStorage.setItem("activeWorkspaceId", String(data[0].id));
      }
    } catch (e) {
      // nếu 401 -> có thể token hết hạn -> điều hướng về /auth
      const msg = e?.response?.data?.message || e.message;
      setError(msg);
      if (e?.response?.status === 401) {
        // tuỳ bạn: window.location.href = "/auth";
        console.warn("401 from /api/workspaces – cần đăng nhập lại");
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); /* gọi 1 lần khi mount */ }, []);
  useEffect(() => {
    if (activeId) localStorage.setItem("activeWorkspaceId", String(activeId));
  }, [activeId]);

  const createWs = async (name) => {
    const safeName = (name || "My Space").trim();
    const { data } = await createWorkspace(safeName);
    // server trả workspace vừa tạo -> đặt làm active
    await load();
    if (data?.id) setActiveId(String(data.id));
  };

  const invite = async (email, role = "VIEWER") => {
    if (!activeId) throw new Error("Chưa chọn workspace");
    await addMember(activeId, email, role);
  };

  const value = {
    workspaces,
    activeId,
    setActiveId,
    loading,
    error,
    reload: load,
    createWs,
    invite,
  };
  return <WorkspaceCtx.Provider value={value}>{children}</WorkspaceCtx.Provider>;
}
