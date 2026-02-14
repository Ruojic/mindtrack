import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import EpisodeForm from '../views/EpisodeForm.vue'
import Timeline from '../views/Timeline.vue'
import Analysis from '../views/Analysis.vue'
import Patients from '../views/Patients.vue'
import Tags from '../views/Tags.vue'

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
    path: '/app',
    component: Layout,
    children: [
      {
        path: '',
        redirect: '/app/timeline'
      },
      {
        path: 'patients',
        name: 'Patients',
        component: Patients
      },
      {
        path: 'tags',
        name: 'Tags',
        component: Tags
      },
      {
        path: 'episode/new',
        name: 'NewEpisode',
        component: EpisodeForm
      },
      {
        path: 'episode/edit/:id',
        name: 'EditEpisode',
        component: EpisodeForm
      },
      {
        path: 'timeline',
        name: 'Timeline',
        component: Timeline
      },
      {
        path: 'analysis',
        name: 'Analysis',
        component: Analysis
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
