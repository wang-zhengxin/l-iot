const DEFAULTS = {
  PROTOCOL: 'mqtt',
  PROBE_KIND: 'temp',
  REPORT_INTERVAL_MS: '5000',
  MQTT_HOST: 'gateway-access',
  MQTT_PORT: '1883'
};

export function buildConfig(env) {
  const merged = { ...DEFAULTS, ...env };
  return {
    protocol: merged.PROTOCOL,
    productKey: required(merged, 'PRODUCT_KEY'),
    deviceId: required(merged, 'DEVICE_ID'),
    deviceSecret: required(merged, 'DEVICE_SECRET'),
    probeKind: merged.PROBE_KIND,
    reportIntervalMs: Number.parseInt(merged.REPORT_INTERVAL_MS, 10),
    mqttHost: merged.MQTT_HOST,
    mqttPort: Number.parseInt(merged.MQTT_PORT, 10)
  };
}

export function buildPublishTopic(config, alert) {
  const suffix = alert ? 'event/report' : 'property/report';
  return `/sys/${config.productKey}/${config.deviceId}/${suffix}`;
}

export function buildPayload(config, alert) {
  if (alert) {
    return 'event=OFFLINE';
  }
  if (config.probeKind === 'power') {
    return `battery=${batteryLevel(config.deviceId)}`;
  }
  return `temperature=${temperatureValue(config.deviceId)}`;
}

export function shouldEmitAlert(config, tick) {
  return config.probeKind === 'latency' && tick > 0 && tick % 5 === 0;
}

function required(env, key) {
  const value = env[key];
  if (!value) {
    throw new Error(`MISSING_${key}`);
  }
  return value;
}

function temperatureValue(deviceId) {
  return (22 + stableOffset(deviceId) / 10).toFixed(1);
}

function batteryLevel(deviceId) {
  return 60 + stableOffset(deviceId);
}

function stableOffset(value) {
  return Array.from(value).reduce((sum, char) => sum + char.charCodeAt(0), 0) % 10;
}
