package com.hcmute.webshop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.media")
public class MediaProperties {
    private String uploadDir = "media-uploads";
}
