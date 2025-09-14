package com.example.proxymultimedia.conf;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Getter
@Configuration
@PropertySource("classpath:config.properties")
@ConfigurationProperties(prefix = "system")
public class ConfigProperties {

    private Long maxImageSize; // en MB
    private Long maxVideoSize;

    public Long getMaxImageSize() { return this.maxImageSizeBytes(); }

    public Long getMaxVideoSize() { return maxVideoSizeBytes(); }

    public Long maxImageSizeBytes() { return maxImageSize * 1024 * 1024; }
    public Long maxVideoSizeBytes() { return maxVideoSize * 1024 * 1024; }

    @PostConstruct
    public void init() {
        System.out.println("Max image size: " + maxImageSize + " MB");
        System.out.println("Max video size: " + maxVideoSize + " MB");
    }
}
