import { useState } from 'react';
import './Modal.css';

const SprintModal = ({ isOpen, onClose, onSave, projectId }) => {
  const [formData, setFormData] = useState({
    sprintName: '',
    startDate: '',
    endDate: '',
    status: 'PLANNED'
  });

  const [errors, setErrors] = useState({});

  const validateForm = () => {
    const newErrors = {};

    if (!formData.sprintName.trim()) {
      newErrors.sprintName = 'Sprint adı zorunludur';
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
    
    if (validateForm()) {
      try {
        const sprintRequest = {
          projectId: projectId,
          sprint: {
            sprintName: formData.sprintName,
            startDate: formData.startDate,
            endDate: formData.endDate,
            status: formData.status
          }
        };
        
        await onSave(sprintRequest);
        onClose();
      } catch (error) {
        setErrors({
          submit: 'Sprint oluşturulurken bir hata oluştu: ' + error.message
        });
      }
    }
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">Yeni Sprint Oluştur</h2>
          <button className="modal-close" onClick={onClose}>&times;</button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            <div className="form-group">
              <div className="input-group">
                <input
                  type="text"
                  id="sprintName"
                  className="input"
                  value={formData.sprintName}
                  onChange={(e) => setFormData({...formData, sprintName: e.target.value})}
                  required
                />
                <label htmlFor="sprintName" className="user-label">Sprint Adı</label>
              </div>
              {errors.sprintName && <div className="error-message">{errors.sprintName}</div>}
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

            <div className="form-group">
              <label htmlFor="status">Sprint Durumu</label>
              <select
                id="status"
                className="form-control"
                value={formData.status}
                onChange={(e) => setFormData({...formData, status: e.target.value})}
              >
                <option value="PLANNED">Planlandı</option>
                <option value="IN_PROGRESS">Devam Ediyor</option>
                <option value="COMPLETED">Tamamlandı</option>
              </select>
            </div>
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
            <button type="submit" className="btn btn-primary">
              Kaydet
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default SprintModal;