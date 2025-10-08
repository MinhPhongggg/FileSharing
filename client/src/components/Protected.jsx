import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';


export default function Protected({ children }) {
const { token } = useAuth();
if (!token) return <Navigate to="/auth" replace />;
return children;
}