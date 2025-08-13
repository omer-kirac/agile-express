import { useState } from 'react';
import './Modal.css';
import { projectService } from '../../services/api';

const ProjectModal = ({ isOpen, onClose, onSave }) => {
  const [step, setStep] = useState(1);
  const [projectId, setProjectId] = useState(null);
  const [formData, setFormData] = useState({
    projectName: '',
    projectManagerEmail: '',
    teamLeaderEmail: '',
    startDate: '',
    endDate: '',
    teamMembers: []
  });

  const [errors, setErrors] = useState({});
  const [memberEmail, setMemberEmail] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const validateEmail = (email) => {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
  };

  const validateForm = () => {
    const newErrors = {};

    if (!formData.projectName.trim()) {
      newErrors.projectName = 'Proje adı zorunludur';
    }

    if (!validateEmail(formData.projectManagerEmail)) {
      newErrors.projectManagerEmail = 'Geçerli bir e-posta adresi giriniz';
    }

    if (!validateEmail(formData.teamLeaderEmail)) {
      newErrors.teamLeaderEmail = 'Geçerli bir e-posta adresi giriniz';
    }

    if (!formData.startDate) {
      newErrors.startDate = 'Başlangıç tarihi zorunludur';
    }

    if (!formData.endDate) {
      newErrors.endDate = 'Bitiş tarihi zorunludur';
    }

    if (formData.startDate && formData.endDate && formData.startDate > formData.endDate) {
      newErrors.endDate = 'Bitiş tarihi başlangıç tarihinden önce olamaz';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (step === 1) {
      if (validateForm()) {
        setIsLoading(true);
        try {
          const projectResponse = await projectService.createProject({
            projectName: formData.projectName,
            projectManagerEmail: formData.projectManagerEmail,
            teamLeaderEmail: formData.teamLeaderEmail,
            startDate: formData.startDate,
            endDate: formData.endDate
          });
          setProjectId(projectResponse.id);
          setStep(2);
        } catch (error) {
          setErrors({
            submit: error.message || 'Bir hata oluştu'
          });
        } finally {
          setIsLoading(false);
        }
      }
    } else {
      onSave(); 
      onClose(); 
      setStep(1); 
      setFormData({ 
        projectName: '',
        projectManagerEmail: '',
        teamLeaderEmail: '',
        startDate: '',
        endDate: '',
        teamMembers: []
      });
    }
  };

  const handleAddMember = async (e) => {
    e.preventDefault();
    if (validateEmail(memberEmail)) {
      setIsLoading(true);
      try {
        await projectService.addProjectMember(projectId, memberEmail);
        setFormData({
          ...formData,
          teamMembers: [...formData.teamMembers, memberEmail]
        });
        setMemberEmail('');
        setErrors({...errors, memberEmail: ''});
      } catch (error) {
        setErrors({
          ...errors,
          memberEmail: error.message || 'Bir hata oluştu'
        });
      } finally {
        setIsLoading(false);
      }
    } else {
      setErrors({...errors, memberEmail: 'Geçerli bir e-posta adresi giriniz'});
    }
  };

  const handleRemoveMember = (email) => {
    setFormData({
      ...formData,
      teamMembers: formData.teamMembers.filter(member => member !== email)
    });
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">{step === 1 ? 'Yeni Proje Oluştur' : 'Takım Üyelerini Ekle'}</h2>
          <button className="modal-close" onClick={onClose}>&times;</button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            {step === 1 ? (
              <>
                <div className="input-group">
                  <input
                    type="text"
                    id="projectName"
                    className="input"
                    value={formData.projectName}
                    onChange={(e) => setFormData({...formData, projectName: e.target.value})}
                    required
                  />
                  <label htmlFor="projectName" className="user-label">Proje Adı</label>
                  {errors.projectName && <div className="error-message">{errors.projectName}</div>}
                </div>

                <div className="input-group">
                  <input
                    type="email"
                    id="projectManagerEmail"
                    className="input"
                    value={formData.projectManagerEmail}
                    onChange={(e) => setFormData({...formData, projectManagerEmail: e.target.value})}
                    required
                  />
                  <label htmlFor="projectManagerEmail" className="user-label">Proje Yöneticisi E-posta</label>
                  {errors.projectManagerEmail && <div className="error-message">{errors.projectManagerEmail}</div>}
                </div>

                <div className="input-group">
                  <input
                    type="email"
                    id="teamLeaderEmail"
                    className="input"
                    value={formData.teamLeaderEmail}
                    onChange={(e) => setFormData({...formData, teamLeaderEmail: e.target.value})}
                    required
                  />
                  <label htmlFor="teamLeaderEmail" className="user-label">Takım Lideri E-posta</label>
                  {errors.teamLeaderEmail && <div className="error-message">{errors.teamLeaderEmail}</div>}
                </div>

                <div className="form-group">
                  <label htmlFor="startDate">Başlangıç Tarihi</label>
                  <input
                    type="date"
                    id="startDate"
                    className="form-control"
                    value={formData.startDate}
                    onChange={(e) => setFormData({...formData, startDate: e.target.value})}
                  />
                  {errors.startDate && <div className="error-message">{errors.startDate}</div>}
                </div>

                <div className="form-group">
                  <label htmlFor="endDate">Bitiş Tarihi</label>
                  <input
                    type="date"
                    id="endDate"
                    className="form-control"
                    value={formData.endDate}
                    onChange={(e) => setFormData({...formData, endDate: e.target.value})}
                  />
                  {errors.endDate && <div className="error-message">{errors.endDate}</div>}
                </div>
              </>
            ) : (
              <>
                <div className="input-group">
                  <div className="d-flex">
                    <input
                      type="email"
                      id="memberEmail"
                      className="input"
                      value={memberEmail}
                      onChange={(e) => setMemberEmail(e.target.value)}
                      required
                    />
                    <label htmlFor="memberEmail" className="user-label">Takım Üyesi E-posta</label>
                    <button 
                      type="button" 
                      className="btn btn-primary ml-2" 
                      onClick={handleAddMember}
                      disabled={isLoading}
                    >
                      {isLoading ? 'Ekleniyor...' : 'Ekle'}
                    </button>
                  </div>
                  {errors.memberEmail && <div className="error-message">{errors.memberEmail}</div>}
                </div>

                <div className="team-members-list">
                  <h4>Takım Üyeleri</h4>
                  {formData.teamMembers.map((email, index) => (
                    <div key={index} className="team-member-item">
                      <span>{email}</span>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleRemoveMember(email)}
                      >
                        Kaldır
                      </button>
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>

          {errors.submit && (
            <div className="error-message text-center mb-3">
              {errors.submit}
            </div>
          )}

          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={onClose}>
              İptal
            </button>
            <button 
              type="submit" 
              className="btn btn-primary"
              disabled={isLoading}
            >
              {isLoading ? 'İşleniyor...' : (step === 1 ? 'İleri' : 'Kaydet')}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default ProjectModal;