import axios from "axios";
import { useState } from "react";

const API = import.meta?.env?.VITE_API_BASE || "http://localhost:8080";

export default function FileUpload({ onUploaded }) {
  const [file, setFile] = useState(null);
  const [busy, setBusy] = useState(false);

  const handleUpload = async () => {
    if (!file) return;
    const form = new FormData();
    form.append("file", file);
    setBusy(true);
    try {
      await axios.post(`${API}/api/files`, form, {
        headers: { "Content-Type": "multipart/form-data" },
      });
      onUploaded?.();
      setFile(null);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card">
      <h3>Tải lên tệp</h3>
      <input type="file" onChange={(e) => setFile(e.target.files[0])} />
      <button disabled={!file || busy} onClick={handleUpload}>
        {busy ? "Đang tải..." : "Upload"}
      </button>
    </div>
  );
}
