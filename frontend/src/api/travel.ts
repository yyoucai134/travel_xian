import { http, type ApiEnvelope } from "./http";

export type Attraction = {
  id: number;
  name: string;
  description: string | null;
  ticketPrice: number | null;
  bookingNote: string | null;
  crowdLevel: string;
};

export type ItineraryActivity = {
  time: string;
  activity: string;
  description: string;
};

export type ItineraryDay = {
  day: number;
  activities: ItineraryActivity[];
};

export type Feedback = {
  id: number;
  type: string;
  name: string;
  contact: string;
  content: string;
  createdAt: string;
};

export type CommunityPost = {
  id: number;
  title: string;
  content: string;
  author: string;
  createdAt: string;
  likes: number;
  comments: number;
  image: string;
};

export async function fetchAttractions() {
  const { data } = await http.get<ApiEnvelope<Attraction[]>>('/api/attractions');
  return data;
}

// AI 对话
export async function aiChat(message: string) {
  const { data } = await http.post<ApiEnvelope<{ reply: string }>>('/api/ai/chat', { message });
  return data;
}

// AI 生成贴文
export async function generatePost(topic: string, style: string, length: string) {
  const { data } = await http.post<ApiEnvelope<string>>('/api/ai/generate-post', { topic, style, length });
  return data;
}

// AI 优化贴文
export async function optimizePost(content: string, style: string) {
  const { data } = await http.post<ApiEnvelope<string>>('/api/ai/optimize-post', { content, style });
  return data;
}

export async function generateItinerary(data: {
  days: number;
  interests: string[];
  budget: string;
  startDate: string;
}) {
  const { data: itinerary } = await http.post<ApiEnvelope<{ days: ItineraryDay[] }>>("/api/ai/itinerary", data);
  return itinerary;
}

export async function generateSocialPost(data: {
  topic: string;
  platform: string;
  style: string;
  includeImage: boolean;
}) {
  const { data: post } = await http.post<ApiEnvelope<{ title: string; content: string; imageUrl: string }>>("/api/ai/post", data);
  return post;
}

export async function getNearbyFacilities(latitude: number, longitude: number, type: string) {
  const { data } = await http.get<ApiEnvelope<any>>("/api/facilities/nearby", {
    params: { latitude, longitude, type }
  });
  return data;
}

export async function getFullWeather(cityCode: string) {
  const { data } = await http.get<ApiEnvelope<any>>("/api/weather/full", {
    params: { cityCode }
  });
  return data;
}

export async function submitFeedback(data: {
  type: string;
  name: string;
  contact: string;
  content: string;
}) {
  const { data: feedback } = await http.post<ApiEnvelope<Feedback>>("/api/feedback", data);
  return feedback;
}

export async function getFeedbackHistory() {
  const { data } = await http.get<ApiEnvelope<Feedback[]>>("/api/feedback");
  return data.data;
}

export async function deleteFeedback(id: number) {
  console.log('调用删除API，ID:', id);
  try {
    const response = await http.delete(`/api/feedback/${id}`);
    console.log('删除API响应:', response);
    return response;
  } catch (error) {
    console.error('删除API调用失败:', error);
    throw error;
  }
}

export async function getCommunityPosts() {
  const response = await http.get<ApiEnvelope<CommunityPost[]>> ("/api/community/posts");
  return response;
}

export async function createCommunityPost(data: {
  title: string;
  content: string;
  author: string;
  image: string;
}) {
  const username = localStorage.getItem('username') || 'anonymous';
  const response = await http.post<ApiEnvelope<CommunityPost>> ("/api/community/posts", data, {
    params: { username }
  });
  return response;
}

export async function likeCommunityPost(postId: number, username: string) {
  const response = await http.post<ApiEnvelope<void>>(`/api/community/posts/${postId}/like`, {}, {
    params: { username }
  });
  return response;
}

export async function unlikeCommunityPost(postId: number, username: string) {
  const response = await http.delete<ApiEnvelope<void>>(`/api/community/posts/${postId}/like`, {
    params: { username }
  });
  return response;
}

export async function isLiked(postId: number, username: string) {
  const response = await http.get<ApiEnvelope<boolean>>(`/api/community/posts/${postId}/like`, {
    params: { username }
  });
  return response;
}

// 评论相关API
export async function addComment(postId: number, author: string, content: string) {
  const response = await http.post<ApiEnvelope<any>>(`/api/community/posts/${postId}/comments`, { author, content });
  return response;
}

export async function getComments(postId: number) {
  const response = await http.get<ApiEnvelope<any[]>>(`/api/community/posts/${postId}/comments`);
  return response;
}

// 收藏相关API
export async function collectPost(postId: number, username: string) {
  const response = await http.post<ApiEnvelope<void>>(`/api/community/posts/${postId}/collect`, {}, {
    params: { username }
  });
  return response;
}

export async function uncollectPost(postId: number, username: string) {
  const response = await http.delete<ApiEnvelope<void>>(`/api/community/posts/${postId}/collect`, {
    params: { username }
  });
  return response;
}

export async function isCollected(postId: number, username: string) {
  const response = await http.get<ApiEnvelope<boolean>>(`/api/community/posts/${postId}/collect`, {
    params: { username }
  });
  return response;
}

export async function getCollectedPosts(username: string) {
  const response = await http.get<ApiEnvelope<any[]>>(`/api/community/collections`, {
    params: { username }
  });
  return response;
}

// 认证相关API
export async function login(username: string, password: string) {
  const { data } = await http.post<ApiEnvelope<any>>('/api/auth/login', { username, password });
  return data;
}

export async function register(username: string, password: string, email: string) {
  const { data } = await http.post<ApiEnvelope<any>>('/api/auth/register', { username, password, email });
  return data;
}

export async function logout() {
  const token = localStorage.getItem('token');
  const { data } = await http.post<ApiEnvelope<void>>('/api/auth/logout', {}, {
    headers: {
      Authorization: `Bearer ${token}`
    }
  });
  return data;
}


