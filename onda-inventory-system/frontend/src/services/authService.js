import axios from 'axios';

const API_URL = 'http://localhost:8081/auth';

const authService = {
  login: (username, password) => {
    return axios.post(`${API_URL}/login`, {
      username,
      password
    });
  },

  logout: () => {
    return axios.post(`${API_URL}/logout`);
  },

  getCurrentUser: () => {
    return axios.get(`${API_URL}/me`);
  }
};

export default authService;
