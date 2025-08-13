import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService } from '../../services/api';
import './ProfileButton.css';

const ProfileButton = () => {
  const [isOpen, setIsOpen] = useState(false);
  const [userName, setUserName] = useState('Kullanıcı');
  const navigate = useNavigate();

  useEffect(() => {
    const fetchUserName = async () => {
      try {
        const name = await authService.whoAmI();
        setUserName(name);
      } catch (error) {
        console.error('Kullanıcı bilgisi alınamadı:', error);
      }
    };

    fetchUserName();
  }, []);

  const handleLogout = () => {
    localStorage.clear();
    navigate('/login');
  };

  return (
    <div className="profile-button-container">
      <button 
        className="profile-button"
        onClick={() => setIsOpen(!isOpen)}
      >
        <div className="avatar">
          {userName.charAt(0).toUpperCase()}
        </div>
      </button>

      {isOpen && (
        <div className="profile-dropdown">
          <div className="user-info">
            <span>{userName}</span>
          </div>
          <div className="dropdown-divider" />
          <button 
            className="logout-button"
            onClick={handleLogout}
          >
            Çıkış Yap
          </button>
        </div>
      )}
    </div>
  );
};

export default ProfileButton;
