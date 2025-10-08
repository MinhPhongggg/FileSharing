import axios from "axios";
import { useEffect, useState } from "react";

const API = import.meta?.env?.VITE_API_BASE || "http://localhost:8080";

export default function FileList() {
  const [items, setItems] = useState([]);

  const load = async () => {
    const res = await axios.get(`${API}/api/files`);
    setItems(res.data);
  };

  useEffect(() => { load(); }, []);

  const handleDelete = async (id) => {
    await axios.delete(`${API}/api/files/${id}`);
    load();
  };

  return (
    <div className="card">
      <h3>Danh sách tệp</h3>
      <ul>
        {items.map(f => (
          <li key={f.id} style={{display:'flex', gap:8, alignItems:'center'}}>
            <span>{f.originalName} ({(f.sizeBytes/1024).toFixed(1)} KB)</span>
            <a href={`${API}/api/files/${f.id}`}>Tải</a>
            <button onClick={() => handleDelete(f.id)}>Xóa</button>
          </li>
        ))}
      </ul>
    </div>
  );
}
