import client from './client'
import type {
  AlertSummaryView,
  AnalyticsSummaryView,
  CommandRequest,
  CommandSummaryView,
  DeviceSummaryView,
  TraceSummaryView,
} from '../types/admin'

export const listDevices = async () => (await client.get<DeviceSummaryView[]>('/devices')).data
export const createCommand = async (request: CommandRequest) => (await client.post<CommandSummaryView>('/commands', request)).data
export const listCommands = async () => (await client.get<CommandSummaryView[]>('/commands')).data
export const listAlerts = async () => (await client.get<AlertSummaryView[]>('/alerts')).data
export const listTraces = async () => (await client.get<TraceSummaryView[]>('/traces')).data
export const fetchSummary = async () => (await client.get<AnalyticsSummaryView>('/summary')).data
