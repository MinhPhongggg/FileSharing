import { useState } from "react";
import { useWorkspace } from "../context/WorkspaceContext";

export default function WorkspaceBar() {
  const { workspaces, activeId, setActiveId, createWs, invite, loading } = useWorkspace();
  const [name, setName] = useState("");
  const [inviteEmail, setInviteEmail] = useState("");
  const [role, setRole] = useState("VIEWER");

  // --- trạng thái thông báo ---
  const [success, setSuccess] = useState("");
  const [error, setError] = useState("");
  const showSuccess = (msg) => { setSuccess(msg); setTimeout(() => setSuccess(""), 2000); };
  const showError = (msg) => { setError(msg); setTimeout(() => setError(""), 3500); };

  const handleCreate = async () => {
    try {
      if (!name.trim()) return;
      await createWs(name.trim());
      setName("");
      showSuccess("Đã tạo workspace!");
    } catch (e) {
      showError(e?.response?.data?.message || e.message);
    }
  };

  const handleInvite = async () => {
    if (!activeId) return showError("Chưa chọn workspace");
    if (!inviteEmail.trim()) return showError("Nhập email cần mời");
    try {
      await invite(inviteEmail.trim(), role);
      setInviteEmail("");
      showSuccess("Đã thêm thành viên vào workspace ✅");
    } catch (e) {
      showError(e?.response?.data?.message || e.message);
    }
  };

  return (
    <div className="card" style={{display:'grid', gap:10}}>
      <div style={{display:'flex', gap:8, alignItems:'center', flexWrap:'wrap'}}>
        <strong>Workspace:</strong>
        <select value={activeId || ""} onChange={e => setActiveId(e.target.value)} style={{minWidth:220}}>
          <option value="" disabled>-- Chọn workspace --</option>
          {workspaces.map(ws => (
            <option key={ws.id} value={String(ws.id)}>{ws.name} (#{ws.id})</option>
          ))}
        </select>
        {loading && <span>Đang tải…</span>}
      </div>

      <div style={{display:'flex', gap:8, flexWrap:'wrap'}}>
        <input
          placeholder="Tên workspace mới"
          value={name}
          onChange={e=>setName(e.target.value)}
        />
        <button type="button" onClick={handleCreate}>+ Tạo workspace</button>
      </div>

      <div style={{display:'flex', gap:8, flexWrap:'wrap', alignItems:'center'}}>
        <input
          placeholder="Mời qua email"
          value={inviteEmail}
          onChange={e=>setInviteEmail(e.target.value)}
        />
        <select value={role} onChange={e=>setRole(e.target.value)}>
          <option value="VIEWER">VIEWER</option>
          <option value="EDITOR">EDITOR</option>
        </select>
        <button type="button" disabled={!activeId} onClick={handleInvite}>
          Thêm vào workspace đang chọn
        </button>
      </div>

      {/* khu vực thông báo */}
      {success && <div style={{color:'#177245', background:'#e8f5e9', border:'1px solid #c8e6c9', padding:'6px 10px', borderRadius:8}}>{success}</div>}
      {error && <div style={{color:'#b00020', background:'#ffebee', border:'1px solid #ffcdd2', padding:'6px 10px', borderRadius:8}}>{error}</div>}
    </div>
  );
}
