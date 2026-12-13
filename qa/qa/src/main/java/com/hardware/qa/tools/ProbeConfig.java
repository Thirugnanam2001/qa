package com.hardware.qa.tools;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProbeConfig {

    @Bean
    public SystemProbe systemProbe() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return new WindowsProbe();
        }
        return new LinuxProbe();
    }
}