import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import AuthProvider, { useAuth } from "./context/AuthContext.jsx";
import WorkspaceProvider, { useWorkspace } from "./context/WorkspaceContext.jsx";
import AuthPage from "./pages/AuthPage.jsx";
import FileUpload from "./components/FileUpload.jsx";
import FileList from "./components/FileList.jsx";
import WorkspaceBar from "./components/WorkspaceBar.jsx";

import "./App.css";

function Home() {
  const { profile, logout } = useAuth();
  const { activeId } = useWorkspace();

  return (
    <div className="container">
      <header style={{display:'flex',justifyContent:'space-between',alignItems:'center'}}>
        <h2>File Sharing Demo</h2>
        <div>
          {profile ? (
            <>
              <span style={{marginRight:8}}>Hi, {profile.displayName || profile.email}</span>
              <button onClick={logout}>Đăng xuất</button>
            </>
          ) : <Link to="/auth">Đăng nhập</Link>}
        </div>
      </header>

      {profile ? (
        <>
          <WorkspaceBar />
          <FileUpload defaultWorkspaceId={activeId} onUploaded={()=>window.location.reload()} />
          <FileList workspaceId={activeId} />
        </>
      ) : (
        <p style={{marginTop:24}}>Hãy <Link to="/auth">đăng nhập</Link> để sử dụng.</p>
      )}
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <WorkspaceProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/auth" element={<AuthPage />} />
          </Routes>
        </BrowserRouter>
      </WorkspaceProvider>
    </AuthProvider>
  );
}
