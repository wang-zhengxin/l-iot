import client from './client'

export const listDevices = () => client.get('/devices')
export const listCommands = () => client.get('/commands')
export const listAlerts = () => client.get('/alerts')
export const listTraces = () => client.get('/traces')
