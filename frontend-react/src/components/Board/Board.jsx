import { useState, useEffect } from 'react';
import { DragDropContext } from '@hello-pangea/dnd';
import Column from './Column';
import Dropdown from '../Dropdown/Dropdown';
import SprintModal from '../Modals/SprintModal';
import TaskModal from '../Modals/TaskModal';
import ProjectModal from '../Modals/ProjectModal';
import MembersModal from '../Modals/MembersModal';
import ProfileButton from '../ProfileButton/ProfileButton';
import { projectService, sprintService, taskService, searchService, notificationService } from '../../services/api';
import './Board.css';

const Board = () => {
  const [projects, setProjects] = useState([]);
  const [selectedProject, setSelectedProject] = useState(null);
  const [sprints, setSprints] = useState([]);
  const [selectedSprint, setSelectedSprint] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [members, setMembers] = useState([]);
  const [error, setError] = useState(null);
  const [isProjectModalOpen, setIsProjectModalOpen] = useState(false);
  const [isSprintModalOpen, setIsSprintModalOpen] = useState(false);
  const [isTaskModalOpen, setIsTaskModalOpen] = useState(false);
  const [isMembersModalOpen, setIsMembersModalOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');

  useEffect(() => {
    loadProjects();
  }, []);

  useEffect(() => {
    if (selectedProject) {
      loadSprints(selectedProject.id);
      loadMembers(selectedProject.id);
    }
  }, [selectedProject]);

  useEffect(() => {
    if (selectedSprint) {
      loadTasks(selectedSprint.id);

      
      const handleTasksUpdated = (event) => {
        const updatedTasks = event.detail;
        setTasks(prevTasks => {
          // Mevcut task'ları koru ve yeni task'ları ekle
          const existingTaskIds = new Set(prevTasks.map(task => task.id));
          const newTasks = updatedTasks.filter(task => !existingTaskIds.has(task.id));
          return [...prevTasks, ...newTasks];
        });
      };

      window.addEventListener('tasksUpdated', handleTasksUpdated);

      return () => {
        // Component unmount olduğunda veya sprint değiştiğinde cleanup yap
        taskService.unsubscribeFromSprintTasks(selectedSprint.id);
        window.removeEventListener('tasksUpdated', handleTasksUpdated);
      };
    }
  }, [selectedSprint]);

  const loadProjects = async () => {
    try {
      const projectsData = await projectService.getAllProjects();
      setProjects(projectsData);
    } catch (err) {
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const loadSprints = async (projectId) => {
    try {
      console.log('Loading sprints for project:', projectId); 
      const sprintsData = await sprintService.getSprintsByProjectId(projectId);
      console.log('Loaded sprints:', sprintsData); 
      setSprints(sprintsData);
      // Sprint seçimi sıfırla
      setSelectedSprint(null);
      setTasks([]);
    } catch (err) {
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const loadMembers = async (projectId) => {
    try {
      const membersData = await projectService.getProjectMembers(projectId);
      setMembers(membersData);
    } catch (err) {
      console.error('Üyeler yüklenirken hata:', err);
      
    }
  };

  const handleTaskUpdate = (taskEvent) => {
    console.log('Board - WebSocket üzerinden task güncellemesi alındı:', taskEvent);
    console.log('Board - Mevcut sprint ID:', selectedSprint?.id);
    console.log('Board - Event sprint ID:', taskEvent.sprintId);
    
    // Gelen event bizim sprint'e ait değilse işleme
    if (selectedSprint && taskEvent.sprintId !== selectedSprint.id) {
      console.log('Board - Event farklı bir sprint\'e ait, işlem yapılmayacak');
      return;
    }
    
    
    const updatedTask = {
      id: taskEvent.taskId,
      title: taskEvent.title,
      description: taskEvent.description,
      assigneeId: taskEvent.assigneeId,
      status: taskEvent.status,
      storyPoints: taskEvent.storyPoints,
      projectId: taskEvent.projectId,
      sprintId: taskEvent.sprintId
    };

    setTasks(prevTasks => {
      
      const taskIndex = prevTasks.findIndex(task => task.id === taskEvent.taskId);
      
      if (taskIndex === -1) {
        
        console.log('Yeni task ekleniyor:', updatedTask);
        return [...prevTasks, updatedTask];
      } else {
        
        console.log('Task güncelleniyor:', updatedTask);
        const newTasks = [...prevTasks];
        newTasks[taskIndex] = {
          ...prevTasks[taskIndex], 
          ...updatedTask 
        };
        return newTasks;
      }
    });
  };

  const loadTasks = async (sprintId) => {
    try {
      console.log('Tasks yükleniyor, Sprint ID:', sprintId);
      const tasksData = await taskService.getTasksBySprintId(sprintId, handleTaskUpdate);
      console.log('Yüklenen tasks:', tasksData);
      
      
      console.log('WebSocket callback test ediliyor...');
      handleTaskUpdate({
        taskId: -1,
        title: 'Test Task',
        description: 'Test Description',
        assigneeId: 1,
        status: 'TODO',
        storyPoints: 1,
        projectId: selectedProject?.id,
        sprintId: sprintId
      });
      
      setTasks(tasksData);
    } catch (err) {
      console.error('Tasks yüklenirken hata:', err);
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const handleCreateProject = async (projectData) => {
    try {
      await projectService.createProject(projectData);
      loadProjects();
    } catch (err) {
    
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const handleDeleteProject = async () => {
    if (!selectedProject) return;

    if (window.confirm('Bu projeyi silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.')) {
      try {
        await projectService.deleteProject(selectedProject.id);
        setSelectedProject(null);
        setSelectedSprint(null);
        setTasks([]);
        loadProjects();
      } catch (err) {
        setError(err.message || 'Bir hata oluştu');
      }
    }
  };

  const handleCreateSprint = async (sprintRequest) => {
    try {
      await sprintService.createSprint(sprintRequest);
      if (selectedProject) {
        loadSprints(selectedProject.id);
      }
    } catch (err) {
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const handleCreateTask = async (taskRequest) => {
    try {
      const newTask = await taskService.createTask(taskRequest);
      
      setTasks(prevTasks => [...prevTasks, newTask]);
    } catch (err) {
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const handleUpdateTask = async (taskData, taskId) => {
    try {
      await taskService.updateTask(taskId, taskData);
      setTasks(prevTasks => 
        prevTasks.map(task => 
          task.id === taskId ? { ...task, ...taskData } : task
        )
      );
    } catch (err) {
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const handleDeleteTask = async (taskId) => {
    try {
      await taskService.deleteTask(taskId);
      setTasks(prevTasks => prevTasks.filter(task => task.id !== taskId));
    } catch (err) {
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const showRemainingDays = async (type, id) => {
    try {
      let days;
      if (type === 'project') {
        days = await notificationService.getProjectRemainingDays(id);
      } else {
        days = await notificationService.getSprintRemainingDays(id);
      }
      
      
      if (days !== null) {
        const message = type === 'project' 
          ? `Projenin bitimine ${days} gün kaldı` 
          : `Sprintin bitimine ${days} gün kaldı`;
        
        
        alert(message);
      }
    } catch (err) {
     
      console.debug('Kalan gün bilgisi alınamadı:', err);
    }
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    const query = searchQuery.trim();
    
    if (!query) {
     
      if (selectedSprint) {
        loadTasks(selectedSprint.id);
      }
      return;
    }

    try {
     
      const searchResults = await searchService.searchTasks(query);
      console.log('Elasticsearch sonuçları:', searchResults);

     
      const searchTaskIds = new Set(searchResults.map(result => result.taskId));
      console.log('Bulunan task ID\'leri:', searchTaskIds);

     
      const filteredTasks = tasks.filter(task => searchTaskIds.has(task.id));
      console.log('Filtrelenmiş task\'lar:', filteredTasks);

      
      setTasks(filteredTasks);
    } catch (err) {
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const handleDragEnd = async (result) => {
    if (!result.destination) return;

    const { draggableId, destination, source } = result;
    const newStatus = destination.droppableId;

    try {
      
      setTasks(prevTasks => {
        return prevTasks.map(task => {
          if (task.id === parseInt(draggableId)) {
            return { ...task, status: newStatus };
          }
          return task;
        });
      });

      
      await taskService.updateTaskStatus(draggableId, newStatus);
    } catch (err) {
      
      setTasks(prevTasks => {
        return prevTasks.map(task => {
          if (task.id === parseInt(draggableId)) {
            return { ...task, status: source.droppableId };
          }
          return task;
        });
      });
      console.log('Task status hatası:', err);
      setError(err.message || 'Bir hata oluştu');
    }
  };

  const projectItems = projects.map(project => ({
    id: project.id,
    name: project.projectName,
    onClick: () => {
      setSelectedProject(project);
      showRemainingDays('project', project.id);
    }
  }));

  const sprintItems = sprints.map(sprint => {
    console.log('Sprint mapping:', sprint); 
    return {
      id: sprint.id,
      name: sprint.sprintName,
      onClick: () => {
        console.log('Sprint selected:', sprint); 
        setSelectedSprint(sprint);
        showRemainingDays('sprint', sprint.id);
      }
    };
  });

  return (
    <div className="board">
      {error && (
        <div className="error-banner">
          {error}
          <button onClick={() => setError(null)}>&times;</button>
        </div>
      )}

      <div className="board-header">
        <h1>Agile Express</h1>
        <div className="board-actions">
          {selectedSprint && (
            <form onSubmit={handleSearch} className="search-form">
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Task ara..."
                className="search-input"
              />
              <button type="submit" className="search-button">
                Ara
              </button>
            </form>
          )}
          <Dropdown
            trigger="+ Proje"
            items={projectItems}
            onNewClick={() => setIsProjectModalOpen(true)}
          />
          {selectedProject && (
            <Dropdown
              trigger="+ Sprint"
              items={sprintItems}
              onNewClick={() => setIsSprintModalOpen(true)}
            />
          )}
          {selectedProject && (
            <>
              <button
                className="dropdown-trigger"
                onClick={() => setIsMembersModalOpen(true)}
              >
                <span className="button_top">👥 Üyeler</span>
              </button>
              <button
                className="dropdown-trigger delete-project"
                onClick={handleDeleteProject}
              >
                <span className="button_top">🗑️ Projeyi Sil</span>
              </button>
            </>
          )}
          {selectedProject && selectedSprint && (
            <button
              className="dropdown-trigger"
              onClick={() => setIsTaskModalOpen(true)}
            >
              <span className="button_top">+ Task Ekle</span>
            </button>
          )}
          <ProfileButton user={JSON.parse(localStorage.getItem('user'))} />
        </div>
      </div>

      <div className="board-info">
        {selectedProject && (
          <span className="selected-project">
            Proje: {selectedProject.projectName}
          </span>
        )}
        {selectedSprint && (
          <span className="selected-sprint">
            Sprint: {selectedSprint.sprintName}
          </span>
        )}
      </div>

      <DragDropContext onDragEnd={handleDragEnd}>
        <div className="board-columns">
          <Column
            id="BACKLOG"
            title="Backlog"
            color="#64748b"
            tasks={tasks.filter(task => task.status === 'BACKLOG')}
            members={members}
            onDelete={handleDeleteTask}
          />
          <Column
            id="TODO"
            title="Yapılacak"
            color="#e11d48"
            tasks={tasks.filter(task => task.status === 'TODO')}
            members={members}
            onDelete={handleDeleteTask}
          />
          <Column
            id="IN_PROGRESS"
            title="Devam Ediyor"
            color="#f59e0b"
            tasks={tasks.filter(task => task.status === 'IN_PROGRESS')}
            members={members}
            onDelete={handleDeleteTask}
          />
          <Column
            id="IN_REVIEW"
            title="İncelemede"
            color="#6366f1"
            tasks={tasks.filter(task => task.status === 'IN_REVIEW')}
            members={members}
            onDelete={handleDeleteTask}
          />
          <Column
            id="DONE"
            title="Tamamlandı"
            color="#22c55e"
            tasks={tasks.filter(task => task.status === 'DONE')}
            members={members}
            onDelete={handleDeleteTask}
          />
        </div>
      </DragDropContext>

      <SprintModal
        isOpen={isSprintModalOpen}
        onClose={() => setIsSprintModalOpen(false)}
        onSave={handleCreateSprint}
        projectId={selectedProject?.id}
      />

      <ProjectModal
        isOpen={isProjectModalOpen}
        onClose={() => setIsProjectModalOpen(false)}
        onSave={handleCreateProject}
      />

      <TaskModal
        isOpen={isTaskModalOpen}
        onClose={() => setIsTaskModalOpen(false)}
        onSave={handleCreateTask}
        onDelete={handleDeleteTask}
        projectId={selectedProject?.id}
        sprintId={selectedSprint?.id}
      />

      <MembersModal
        isOpen={isMembersModalOpen}
        onClose={() => setIsMembersModalOpen(false)}
        projectId={selectedProject?.id}
      />
    </div>
  );
};

export default Board;


