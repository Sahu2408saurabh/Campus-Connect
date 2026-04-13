import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { authAPI } from '../services/api';

const useAuthStore = create(
  persist(
    (set, get) => ({
      user: null,
      token: null,
      isAuthenticated: false,
      isLoading: false,
      
      login: async (credentials) => {
        set({ isLoading: true });
        try {
          const response = await authAPI.login(credentials);
          const { token, ...user } = response.data;
          localStorage.setItem('token', token);
          set({ 
            user: user, 
            token: token, 
            isAuthenticated: true,
            isLoading: false 
          });
          return { success: true };
        } catch (error) {
          console.error('Login error:', error);
          set({ isLoading: false });
          return { 
            success: false, 
            error: error.response?.data?.error || 'Login failed' 
          };
        }
      },
      
      register: async (userData) => {
        set({ isLoading: true });
        try {
          console.log('Registering user:', userData);
          const response = await authAPI.register(userData);
          console.log('Registration response:', response.data);
          const { token, ...user } = response.data;
          localStorage.setItem('token', token);
          set({ 
            user: user, 
            token: token, 
            isAuthenticated: true,
            isLoading: false 
          });
          return { success: true };
        } catch (error) {
          console.error('Registration error:', error.response?.data || error);
          set({ isLoading: false });
          return { 
            success: false, 
            error: error.response?.data?.error || 'Registration failed' 
          };
        }
      },
      
      logout: () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        set({ user: null, token: null, isAuthenticated: false });
      },
    }),
    {
      name: 'auth-storage',
    }
  )
);

export default useAuthStore;