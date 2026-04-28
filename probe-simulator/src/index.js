import mqtt from 'mqtt';
import { buildConfig, buildPayload, buildPublishTopic, shouldEmitAlert } from './probeSimulator.js';

const config = buildConfig(process.env);
const client = mqtt.connect(`mqtt://${config.mqttHost}:${config.mqttPort}`, {
  clientId: `${config.deviceId}-sim`,
  username: `${config.productKey}:${config.deviceId}`,
  password: config.deviceSecret,
  reconnectPeriod: 1000
});

client.on('connect', () => {
  console.log(`connected ${config.deviceId}`);
  client.subscribe(`/sys/${config.productKey}/${config.deviceId}/command/#`, { qos: 0 }, (error) => {
    if (error) {
      console.error(error);
      process.exitCode = 1;
      return;
    }
    console.log(`subscribed ${config.deviceId} /sys/${config.productKey}/${config.deviceId}/command/#`);
  });
  let tick = 1;
  publishTick(tick++);
  setInterval(() => publishTick(tick++), config.reportIntervalMs);
});

client.on('message', (topic, payload) => {
  console.log(`received-command ${config.deviceId} ${topic} ${payload.toString()}`);
});

client.on('error', (error) => {
  console.error(error);
  process.exitCode = 1;
});

function publishTick(tick) {
  const alert = shouldEmitAlert(config, tick);
  const topic = buildPublishTopic(config, alert);
  const payload = buildPayload(config, alert);
  client.publish(topic, payload, { qos: 0 }, (error) => {
    if (error) {
      console.error(error);
      process.exitCode = 1;
      return;
    }
    console.log(`published ${config.deviceId} ${topic} ${payload}`);
  });
}
