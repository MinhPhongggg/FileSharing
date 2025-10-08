import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import AuthProvider, { useAuth } from './context/AuthContext';
import AuthPage from './pages/AuthPage';
import FileUpload from './components/FileUpload';
import FileList from './components/FileList';
import Protected from './components/Protected';
import './App.css';


function Home() {
const { profile, logout } = useAuth();
return (
<div className="container">
<header style={{display:'flex', justifyContent:'space-between', alignItems:'center'}}>
<h2>File Sharing Demo</h2>
<div>
{profile ? (
<>
<span style={{marginRight:8}}>Hi, {profile.displayName || profile.email}</span>
<button onClick={logout}>Đăng xuất</button>
</>
) : (
<Link to="/auth">Đăng nhập</Link>
)}
</div>
</header>
<Protected>
<FileUpload onUploaded={()=>window.location.reload()} />
<FileList />
</Protected>
</div>
);
}


export default function App() {
return (
<AuthProvider>
<BrowserRouter>
<Routes>
<Route path="/" element={<Home />} />
<Route path="/auth" element={<AuthPage />} />
</Routes>
</BrowserRouter>
</AuthProvider>
);
}