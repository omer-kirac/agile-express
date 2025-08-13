import { useState } from 'react';
import './Modal.css';
import { authService } from '../../services/api';

const ROLES = [
  { id: 'ADMIN', label: 'Yönetici' },
  { id: 'PROJECT_MANAGER', label: 'Proje Yöneticisi' },
  { id: 'TEAM_LEADER', label: 'Takım Lideri' },
  { id: 'TEAM_MEMBER', label: 'Takım Üyesi' }
];

const RoleModal = ({ isOpen, onClose, projectId, member, onRoleUpdated }) => {
  const [selectedRole, setSelectedRole] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!selectedRole) {
      setError('Lütfen bir rol seçin');
      return;
    }

    setIsLoading(true);
    setError(null);

    try {
      await authService.updateUserRole(member.email, selectedRole);
      onRoleUpdated();
      onClose();
    } catch (err) {
      setError('Rol güncellenirken bir hata oluştu: ' + err.message);
    } finally {
      setIsLoading(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal modal-sm">
        <div className="modal-header">
          <h2 className="modal-title">Rol Seç</h2>
          <button className="modal-close" onClick={onClose}>&times;</button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            <div className="selected-member">
              <div className="member-name">
                {member.firstName} {member.lastName}
              </div>
              <div className="member-email">
                {member.email}
              </div>
            </div>

            <div className="role-options">
              {ROLES.map(role => (
                <label key={role.id} className="role-option">
                  <input
                    type="radio"
                    name="role"
                    value={role.id}
                    checked={selectedRole === role.id}
                    onChange={(e) => setSelectedRole(e.target.value)}
                    disabled={isLoading}
                  />
                  <span className="role-label">{role.label}</span>
                </label>
              ))}
            </div>

            {error && <div className="error-message">{error}</div>}
          </div>

          <div className="modal-footer">
            <button 
              type="button" 
              className="btn btn-secondary" 
              onClick={onClose}
              disabled={isLoading}
            >
              İptal
            </button>
            <button 
              type="submit" 
              className="btn btn-primary"
              disabled={isLoading}
            >
              {isLoading ? 'Güncelleniyor...' : 'Kaydet'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default RoleModal;