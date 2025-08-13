import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService } from '../../services/api';
import websocketService from '../../services/websocketService';
import './Login.css';

const Login = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    uid: '',
    password: ''
  });
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prevState => ({
      ...prevState,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setIsLoading(true);

    try {
      const response = await authService.login(formData);
      console.log('Login başarılı:', response);
      
      const token = localStorage.getItem('token');
      if (!token) {
        throw new Error('Token kaydedilemedi');
      }
      
      
      websocketService.connect();
      
      navigate('/dashboard'); 
    } catch (err) {
      setError('Kullanıcı adı veya şifre hatalı');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="login-container">
      <form className="login-form" onSubmit={handleSubmit}>
        <h2>Giriş Yap</h2>
        
        <div className="form-group">
          <label htmlFor="uid">Kullanıcı Adı</label>
          <input
            type="text"
            id="uid"
            name="uid"
            value={formData.uid}
            onChange={handleChange}
            required
            autoComplete="username"
          />
        </div>

        <div className="form-group">
          <label htmlFor="password">Şifre</label>
          <input
            type="password"
            id="password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            required
            autoComplete="current-password"
          />
        </div>

        {error && <div className="error-message">{error}</div>}

        <button 
          type="submit" 
          className="login-button"
          disabled={isLoading}
        >
          {isLoading ? 'Giriş Yapılıyor...' : 'Giriş Yap'}
        </button>

        <div className="separator">veya</div>

        <button 
          type="button"
          className="google-login-button"
          onClick={() => window.location.href = 'http://localhost:8081/oauth2/authorization/google'}
        >
          Google ile Giriş Yap
        </button>
      </form>
    </div>
  );
};

export default Login;