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

export async function aiChat(message: string, history: Array<{ role: string; content: string }> = []) {
  const { data } = await http.post<ApiEnvelope<{ reply: string }>>("/api/ai/chat", { message, history });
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
