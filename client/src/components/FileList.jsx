import { useEffect, useState } from "react";
import { api } from "../api/client.js";
import { useWorkspace } from "../context/WorkspaceContext.jsx";

export default function FileList() {
  const { activeId } = useWorkspace();
  const [items, setItems] = useState([]);
  const [err, setErr] = useState("");

  const load = async () => {
    if (!activeId) { setItems([]); return; }
    try {
      const { data } = await api.get("/api/files", { params: { workspaceId: activeId } });
      setItems(data);
    } catch (e) { setErr(e?.response?.data?.message || e.message); }
  };

  useEffect(() => { load(); }, [activeId]);

  const handleDelete = async (id) => { await api.delete(`/api/files/${id}`); load(); };
  const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

  return (
    <div className="card">
      <h3>Danh sách tệp {activeId ? `(WS #${activeId})` : ""}</h3>
      {!activeId && <div>Hãy chọn workspace bên trên.</div>}
      {err && <div style={{color:'crimson'}}>{err}</div>}
      <ul>
        {items.map(f => (
          <li key={f.id} style={{display:'flex',gap:8,alignItems:'center'}}>
            <span>{f.originalName} ({(f.sizeBytes/1024).toFixed(1)} KB)</span>
            <a href={`${API_BASE}/api/files/${f.id}`}>Tải</a>
            <button onClick={() => handleDelete(f.id)}>Xóa</button>
          </li>
        ))}
      </ul>
    </div>
  );
}
