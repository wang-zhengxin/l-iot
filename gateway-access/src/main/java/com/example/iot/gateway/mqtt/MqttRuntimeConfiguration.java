package com.example.iot.gateway.mqtt;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqttRuntimeConfiguration {
    @Bean(name = "mqttGatewayRuntime")
    MqttGatewayRuntime mqttGatewayRuntime(
        MqttGatewayInitializer mqttGatewayInitializer,
        @org.springframework.beans.factory.annotation.Value("${gateway.mqtt.tcp-port}") int tcpPort,
        @org.springframework.beans.factory.annotation.Value("${gateway.mqtt.runtime.auto-start:false}") boolean autoStart
    ) {
        return new MqttGatewayRuntime(mqttGatewayInitializer, tcpPort, autoStart);
    }

    @Bean
    SmartInitializingSingleton mqttGatewayRuntimeStarter(MqttGatewayRuntime mqttGatewayRuntime) {
        return mqttGatewayRuntime::start;
    }
}
