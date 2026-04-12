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

export async function fetchAttractions() {
  const { data } = await http.get<ApiEnvelope<Attraction[]>>("/api/attractions");
  return data;
}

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
  const { data: post } = await http.post<ApiEnvelope<{ title: string; content: string; imageUrl: string }>>('/api/ai/post', data);
  return post;
}

// 天气相关API
export async function getCurrentWeather(cityCode?: string) {
  const params = cityCode ? { cityCode } : {};
  const { data } = await http.get<ApiEnvelope<any>>('/api/weather/current', { params });
  return data;
}

export async function getWeatherForecast(cityCode?: string) {
  const params = cityCode ? { cityCode } : {};
  const { data } = await http.get<ApiEnvelope<any>>('/api/weather/forecast', { params });
  return data;
}

export async function getFullWeather(cityCode?: string) {
  const params = cityCode ? { cityCode } : {};
  const { data } = await http.get<ApiEnvelope<any>>('/api/weather/full', { params });
  return data;
}


