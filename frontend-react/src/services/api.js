import axios from 'axios';
import websocketService from './websocketService';

const AUTH_SERVICE_URL = 'http://localhost:8081';
const PROJECT_SERVICE_URL = 'http://localhost:8084';
const SPRINT_SERVICE_URL = 'http://localhost:8082';
const TASK_SERVICE_URL = 'http://localhost:8083';
const SEARCH_SERVICE_URL = 'http://localhost:8087';
const NOTIFICATION_SERVICE_URL = 'http://localhost:8088';

// Auth service için axios instance
const authClient = axios.create({
  baseURL: AUTH_SERVICE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Project service için axios instance
const projectClient = axios.create({
  baseURL: PROJECT_SERVICE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Sprint service için axios instance
const sprintClient = axios.create({
  baseURL: SPRINT_SERVICE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Task service için axios instance
const taskClient = axios.create({
  baseURL: TASK_SERVICE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Search service için axios instance
const searchClient = axios.create({
  baseURL: SEARCH_SERVICE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Notification service için axios instance
const notificationClient = axios.create({
  baseURL: NOTIFICATION_SERVICE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Ortak interceptor oluşturucu
const createInterceptors = (client) => {
  client.interceptors.request.use(
    (config) => {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
      } else {
        console.error('Token bulunamadı');
      }
      console.log('Request headers:', config.headers);
      return config;
    },
    (error) => {
      return Promise.reject(error);
    }
  );

  client.interceptors.response.use(
    (response) => response.data,
    (error) => {
      // Notification servisi için 403 hatalarını sessizce işle çünkü bazı roller notification alma özelliği yok
      if (error.config?.url?.includes('/api/v1/notifications') && error.response?.status === 403) {
        return null;
      }

      if (error.response) {
        console.error('API Hatası:', {
          status: error.response.status,
          statusText: error.response.statusText,
          data: error.response.data,
          headers: error.response.headers
        });

     
        if (error.response?.data) {
         
          if (typeof error.response.data === 'string') {
            throw new Error(error.response.data);
          }
          
          else if (error.response.data.message) {
            const err = new Error(error.response.data.message);
            err.code = error.response.data.code;
            throw err;
          }
         
          else {
            throw new Error(JSON.stringify(error.response.data));
          }
        }

        throw new Error('Bir hata oluştu');
      } else if (error.request) {
        console.error('Sunucuya ulaşılamıyor:', error.request);
        throw new Error('Sunucuya ulaşılamıyor');
      } else {
        console.error('İstek hatası:', error.message);
        throw new Error('İstek oluşturulurken bir hata oluştu');
      }
    }
  );
};


createInterceptors(authClient);
createInterceptors(projectClient);
createInterceptors(sprintClient);
createInterceptors(taskClient);
createInterceptors(searchClient);
createInterceptors(notificationClient);

export const projectService = {
  
  createProject: async (projectData) => {
    try {
      const response = await projectClient.post('/api/v1/projects/create', projectData);
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Kullanıcının projelerini getir
  getAllProjects: async () => {
    try {
      const response = await projectClient.get('/api/v1/projects/my-projects');
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Proje detaylarını getir
  getProjectById: async (projectId) => {
    try {
      const response = await projectClient.get(`/api/v1/projects/${projectId}`);
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Projeye üye ekle
  addProjectMember: async (projectId, email) => {
    try {
      const response = await projectClient.post(`/api/v1/projects/${projectId}/members`, { email });
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Proje üyelerini getir
  getProjectMembers: async (projectId) => {
    try {
      const response = await projectClient.get(`/api/v1/projects/${projectId}/members`);
      return response;
    } catch (error) {
      throw error;
    }
  },

  

  // Projeden üye sil
  deleteProjectMember: async (projectId, memberId) => {
    try {
      // Önce proje üyeliğini sil
      await projectClient.delete(`/api/v1/projects/${projectId}/members/${memberId}`);
      
      // Sonra task atamalarını kaldır
      const response = await taskClient.patch(`/api/v1/tasks/project/${projectId}/remove-assignee/${memberId}`);
      
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Projeyi sil
  deleteProject: async (projectId) => {
    try {
      const response = await projectClient.delete(`/api/v1/projects/${projectId}`);
      return response;
    } catch (error) {
      throw error;
    }
  }
};

export const authService = {
  // Kullanıcı rolünü güncelle
  updateUserRole: async (email, role) => {
    try {
      const response = await authClient.post(`/api/v1/auth/update-role`, {
        email,
        role
      });
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Giriş yapmış kullanıcının bilgilerini getir
  whoAmI: async () => {
    try {
      const response = await axios.get('http://localhost:8085/api/v1/users/whoami', {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      });
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  login: async (credentials) => {
    try {
      console.log('Login isteği gönderiliyor:', {
        url: `${AUTH_SERVICE_URL}/api/v1/auth/login`,
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        data: credentials
      });
      const response = await authClient.post('/api/v1/auth/login', credentials);
      const { token, refreshToken } = response;
      localStorage.setItem('token', token);
      localStorage.setItem('refreshToken', refreshToken);
      return response;
    } catch (error) {
      console.error('Login hatası:', error.response?.data || error.message);
      throw error;
    }
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
  }
};

export const sprintService = {
  // Yeni sprint oluştur
  createSprint: async (sprintRequest) => {
    try {
      const response = await sprintClient.post('/api/v1/sprints/create', sprintRequest);
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Projeye ait sprintleri getir
  getSprintsByProjectId: async (projectId) => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        throw new Error('Yetkilendirme token\'ı bulunamadı');
      }

      const response = await sprintClient.get(`/api/v1/sprints/project/${projectId}`);
      console.log('Sprint servisi yanıtı:', response);
      
      if (Array.isArray(response)) {
        return response;
      }
      
      if (response && typeof response === 'object') {
        const possibleDataFields = ['data', 'content', 'sprints', 'items'];
        for (const field of possibleDataFields) {
          if (Array.isArray(response[field])) {
            return response[field];
          }
        }
      }
      
      console.warn('Sprint verisi beklenen formatta değil:', response);
      return [];
    } catch (error) {
      console.error('Sprint servisi hatası:', error);
      throw error;
    }
  }
};

export const taskService = {
  // Yeni task oluştur
  createTask: async (taskRequest) => {
    try {
      const response = await taskClient.post('/api/v1/tasks', taskRequest);
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Sprint'e ait taskları getir ve WebSocket ile dinle
  getTasksBySprintId: async (sprintId, onTaskUpdate) => {
    try {
      // WebSocket bağlantısını başlat ve sprint'in task'larını dinle
      if (onTaskUpdate) {
        const topic = `/topic/sprints/${sprintId}/tasks`;
        websocketService.subscribe(topic, onTaskUpdate);
      }

      const response = await taskClient.get(`/api/v1/tasks/sprint/${sprintId}`);
      
      if (Array.isArray(response)) {
        return response;
      }
      
      if (response && typeof response === 'object') {
        const possibleDataFields = ['data', 'content', 'tasks', 'items'];
        for (const field of possibleDataFields) {
          if (Array.isArray(response[field])) {
            return response[field];
          }
        }
      }
      
      console.warn('Task verisi beklenen formatta değil:', response);
      return [];
    } catch (error) {
      console.error('Task servisi hatası:', error);
      throw error;
    }
  },

  // Spesifik bir task'ı dinle
  subscribeToTask: (sprintId, taskId, onTaskUpdate) => {
    const topic = `/topic/sprints/${sprintId}/tasks/${taskId}`;
    websocketService.subscribe(topic, onTaskUpdate);
  },

  // Task dinlemeyi bırak
  unsubscribeFromTask: (sprintId, taskId) => {
    const topic = `/topic/sprints/${sprintId}/tasks/${taskId}`;
    websocketService.unsubscribe(topic);
  },

  // Sprint'in tüm task'larını dinlemeyi bırak
  unsubscribeFromSprintTasks: (sprintId) => {
    const topic = `/topic/sprints/${sprintId}/tasks`;
    websocketService.unsubscribe(topic);
  },

  // Task'ı güncelle
  updateTask: async (taskId, taskData) => {
    try {
      const response = await taskClient.put(`/api/v1/tasks/${taskId}`, taskData);
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Task durumunu güncelle
  updateTaskStatus: async (taskId, newStatus) => {
    try {
      const response = await taskClient.patch(`/api/v1/tasks/${taskId}/status`, JSON.stringify(newStatus), {
        headers: {
          'Content-Type': 'application/json'
        }
      });
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Task'ı sil
  deleteTask: async (taskId) => {
    try {
      const response = await taskClient.delete(`/api/v1/tasks/${taskId}`);
      return response;
    } catch (error) {
      throw error;
    }
  }
};

export const searchService = {
  // Task'ları ara
  searchTasks: async (query) => {
    try {
      console.log('Arama isteği gönderiliyor:', query);
      const response = await searchClient.get('/api/v1/search/by-task', {
        params: { query }
      });
      console.log('API yanıtı:', response);
      return Array.isArray(response) ? response : (response.data || []);
    } catch (error) {
      console.error('Arama hatası:', error);
      throw error;
    }
  }
};

export const notificationService = {
  // Proje için kalan günleri getir
  getProjectRemainingDays: async (projectId) => {
    try {
      const response = await notificationClient.get(`/api/v1/notifications/project/${projectId}/remaining-days`);
      return response;
    } catch (error) {
      throw error;
    }
  },

  // Sprint için kalan günleri getir
  getSprintRemainingDays: async (sprintId) => {
    try {
      const response = await notificationClient.get(`/api/v1/notifications/sprint/${sprintId}/remaining-days`);
      return response;
    } catch (error) {
      throw error;
    }
  }
};


export { authClient, projectClient, sprintClient, taskClient, searchClient, notificationClient };