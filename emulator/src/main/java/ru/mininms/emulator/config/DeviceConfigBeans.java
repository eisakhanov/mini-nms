package ru.mininms.emulator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.mininms.emulator.client.NmsBackendClient;

import java.util.List;

@Configuration
public class DeviceConfigBeans {

    @Bean
    public List<DeviceConfig> devices(NmsBackendClient client) {
        return client.fetchDevices();
    }
}
