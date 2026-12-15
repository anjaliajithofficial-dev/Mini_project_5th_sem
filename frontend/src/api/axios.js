import axios from 'axios';

const api = axios.create({
    baseURL: '/api',          // relative → Vite proxies to 8081
    headers: { 'Content-Type': 'application/json' },
    withCredentials: true,
});

export default api;