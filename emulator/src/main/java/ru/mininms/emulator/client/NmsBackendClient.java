package ru.mininms.emulator.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import ru.mininms.emulator.config.DeviceConfig;

import java.util.List;

@Component
public class NmsBackendClient {

    private final WebClient webClient;

    public NmsBackendClient(@Value("${nms.backend.url:http://localhost:8080}") String backendUrl) {
        this.webClient = WebClient.create(backendUrl);
    }
    public List<DeviceConfig> fetchDevices() {
        return webClient.get()
            .uri("/api/emulator/config")
            .retrieve()
            .bodyToMono(new ParameterizedTypeReference<EmulatorConfigResponse>() {})
            .map(EmulatorConfigResponse::getDevices)
            .block();
    }

    public static class EmulatorConfigResponse {
        private List<DeviceConfig> devices;
        public List<DeviceConfig> getDevices() { return devices; }
        public void setDevices(List<DeviceConfig> devices) { this.devices = devices; }
    }
}
