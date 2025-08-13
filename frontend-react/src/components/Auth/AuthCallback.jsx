import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

const AuthCallback = () => {
  const navigate = useNavigate();

  useEffect(() => {
    
    const urlParams = new URLSearchParams(window.location.search);
    const token = urlParams.get('token');
    console.log('URL Token:', token); // Debug için eklendi

    if (token) {
      try {
       
        localStorage.setItem('token', token);
        console.log('Token localStorage\'a kaydedildi:', localStorage.getItem('token')); 
        
        
        setTimeout(() => {
          const savedToken = localStorage.getItem('token');
          console.log('Gecikme sonrası token kontrolü:', savedToken);
          navigate('/dashboard');
        }, 500);
      } catch (error) {
        console.error('Token kaydetme hatası:', error);
        navigate('/login');
      }
    } else {
      console.log('Token bulunamadı');
     
      navigate('/login');
    }
  }, [navigate]);

  return (
    <div className="flex items-center justify-center min-h-screen">
      <div className="text-center">
        <h2 className="text-xl font-semibold mb-2">Yönlendiriliyor...</h2>
        <p>Lütfen bekleyiniz.</p>
      </div>
    </div>
  );
};

export default AuthCallback;
