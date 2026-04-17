import { createRouter, createWebHistory } from "vue-router";
import HomeView from "../views/HomeView.vue";
import AttractionsView from "../views/AttractionsView.vue";
import AiDemoView from "../views/AiDemoView.vue";
import AttractionDetailView from "../views/AttractionDetailView.vue";
import CrowdStatusView from "../views/CrowdStatusView.vue";
import AiFoodRecognitionView from "../views/AiFoodRecognitionView.vue";
import SmartItineraryView from "../views/SmartItineraryView.vue";
import WeatherView from "../views/WeatherView.vue";
import FacilityView from "../views/FacilityView.vue";
import CulturalEventsView from "../views/CulturalEventsView.vue";
import FeedbackView from "../views/FeedbackView.vue";
import HotlineView from "../views/HotlineView.vue";
import CommunityView from "../views/CommunityView.vue";
import LoginView from "../views/LoginView.vue";
import RegisterView from "../views/RegisterView.vue";

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/", name: "home", component: HomeView },
    { path: "/attractions", name: "attractions", component: AttractionsView },
    { path: "/attraction-detail/:id", name: "attraction-detail", component: AttractionDetailView },
    { path: "/crowd-status", name: "crowd-status", component: CrowdStatusView },
    { path: "/ai-demo", name: "ai-demo", component: AiDemoView },
    { path: "/ai-food-recognition", name: "ai-food-recognition", component: AiFoodRecognitionView },
    { path: "/smart-itinerary", name: "smart-itinerary", component: SmartItineraryView },
    { path: "/weather", name: "weather", component: WeatherView },
    { path: "/nearby-facilities", name: "nearby-facilities", component: FacilityView },
    { path: "/cultural-events", name: "cultural-events", component: CulturalEventsView },
    { path: "/feedback", name: "feedback", component: FeedbackView },
    { path: "/hotline", name: "hotline", component: HotlineView },
    { path: "/community", name: "community", component: CommunityView },
    { path: "/login", name: "login", component: LoginView },
    { path: "/register", name: "register", component: RegisterView },
  ],
});
