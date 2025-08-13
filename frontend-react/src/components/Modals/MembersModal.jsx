import { useState, useEffect } from 'react';
import './Modal.css';
import { projectService } from '../../services/api';
import RoleModal from './RoleModal';

const MembersModal = ({ isOpen, onClose, projectId }) => {
  const [members, setMembers] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);
  const [newMemberEmail, setNewMemberEmail] = useState('');
  const [addingMember, setAddingMember] = useState(false);
  const [addError, setAddError] = useState(null);
  const [selectedMember, setSelectedMember] = useState(null);
  const [isRoleModalOpen, setIsRoleModalOpen] = useState(false);
  const [deletingMember, setDeletingMember] = useState(false);

  const handleDeleteMember = async (memberId) => {
    if (!window.confirm('Bu üyeyi projeden silmek istediğinize emin misiniz?')) {
      return;
    }

    setDeletingMember(true);
    try {
      await projectService.deleteProjectMember(projectId, memberId);
      await fetchMembers();
    } catch (err) {
      setError('Üye silinirken bir hata oluştu: ' + err.message);
    } finally {
      setDeletingMember(false);
    }
  };

  const fetchMembers = async () => {
    if (projectId) {
      setIsLoading(true);
      try {
        const response = await projectService.getProjectMembers(projectId);
        setMembers(response);
        setError(null);
      } catch (err) {
        setError('Üye listesi alınırken bir hata oluştu: ' + err.message);
      } finally {
        setIsLoading(false);
      }
    }
  };

  useEffect(() => {
    if (isOpen) {
      fetchMembers();
    }
  }, [isOpen, projectId]);

  const validateEmail = (email) => {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
  };

  const handleAddMember = async (e) => {
    e.preventDefault();
    
    if (!validateEmail(newMemberEmail)) {
      setAddError('Geçerli bir e-posta adresi giriniz');
      return;
    }

    setAddingMember(true);
    setAddError(null);

    try {
      await projectService.addProjectMember(projectId, newMemberEmail);
      await fetchMembers(); 
      setNewMemberEmail('');
      setAddError(null);
    } catch (err) {
      setAddError('Üye eklenirken bir hata oluştu: ' + err.message);
    } finally {
      setAddingMember(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">Proje Üyeleri</h2>
          <button className="modal-close" onClick={onClose}>&times;</button>
        </div>

        <div className="modal-body">
          <div className="add-member-section">
            <h3>Yeni Üye Ekle</h3>
            <form onSubmit={handleAddMember} className="add-member-form">
              <div className="form-group">
                <input
                  type="email"
                  value={newMemberEmail}
                  onChange={(e) => setNewMemberEmail(e.target.value)}
                  placeholder="E-posta adresi"
                  className="form-control"
                  disabled={addingMember}
                />
                {addError && <div className="error-message">{addError}</div>}
              </div>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={addingMember}
              >
                {addingMember ? 'Ekleniyor...' : 'Ekle'}
              </button>
            </form>
          </div>

          <div className="members-section">
            <h3>Mevcut Üyeler</h3>
            {isLoading ? (
              <div className="text-center">Yükleniyor...</div>
            ) : error ? (
              <div className="error-message">{error}</div>
            ) : members.length === 0 ? (
              <div className="text-center">Henüz üye bulunmamaktadır.</div>
            ) : (
              <div className="members-list">
                {members.map((member) => (
                  <div 
                    key={member.id} 
                    className="member-item clickable"
                    onClick={() => {
                      setSelectedMember(member);
                      setIsRoleModalOpen(true);
                    }}
                  >
                    <div className="member-info">
                      <div className="member-name">
                        {member.firstName} {member.lastName}
                      </div>
                      <div className="member-email">
                        {member.email}
                      </div>
                    </div>
                    <button
                      className="btn btn-danger btn-sm"
                      onClick={(e) => {
                        e.stopPropagation();
                        handleDeleteMember(member.memberId);
                      }}
                    >
                      Üyeyi Sil
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        <div className="modal-footer">
          <button type="button" className="btn btn-secondary" onClick={onClose}>
            Kapat
          </button>
        </div>
      </div>

      <RoleModal
        isOpen={isRoleModalOpen}
        onClose={() => {
          setIsRoleModalOpen(false);
          setSelectedMember(null);
        }}
        projectId={projectId}
        member={selectedMember}
        onRoleUpdated={fetchMembers}
      />
    </div>
  );
};

export default MembersModal;