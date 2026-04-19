import { http, type ApiEnvelope } from "./http";

// 热门景点类型
export type Attraction = {
  id: number;
  name: string;
  description: string | null;
  ticketPrice: number | null;
  bookingNote: string | null;
  crowdLevel: string;
  address: string | null;
  longitude: number | null;
  latitude: number | null;
  openTime: string | null;
};

// 全部景点类型
export type AllAttraction = {
  id: number;
  gaodeId: string;
  name: string;
  type: string;
  address: string;
  district: string;
  longitude: number;
  latitude: number;
  tel: string;
  ticketPrice: string;
  openTime: string;
  description: string;
};

// 人流状态类型
export type TrafficStatus = {
  id: number;
  name: string;
  address: string;
  district: string;
  longitude: number;
  latitude: number;
  status: string;        // 1=畅通, 2=缓行, 3=拥堵, 4=严重拥堵
  congestion: number | null;
  speed: number | null;
  description: string;
  hasTrafficData: boolean;
};

// ==================== 热门景点接口 ====================

// 获取热门景点列表
export async function fetchHotAttractions() {
  const { data } = await http.get<ApiEnvelope<Attraction[]>>("/api/attractions/hot");
  return data;
}

// 获取热门景点详情
export async function fetchAttractionDetail(id: number) {
  const { data } = await http.get<ApiEnvelope<Attraction>>(`/api/attractions/hot/${id}`);
  return data;
}

// ==================== 全部景点接口 ====================

// 获取全部景点
export async function fetchAllAttractions() {
  const { data } = await http.get<ApiEnvelope<AllAttraction[]>>("/api/attractions/all");
  return data;
}

// 按区县查询景点
export async function fetchAttractionsByDistrict(district: string) {
  const { data } = await http.get<ApiEnvelope<AllAttraction[]>>("/api/attractions/all/district", {
    params: { district }
  });
  return data;
}

// 按名称搜索景点
export async function searchAttractionsByName(name: string) {
  const { data } = await http.get<ApiEnvelope<AllAttraction[]>>("/api/attractions/all/search", {
    params: { name }
  });
  return data;
}

// 根据ID获取景点详情
export async function fetchAttractionById(id: number) {
  const { data } = await http.get<ApiEnvelope<AllAttraction>>(`/api/attractions/all/${id}`);
  return data;
}

// 获取热门景点详情
export async function fetchHotAttractionDetail(id: number) {
  const { data } = await http.get<ApiEnvelope<Attraction>>(`/api/attractions/hot/${id}`);
  return data;
}

// ==================== 人流状态接口 ====================

// 获取热门景点人流状态
export async function fetchHotAttractionsTraffic() {
  const { data } = await http.get<ApiEnvelope<TrafficStatus[]>>("/api/attractions/all/hot/traffic");
  return data;
}

// 按区县查询景点人流状态
export async function fetchTrafficByDistrict(district: string) {
  const { data } = await http.get<ApiEnvelope<TrafficStatus[]>>("/api/attractions/all/traffic/district", {
    params: { district }
  });
  return data;
}

// 按名称搜索景点人流状态
export async function searchTrafficByName(name: string) {
  const { data } = await http.get<ApiEnvelope<TrafficStatus[]>>("/api/attractions/all/traffic/search", {
    params: { name }
  });
  return data;
}

// ==================== 原有接口 ====================

export type ItineraryActivity = {
  time: string;
  activity: string;
  description: string;
};

export type ItineraryDay = {
  day: number;
  activities: ItineraryActivity[];
  weather: string;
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

export async function aiChat(message: string, history: Array<{ role: string; content: string }> = []) {
  const { data } = await http.post<ApiEnvelope<{ reply: string }>>("/api/ai/chat", { message, history });
  return data;
}

export async function generateItinerary(data: {
  days: number;
  people: number;
  budget: string;
  interests: string[];
  startDate: string;
  preferences?: string[];
  specialNeeds?: string[];
  existingItinerary?: any[];
}) {
  const { data: itinerary } = await http.post<ApiEnvelope<{ days: ItineraryDay[] }>> ("/api/itinerary/generate", data);
  return itinerary;
}

export async function generateSocialPost(data: {
  topic: string;
  platform: string;
  style: string;
  length: string;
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

export async function optimizeCommunityPost(content: string) {
  const response = await http.post<ApiEnvelope<{ optimizedContent: string }>> ("/api/community/posts/optimize", {
    content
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

export async function getUserInfo() {
  const { data } = await http.get<ApiEnvelope<any>>('/api/auth/userinfo');
  return data;
}

// 个人中心相关API
export async function getMyPosts() {
  const username = localStorage.getItem('username');
  if (!username) {
    throw new Error('用户未登录');
  }
  const { data } = await http.get<ApiEnvelope<any[]>>('/api/user/posts', {
    params: { username }
  });
  return data;
}

export async function deletePost(postId: number) {
  const username = localStorage.getItem('username');
  if (!username) {
    throw new Error('用户未登录');
  }
  const { data } = await http.delete<ApiEnvelope<void>>(`/api/user/posts/${postId}`, {
    params: { username }
  });
  return data;
}

export async function getMyCollections() {
  const username = localStorage.getItem('username');
  if (!username) {
    throw new Error('用户未登录');
  }
  const { data } = await http.get<ApiEnvelope<any[]>>('/api/user/collections', {
    params: { username }
  });
  return data;
}

export async function removeCollection(postId: number) {
  const username = localStorage.getItem('username');
  if (!username) {
    throw new Error('用户未登录');
  }
  const { data } = await http.delete<ApiEnvelope<void>>(`/api/user/collections/${postId}`, {
    params: { username }
  });
  return data;
}

export async function getPerformances(params?: {
  category?: string;
  keyword?: string;
  startTime?: string;
  endTime?: string;
  sortBy?: string;
  sortOrder?: string;
}) {
  const { data } = await http.get<ApiEnvelope<Performance[]>>("/api/performances", { params });
  return data;
}

export async function getPerformanceById(id: number) {
  const { data } = await http.get<ApiEnvelope<Performance>>(`/api/performances/${id}`);
  return data;
}

export async function searchPerformances(keyword: string) {
  const { data } = await http.get<ApiEnvelope<Performance[]>>("/api/performances/search", {
    params: { keyword }
  });
  return data;
}

export async function getPerformancesByCategory(category: string) {
  const { data } = await http.get<ApiEnvelope<Performance[]>>(`/api/performances/category/${category}`);
  return data;
}

export type Museum = {
  id: number;
  name: string;
  address: string;
  contact: string | null;
  openingHours: string;
  ticketPrice: string | null;
  description: string | null;
  imageUrl: string | null;
  maxDailyVisitors: number;
  status: string;
  createdAt: string;
  updatedAt: string;
};

export type MuseumSchedule = {
  id: number;
  museumId: number;
  date: string;
  timeSlot: string;
  capacity: number;
  remaining: number;
  createdAt: string;
  updatedAt: string;
};

export type Reservation = {
  id: number;
  museumId: number;
  scheduleId: number;
  name: string;
  phone: string;
  idCard: string | null;
  visitors: number;
  reservationCode: string;
  status: string;
  createdAt: string;
  updatedAt: string;
};

export async function getMuseums() {
  const { data } = await http.get<ApiEnvelope<Museum[]>>("/api/museums");
  return data;
}

export async function getMuseumById(id: number) {
  const { data } = await http.get<ApiEnvelope<Museum>>(`/api/museums/${id}`);
  return data;
}

export async function getMuseumSchedules(museumId: number) {
  const { data } = await http.get<ApiEnvelope<MuseumSchedule[]>>(`/api/museums/schedules`, {
    params: { museumId }
  });
  return data;
}

export async function searchMuseums(keyword: string) {
  const { data } = await http.get<ApiEnvelope<Museum[]>>(`/api/museums/query`, {
    params: { keyword }
  });
  return data;
}

export async function createReservation(reservation: {
  museumId: number;
  scheduleId: number;
  name: string;
  phone: string;
  idCard: string;
  visitors: number;
}) {
  const { data } = await http.post<ApiEnvelope<Reservation>>("/api/reservations", reservation);
  return data;
}

// 缺失的类型定义
export type Performance = {
  id: number;
  title: string;
  category: string;
  venue: string;
  startTime: string;
  endTime: string;
  price: string;
  description: string;
  imageUrl: string;
  status: string;
  createdAt: string;
  updatedAt: string;
};

// 行程相关API
export type Itinerary = {
  id: number;
  name: string;
  days: number;
  people: number;
  budget: string;
  startDate: string;
  interests: string;
  preferences?: string;
  specialNeeds?: string;
  content: string;
  createdAt: string;
  updatedAt: string;
};

// 保存行程
export async function saveItinerary(name: string, data: {
  days: number;
  people: number;
  budget: string;
  interests: string[];
  startDate: string;
  preferences?: string[];
  specialNeeds?: string[];
  existingItinerary?: any[];
}) {
  const requestData={name,...data};
  const { data: itineraryId } = await http.post<ApiEnvelope<number>>('/api/itinerary/save', requestData);
  return itineraryId;
}

// 获取用户行程列表
export async function getUserItineraries() {
  const { data } = await http.get<ApiEnvelope<Itinerary[]>>('/api/itinerary/list');
  return data;
}

// 获取行程详情
export async function getItineraryDetails(id: number) {
  const { data } = await http.get<ApiEnvelope<{ days: ItineraryDay[] }>>(`/api/itinerary/${id}`);
  return data;
}