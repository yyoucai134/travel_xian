import axios from "axios";

/** 生产环境可改为后端公网地址；开发环境默认走 Vite 代理（见 vite.config.ts） */
const baseURL =
  import.meta.env.VITE_API_BASE_URL?.trim() || (import.meta.env.DEV ? "" : "http://127.0.0.1:8080");

export const http = axios.create({
  baseURL,
  timeout: 30000,
  headers: { "Content-Type": "application/json" },
});

// 请求拦截器
http.interceptors.request.use(
  (config) => {
    // 从localStorage中获取token
    const token = localStorage.getItem('token');
    if (token) {
      // 将token添加到请求头中
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
http.interceptors.response.use(
  (response) => {
    // 检查响应数据是否符合 ApiEnvelope 格式
    if (response.data && typeof response.data === 'object' && 'code' in response.data) {
      if (response.data.code !== 0) {
        // 如果 code 不为 0，抛出错误
        const error = new Error(response.data.message || '请求失败');
        // 将响应数据附加到错误对象上，方便上层处理
        (error as any).response = response;
        throw error;
      }
    }
    return response;
  },
  (error) => {
    // 处理网络错误等
    return Promise.reject(error);
  }
);

export type ApiEnvelope<T> = {
  code: number;
  message: string;
  data: T;
};
