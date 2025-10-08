import { useState } from "react";
import { api } from "../api/client.js";
import { useWorkspace } from "../context/WorkspaceContext.jsx";

export default function FileUpload({ onUploaded }) {
  const { activeId } = useWorkspace();
  const [file, setFile] = useState(null);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState("");

  const handleUpload = async () => {
    if (!file || !activeId) { setErr("Hãy chọn workspace ở trên"); return; }
    setErr("");
    const form = new FormData();
    form.append("file", file);
    setBusy(true);
    try {
      await api.post(`/api/files`, form, {
        params: { workspaceId: activeId },
        headers: { "Content-Type": "multipart/form-data" },
      });
      setFile(null);
      onUploaded?.();
    } catch (e) {
      setErr(e?.response?.data?.message || e.message);
    } finally { setBusy(false); }
  };

  return (
    <div className="card">
      <h3>Tải lên tệp</h3>
      <div style={{display:"grid", gap:8}}>
        <div style={{fontSize:13,opacity:.8}}>
          Workspace đang chọn: <b>{activeId ? `#${activeId}` : "chưa chọn"}</b>
        </div>
        <input type="file" onChange={e=>setFile(e.target.files?.[0])} />
        {file && <div>Đã chọn: <b>{file.name}</b> ({(file.size/1024).toFixed(1)} KB)</div>}
        {err && <div style={{color:"crimson"}}>{err}</div>}
        <button type="button" disabled={!file || !activeId || busy} onClick={handleUpload}>
          {busy ? "Đang tải..." : "Upload"}
        </button>
      </div>
    </div>
  );
}
