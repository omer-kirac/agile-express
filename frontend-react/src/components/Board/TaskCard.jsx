import { Draggable } from '@hello-pangea/dnd';
import { useState } from 'react';
import TaskModal from '../Modals/TaskModal';
import { taskService } from '../../services/api';
import './TaskCard.css';

const TaskCard = ({ task, index, projectId, sprintId, members, onDelete }) => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [error, setError] = useState(null);

  const getAssigneeName = (assigneeId) => {
    if (!assigneeId || !members) return 'Atanmamış';
    const member = members.find(m => m.memberId === assigneeId);
    return member ? `${member.firstName} ${member.lastName}` : 'Bilinmeyen';
  };

  const getAssigneeInitials = (assigneeId) => {
    if (!assigneeId || !members) return '?';
    const member = members.find(m => m.memberId === assigneeId);
    if (!member) return '?';
    return `${member.firstName.charAt(0)}${member.lastName.charAt(0)}`.toUpperCase();
  };

  const getAssigneeColor = (assigneeId) => {
    if (!assigneeId || !members) return '#6b7280'; //varsayılan renk
    const member = members.find(m => m.memberId === assigneeId);
    if (!member) return '#6b7280';
    
    // Üye ID'sine göre sabit renk üret
    const colors = [
      '#3b82f6', // Mavi
      '#ef4444', // Kırmızı
      '#10b981', // Yeşil
      '#f59e0b', // Turuncu
      '#8b5cf6', // Mor
      '#ec4899', // Pembe
      '#06b6d4', // Cyan
      '#84cc16', // Lime
      '#f97316', // Orange
      '#6366f1', // Indigo
      '#14b8a6', // Teal
      '#f43f5e'  // Rose
    ];
    
    const colorIndex = member.memberId % colors.length;
    return colors[colorIndex];
  };

  const handleTaskUpdate = async (taskData, taskId) => {
    try {
      await taskService.updateTask(taskId, taskData);
      setIsModalOpen(false);
      setError(null);
    } catch (error) {
      console.error('Task güncellenirken hata:', error);
      setError(error.message || 'Bir hata oluştu');
    }
  };

  return (
    <>
      <Draggable draggableId={task.id.toString()} index={index}>
        {(provided, snapshot) => (
          <div
            className={`task-card ${snapshot.isDragging ? 'is-dragging' : ''}`}
            ref={provided.innerRef}
            {...provided.draggableProps}
            {...provided.dragHandleProps}
            onClick={() => setIsModalOpen(true)}
          >
            <h3 className="task-title">{task.title}</h3>
            <p className="task-description">{task.description}</p>
            <div className="task-footer">
              <div className="story-point">
                <span>{task.storyPoints} SP</span>
              </div>
              <div className="task-assignee">
                <span 
                  className="assignee-avatar" 
                  title={getAssigneeName(task.assigneeId)}
                  style={{ backgroundColor: getAssigneeColor(task.assigneeId) }}
                >
                  {getAssigneeInitials(task.assigneeId)}
                </span>
              </div>
            </div>
          </div>
        )}
      </Draggable>

      {error && (
        <div className="error-banner">
          {error}
          <button onClick={() => setError(null)}>&times;</button>
        </div>
      )}

      <TaskModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSave={handleTaskUpdate}
        onDelete={() => {
          onDelete(task.id);
          setIsModalOpen(false);
        }}
        projectId={projectId}
        sprintId={sprintId}
        task={task}
      />
    </>
  );
};

export default TaskCard;