import { useState, useEffect } from 'react';
import './Modal.css';
import { projectService, taskService } from '../../services/api';

const TaskModal = ({ isOpen, onClose, onSave, onDelete, projectId, sprintId, task }) => {
  const [formData, setFormData] = useState({
    title: task?.title || '',
    description: task?.description || '',
    assigneeId: task?.assigneeId?.toString() || '',
    storyPoints: task?.storyPoints?.toString() || '',
    isDropdownOpen: false
  });

  const [errors, setErrors] = useState({});
  const [members, setMembers] = useState([]);
  const [isLoading, setIsLoading] = useState(false);

  const getMemberColor = (memberId) => {
    if (!memberId || !members) return '#6b7280';
    const member = members.find(m => m.memberId === parseInt(memberId));
    if (!member) return '#6b7280';
    
    const colors = [
      '#3b82f6', '#ef4444', '#10b981', '#f59e0b', '#8b5cf6',
      '#ec4899', '#06b6d4', '#84cc16', '#f97316', '#6366f1',
      '#14b8a6', '#f43f5e'
    ];
    
    const colorIndex = member.memberId % colors.length;
    return colors[colorIndex];
  };

  const getMemberInitials = (memberId) => {
    if (!memberId || !members) return '?';
    const member = members.find(m => m.memberId === parseInt(memberId));
    if (!member) return '?';
    return `${member.firstName.charAt(0)}${member.lastName.charAt(0)}`.toUpperCase();
  };

  const getMemberName = (memberId) => {
    if (!memberId || !members) return '';
    const member = members.find(m => m.memberId === parseInt(memberId));
    if (!member) return '';
    return `${member.firstName} ${member.lastName}`;
  };

  useEffect(() => {
    const loadMembers = async () => {
      if (isOpen && projectId) {
        setIsLoading(true);
        try {
          const response = await projectService.getProjectMembers(projectId);
          setMembers(response);
        } catch (error) {
          setErrors(prev => ({
            ...prev,
            members: 'Üye listesi yüklenirken bir hata oluştu: ' + error.message
          }));
        } finally {
          setIsLoading(false);
        }
      }
    };

    loadMembers();
  }, [isOpen, projectId]);

  useEffect(() => {
    if (task) {
      setFormData({
        title: task.title || '',
        description: task.description || '',
        assigneeId: task.assigneeId?.toString() || '',
        storyPoints: task.storyPoints?.toString() || ''
      });
    }
  }, [task]);

  const validateForm = () => {
    const newErrors = {};

    if (!formData.title.trim()) {
      newErrors.title = 'Başlık zorunludur';
    }

    if (!formData.description.trim()) {
      newErrors.description = 'Açıklama zorunludur';
    }

    if (!formData.assigneeId.trim()) {
      newErrors.assigneeId = 'Atanan kişi zorunludur';
    }

    if (!formData.storyPoints || isNaN(formData.storyPoints)) {
      newErrors.storyPoints = 'Geçerli bir story point değeri giriniz';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (validateForm()) {
      try {
        const taskData = {
          title: formData.title,
          description: formData.description,
          assigneeId: parseInt(formData.assigneeId),
          storyPoints: parseInt(formData.storyPoints)
        };

        if (task) {
          await onSave(taskData, task.id);
        } else {
          const taskRequest = {
            projectId: projectId,
            sprintId: sprintId,
            task: taskData
          };
          await onSave(taskRequest);
        }
        
        onClose();
      } catch (error) {
        console.log('Task hatası:', error);
        setErrors({
          submit: error.message || 'Bir hata oluştu'
        });
      }
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">{task ? 'Task Düzenle' : 'Yeni Task Oluştur'}</h2>
          <button className="modal-close" onClick={onClose}>&times;</button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            <div className="form-group">
              <div className="input-group">
                <input
                  type="text"
                  id="title"
                  name="title"
                  className="input"
                  value={formData.title}
                  onChange={handleChange}
                  required
                />
                <label htmlFor="title" className="user-label">Başlık</label>
              </div>
              {errors.title && <div className="error-message">{errors.title}</div>}
            </div>

            <div className="form-group">
              <div className="input-group">
                <textarea
                  id="description"
                  name="description"
                  className="input"
                  value={formData.description}
                  onChange={handleChange}
                  required
                />
                <label htmlFor="description" className="user-label">Açıklama</label>
              </div>
              {errors.description && <div className="error-message">{errors.description}</div>}
            </div>

            <div className="form-group">
              <label htmlFor="assigneeId">Atanan Kişi</label>
              {isLoading ? (
                <div className="text-center">Üyeler yükleniyor...</div>
              ) : errors.members ? (
                <div className="error-message">{errors.members}</div>
              ) : (
                <div className="custom-select">
                  <div 
                    className="select-trigger"
                    onClick={() => setFormData(prev => ({ ...prev, isDropdownOpen: !prev.isDropdownOpen }))}
                  >
                    {formData.assigneeId ? (
                      <div className="selected-member">
                        <span 
                          className="member-avatar"
                          style={{ backgroundColor: getMemberColor(formData.assigneeId) }}
                        >
                          {getMemberInitials(formData.assigneeId)}
                        </span>
                        <span className="member-name">
                          {getMemberName(formData.assigneeId)}
                        </span>
                      </div>
                    ) : (
                      <span className="placeholder">Seçiniz</span>
                    )}
                    <span className="dropdown-arrow">▼</span>
                  </div>
                  
                  {formData.isDropdownOpen && (
                    <div className="dropdown-options">
                      {members.map(member => (
                        <div
                          key={member.id}
                          className={`dropdown-option ${formData.assigneeId === member.memberId.toString() ? 'selected' : ''}`}
                          onClick={() => {
                            setFormData(prev => ({ 
                              ...prev, 
                              assigneeId: member.memberId.toString(),
                              isDropdownOpen: false 
                            }));
                          }}
                        >
                          {formData.assigneeId === member.memberId.toString() && (
                            <span className="checkmark">✓</span>
                          )}
                          <span 
                            className="member-avatar"
                            style={{ backgroundColor: getMemberColor(member.memberId) }}
                          >
                            {getMemberInitials(member.memberId)}
                          </span>
                          <span className="member-name">
                            {member.firstName} {member.lastName}
                          </span>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
              {errors.assigneeId && <div className="error-message">{errors.assigneeId}</div>}
            </div>

            <div className="form-group">
              <label htmlFor="storyPoints">Story Points</label>
              <div className="story-points-container">
                {[1, 2, 3, 5, 8, 13].map(point => (
                  <button
                    key={point}
                    type="button"
                    className={`story-point-option ${formData.storyPoints === point.toString() ? 'selected' : ''}`}
                    onClick={() => setFormData(prev => ({ ...prev, storyPoints: point.toString() }))}
                  >
                    {point}
                  </button>
                ))}
              </div>
              {errors.storyPoints && <div className="error-message">{errors.storyPoints}</div>}
            </div>
          </div>

          {errors.submit && (
            <div className="error-message text-center mb-3">
              {errors.submit}
            </div>
          )}

          <div className="modal-footer">
            <div className="modal-footer-left">
              {task && (
                <button
                  type="button"
                  className="btn btn-danger"
                  onClick={async () => {
                    try {
                      await taskService.deleteTask(task.id);
                      if (onDelete) {
                        onDelete(task.id);
                      }
                      onClose();
                    } catch (error) {
                      setErrors({
                        submit: error.message || 'Task silinirken bir hata oluştu'
                      });
                    }
                  }}
                >
                  Sil
                </button>
              )}
            </div>
            <div className="modal-footer-right">
              <button type="button" className="btn btn-secondary" onClick={onClose}>
                İptal
              </button>
              <button type="submit" className="btn btn-primary">
                Kaydet
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
};

export default TaskModal;