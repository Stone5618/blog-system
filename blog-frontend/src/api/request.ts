import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const request: AxiosInstance = axios.create({
  baseURL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('token');
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

request.interceptors.response.use(
  (response: AxiosResponse) => {
    const { data } = response;
    if (data.code === 200 || data.code === 0) {
      return data;
    }
    if (data.code === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
      return Promise.reject(new Error(data.message || '未授权'));
    }
    return Promise.reject(new Error(data.message || '请求失败'));
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response;
      switch (status) {
        case 400:
          return Promise.reject(new Error(data.message || '请求参数错误'));
        case 401:
          localStorage.removeItem('token');
          window.location.href = '/login';
          return Promise.reject(new Error(data.message || '未授权，请重新登录'));
        case 403:
          return Promise.reject(new Error(data.message || '没有权限'));
        case 404:
          return Promise.reject(new Error(data.message || '请求资源不存在'));
        case 500:
          return Promise.reject(new Error(data.message || '服务器内部错误'));
        default:
          return Promise.reject(new Error(data.message || '请求失败'));
      }
    }
    if (error.code === 'ECONNABORTED') {
      return Promise.reject(new Error('请求超时，请稍后重试'));
    }
    if (error.message.includes('Network Error')) {
      return Promise.reject(new Error('网络连接失败，请检查网络'));
    }
    return Promise.reject(error);
  }
);

export interface RequestConfig extends AxiosRequestConfig {
  skipAuth?: boolean;
}

export const get = <T = unknown>(url: string, config?: RequestConfig): Promise<T> => {
  return request.get(url, config);
};

export const post = <T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> => {
  return request.post(url, data, config);
};

export const put = <T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> => {
  return request.put(url, data, config);
};

export const patch = <T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> => {
  return request.patch(url, data, config);
};

export const del = <T = unknown>(url: string, config?: RequestConfig): Promise<T> => {
  return request.delete(url, config);
};

export const upload = <T = unknown>(url: string, formData: FormData): Promise<T> => {
  return request.post(url, formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
};

export default request;
