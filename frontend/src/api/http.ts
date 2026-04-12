import axios from "axios";

/** 生产环境可改为后端公网地址；开发环境默认走 Vite 代理（见 vite.config.ts） */
const baseURL =
  import.meta.env.VITE_API_BASE_URL?.trim() || (import.meta.env.DEV ? "" : "http://127.0.0.1:8080");

export const http = axios.create({
  baseURL,
  timeout: 30000,
  headers: { "Content-Type": "application/json" },
});

export type ApiEnvelope<T> = {
  code: number;
  message: string;
  data: T;
};
