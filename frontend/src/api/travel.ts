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
};

export async function aiChat(message: string) {
  const { data } = await http.post<ApiEnvelope<{ reply: string }>>("/api/ai/chat", { message });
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

export async function generatePost(data: {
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

