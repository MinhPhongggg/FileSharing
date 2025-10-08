import { createContext, useContext, useEffect, useState } from "react";
import { api } from "../api/client.js";

const AuthCtx = createContext();
export const useAuth = () => useContext(AuthCtx);

export default function AuthProvider({ children }) {
  const [token, setToken] = useState(localStorage.getItem("token"));
  const [profile, setProfile] = useState(() => {
    const p = localStorage.getItem("profile"); return p ? JSON.parse(p) : null;
  });

  useEffect(() => {
    if (token) localStorage.setItem("token", token);
    else localStorage.removeItem("token");
  }, [token]);

  const login = async (email, password) => {
    const { data } = await api.post("/api/auth/login", { email, password });
    setToken(data.token);
    const prof = { email: data.email, displayName: data.displayName };
    setProfile(prof);
    localStorage.setItem("profile", JSON.stringify(prof));
  };

  const register = async (email, password, displayName) => {
    await api.post("/api/auth/register", { email, password, displayName });
    await login(email, password);
  };

  const logout = () => { setToken(null); setProfile(null); localStorage.removeItem("profile"); };

  return (
    <AuthCtx.Provider value={{ token, profile, login, register, logout }}>
      {children}
    </AuthCtx.Provider>
  );
}
