import { useState } from "react";
import { useAuth } from "../context/AuthContext.jsx";

export default function AuthPage() {
  const { login, register } = useAuth();
  const [mode, setMode] = useState("login");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [displayName, setDisplayName] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault(); setLoading(true); setError("");
    try {
      if (mode === "login") await login(email, password);
      else await register(email, password, displayName);
      window.location.href = "/";
    } catch (err) {
      setError(err.response?.data?.message || "Đăng nhập/đăng ký thất bại");
    } finally { setLoading(false); }
  };

  return (
    <div style={{maxWidth:400,margin:"60px auto",padding:24,border:"1px solid #ddd",borderRadius:12}}>
      <h2 style={{textAlign:"center"}}>{mode==="login"?"Đăng nhập":"Đăng ký"}</h2>
      <form onSubmit={handleSubmit} style={{display:"grid",gap:12}}>
        {mode==="register" && (
          <input placeholder="Tên hiển thị" value={displayName} onChange={e=>setDisplayName(e.target.value)} required />
        )}
        <input type="email" placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)} required />
        <input type="password" placeholder="Mật khẩu" value={password} onChange={e=>setPassword(e.target.value)} required />
        {error && <div style={{color:"crimson"}}>{error}</div>}
        <button disabled={loading}>{loading ? "Đang xử lý..." : (mode==="login"?"Đăng nhập":"Đăng ký")}</button>
      </form>
      <p style={{textAlign:"center",marginTop:12}}>
        {mode==="login" ? (
          <>Chưa có tài khoản? <button type="button" onClick={()=>setMode("register")} style={{color:"#1976d2",background:"none",border:"none"}}>Đăng ký</button></>
        ) : (
          <>Đã có tài khoản? <button type="button" onClick={()=>setMode("login")} style={{color:"#1976d2",background:"none",border:"none"}}>Đăng nhập</button></>
        )}
      </p>
    </div>
  );
}
