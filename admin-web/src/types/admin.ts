export interface CommandRequest {
  productKey: string
  deviceId: string
  commandName: string
  payload: Record<string, unknown>
}

export interface DeviceSummaryView {
  productKey: string
  deviceId: string
  status: string
  enabled: boolean
}

export interface CommandSummaryView {
  commandId: string
  deviceId: string
  commandName: string
  status: string
  failureReason: string | null
}

export interface AlertSummaryView {
  alertId: string
  deviceId: string
  alertCode: string
  status: string
  message: string
}

export interface TraceSummaryView {
  traceId: string
  deviceId: string
  eventType: string
  eventCode: string
}

export interface AnalyticsSummaryView {
  onlineStats: {
    onlineCount: number
    totalDevices: number
  }
  alertStats: {
    openAlerts: number
    totalAlerts: number
  }
}
