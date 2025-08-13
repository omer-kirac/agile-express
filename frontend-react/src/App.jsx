import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { useEffect } from 'react';
import Board from './components/Board/Board';
import Login from './components/Auth/Login';
import AuthCallback from './components/Auth/AuthCallback';
import websocketService from './services/websocketService';
import './App.css';

function App() {
  const isAuthenticated = () => {
    const token = localStorage.getItem('token');
    console.log('Kontrol edilen token:', token);
    return !!token;
  };

  useEffect(() => {
    if (isAuthenticated()) {
    
      websocketService.connect();
    }
  }, []);

  const PrivateRoute = ({ children }) => {
    return isAuthenticated() ? children : <Navigate to="/login" />;
  };

  return (
    <Router>
      <div className="app">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/auth-callback" element={<AuthCallback />} />
          <Route
            path="/dashboard"
            element={
              <PrivateRoute>
                <Board />
              </PrivateRoute>
            }
          />
          <Route path="/" element={<Navigate to="/dashboard" />} />
          <Route path="*" element={<Navigate to="/dashboard" />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App