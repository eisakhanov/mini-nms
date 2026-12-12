package ru.mininms.emulator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.mininms.emulator.snmp.OidMapper;

import java.util.List;

@Configuration
public class EmulatorConfig {

    @Bean
    public OidMapper oidMapper(EmulatorProperties properties, List<DeviceConfig> devices) {
        return new OidMapper(properties.getSnmp().getBaseOid(), devices);
    }
}
