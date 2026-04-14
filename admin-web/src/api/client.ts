import axios from 'axios'

const client = axios.create({
  baseURL: '/api/admin'
})

export default client
