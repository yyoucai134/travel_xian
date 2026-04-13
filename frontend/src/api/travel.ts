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

export type Performance = {
  id: number;
  title: string;
  category: string;
  startTime: string;
  endTime: string | null;
  venue: string;
  venueAddress: string | null;
  priceRange: string | null;
  remainingTickets: number;
  ticketUrl: string | null;
  description: string | null;
  imageUrl: string | null;
  status: string;
  createdAt: string;
  updatedAt: string;
};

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


