package com.hidenseek.hide_n_seek_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.location")
public class LocationProperties {
    private Duration maxAge = Duration.ofSeconds(10);
    private double maxAccuracyMeters = 30;
    private double maxSpeedMetersPerSecond = 12;

    public Duration getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(Duration value) {
        maxAge = value;
    }

    public double getMaxAccuracyMeters() {
        return maxAccuracyMeters;
    }

    public void setMaxAccuracyMeters(double value) {
        maxAccuracyMeters = value;
    }

    public double getMaxSpeedMetersPerSecond() {
        return maxSpeedMetersPerSecond;
    }

    public void setMaxSpeedMetersPerSecond(double value) {
        maxSpeedMetersPerSecond = value;
    }
}
