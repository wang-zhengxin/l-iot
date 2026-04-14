import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from './components/AppLayout.vue'
import DeviceListView from './views/DeviceListView.vue'
import CommandListView from './views/CommandListView.vue'
import AlertListView from './views/AlertListView.vue'
import TraceListView from './views/TraceListView.vue'

const routes = [
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '', redirect: '/devices' },
      { path: 'devices', component: DeviceListView },
      { path: 'commands', component: CommandListView },
      { path: 'alerts', component: AlertListView },
      { path: 'traces', component: TraceListView }
    ]
  }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
