import { createRouter, createWebHistory } from 'vue-router'
import Login from '../components/Login.vue'
import AdminDashboard from '../components/AdminDashboard.vue'
import CompanyDashboard from '../components/CompanyDashboard.vue'
import UserDashboard from '../components/UserDashboard.vue'
import JobSearch from '../components/JobSearch.vue'
import JobsPage from '../components/JobsPage.vue'
import AboutPage from '../components/AboutPage.vue'
import ContactPage from '../components/ContactPage.vue'
import CompanySearch from '../components/CompanySearch.vue'
import JobDetail from '../components/JobDetail.vue'
import UserProfile from '../components/UserProfile.vue'
import CompanyDetail from '../components/CompanyDetail.vue'
import MyFavorites from '../components/MyFavorites.vue'
import MyResume from '../components/MyResume.vue'
import CreateResume from '../components/CreateResume.vue'
import PreviewResume from '../components/PreviewResume.vue'
import MyDeliveries from '../components/MyDeliveries.vue'
import AIChat from '../components/AIChat.vue'
import MessageCenter from '../components/MessageCenter.vue'
import Chat from '../components/Chat.vue'
import MyFeedbacks from '../components/MyFeedbacks.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: AdminDashboard
  },
  {
    path: '/company',
    name: 'CompanyDashboard',
    component: CompanyDashboard
  },
  {
    path: '/user',
    name: 'UserDashboard',
    component: UserDashboard
  },
  {
    path: '/profile',
    name: 'UserProfile',
    component: UserProfile
  },
  {
    path: '/job-search',
    name: 'JobSearch',
    component: JobSearch
  },
  {
    path: '/jobs',
    name: 'JobsPage',
    component: JobsPage
  },
  {
    path: '/about',
    name: 'AboutPage',
    component: AboutPage
  },
  {
    path: '/contact',
    name: 'ContactPage',
    component: ContactPage
  },
  {
    path: '/company-search',
    name: 'CompanySearch',
    component: CompanySearch
  },
  {
    path: '/job/:id',
    name: 'JobDetail',
    component: JobDetail
  },
  {
    path: '/company/:id',
    name: 'CompanyDetail',
    component: CompanyDetail
  },
  {
    path: '/my-favorites',
    name: 'MyFavorites',
    component: MyFavorites
  },
  {
    path: '/my-resume',
    name: 'MyResume',
    component: MyResume
  },
  {
    path: '/create-resume',
    name: 'CreateResume',
    component: CreateResume
  },
  {
    path: '/edit-resume/:id',
    name: 'EditResume',
    component: CreateResume
  },
  {
    path: '/preview-resume/:id',
    name: 'PreviewResume',
    component: PreviewResume
  },
  {
    path: '/my-deliveries',
    name: 'MyDeliveries',
    component: MyDeliveries
  },
  {
    path: '/message-center',
    name: 'MessageCenter',
    component: MessageCenter
  },
  {
    path: '/chat',
    name: 'Chat',
    component: Chat
  },
  {
    path: '/ai-chat',
    name: 'AIChat',
    component: AIChat
  },
  {
    path: '/my-feedbacks',
    name: 'MyFeedbacks',
    component: MyFeedbacks
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router