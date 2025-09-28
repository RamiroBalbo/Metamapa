package com.example.multimediaproxy.conf;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DataSizeUnit;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.util.unit.DataSize;

import static org.springframework.util.unit.DataUnit.MEGABYTES;

@Getter
@Setter
@Configuration
@PropertySource("classpath:config.properties")
@ConfigurationProperties(prefix = "system")
public class ConfigProperties {

    // Guardamos como DataSize y bindemos en MB para escribir "10" en properties
    private Long maxImageSize; // valor en MB en .properties

    private Long maxVideoSize; // valor en MB en .properties

    // Getters de uso en BYTES (no rompen getters JavaBean estándar)
    public long getMaxImageSizeBytes() {
        return this.maxImageSize * 1024 * 1024;
    }

    public long getMaxVideoSizeBytes() {
        return this.maxVideoSize * 1024 * 1024;
    }

    @PostConstruct
    public void init() {
        long imgMb = maxImageSize;
        long vidMb = maxVideoSize;
        if (imgMb <= 0) throw new IllegalArgumentException("system.max-image-size debe ser > 0 (MB)");
        if (vidMb <= 0) throw new IllegalArgumentException("system.max-video-size debe ser > 0 (MB)");
        System.out.println("Max image size: " + imgMb + " MB");
        System.out.println("Max video size: " + vidMb + " MB");
    }
}
