import test from 'node:test';
import assert from 'node:assert/strict';
import { buildConfig, buildPublishTopic, buildPayload, shouldEmitAlert } from '../src/probeSimulator.js';

test('buildConfig reads mqtt probe settings from environment', () => {
  const config = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-001',
    DEVICE_SECRET: 'demo-secret-probe-001',
    PROBE_KIND: 'temp',
    REPORT_INTERVAL_MS: '1500',
    MQTT_HOST: 'gateway-access',
    MQTT_PORT: '1883'
  });

  assert.equal(config.protocol, 'mqtt');
  assert.equal(config.productKey, 'PROBE-DEMO');
  assert.equal(config.deviceId, 'probe-001');
  assert.equal(config.deviceSecret, 'demo-secret-probe-001');
  assert.equal(config.probeKind, 'temp');
  assert.equal(config.reportIntervalMs, 1500);
  assert.equal(config.mqttHost, 'gateway-access');
  assert.equal(config.mqttPort, 1883);
});

test('buildPublishTopic uses property report topic for periodic telemetry', () => {
  const config = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-001',
    DEVICE_SECRET: 'demo-secret-probe-001',
    PROBE_KIND: 'temp',
    REPORT_INTERVAL_MS: '1500'
  });

  assert.equal(buildPublishTopic(config, false), '/sys/PROBE-DEMO/probe-001/property/report');
});

test('buildPublishTopic uses event report topic for alert probe messages', () => {
  const config = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-003',
    DEVICE_SECRET: 'demo-secret-probe-003',
    PROBE_KIND: 'latency',
    REPORT_INTERVAL_MS: '1500'
  });

  assert.equal(buildPublishTopic(config, true), '/sys/PROBE-DEMO/probe-003/event/report');
});

test('buildPayload emits temperature telemetry for normal temp probe reports', () => {
  const config = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-001',
    DEVICE_SECRET: 'demo-secret-probe-001',
    PROBE_KIND: 'temp',
    REPORT_INTERVAL_MS: '1500'
  });

  assert.match(buildPayload(config, false), /^temperature=\d+\.\d$/);
});

test('buildPayload emits battery telemetry for power probe reports', () => {
  const config = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-002',
    DEVICE_SECRET: 'demo-secret-probe-002',
    PROBE_KIND: 'power',
    REPORT_INTERVAL_MS: '1500'
  });

  assert.match(buildPayload(config, false), /^battery=\d+$/);
});

test('buildPayload emits OFFLINE event text for alert reports so admin alerts open', () => {
  const config = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-003',
    DEVICE_SECRET: 'demo-secret-probe-003',
    PROBE_KIND: 'latency',
    REPORT_INTERVAL_MS: '1500'
  });

  assert.equal(buildPayload(config, true), 'event=OFFLINE');
});

test('shouldEmitAlert only returns true for latency probe on alert ticks', () => {
  const tempConfig = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-001',
    DEVICE_SECRET: 'demo-secret-probe-001',
    PROBE_KIND: 'temp',
    REPORT_INTERVAL_MS: '1500'
  });
  const latencyConfig = buildConfig({
    PROTOCOL: 'mqtt',
    PRODUCT_KEY: 'PROBE-DEMO',
    DEVICE_ID: 'probe-003',
    DEVICE_SECRET: 'demo-secret-probe-003',
    PROBE_KIND: 'latency',
    REPORT_INTERVAL_MS: '1500'
  });

  assert.equal(shouldEmitAlert(tempConfig, 6), false);
  assert.equal(shouldEmitAlert(latencyConfig, 5), true);
  assert.equal(shouldEmitAlert(latencyConfig, 4), false);
});
