package com.hidenseek.hide_n_seek_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.game")
public class GameProperties {
    private Duration hidingDuration = Duration.ofSeconds(120);
    private Duration zoneShrinkInterval = Duration.ofSeconds(180);
    private double initialZoneRadiusMeters = 600;
    private double finalZoneRadiusMeters = 80;
    private double zoneShrinkFraction = 0.30;
    private Duration finalCountdownDuration = Duration.ofSeconds(120);
    private double catchProximityMeters = 15;
    private Duration zoneWarningLeadTime = Duration.ofSeconds(30);
    private Duration reconnectGracePeriod = Duration.ofSeconds(60);

    public Duration getHidingDuration() {
        return hidingDuration;
    }

    public void setHidingDuration(Duration value) {
        hidingDuration = value;
    }

    public Duration getZoneShrinkInterval() {
        return zoneShrinkInterval;
    }

    public void setZoneShrinkInterval(Duration value) {
        zoneShrinkInterval = value;
    }

    public double getInitialZoneRadiusMeters() {
        return initialZoneRadiusMeters;
    }

    public void setInitialZoneRadiusMeters(double value) {
        initialZoneRadiusMeters = value;
    }

    public double getFinalZoneRadiusMeters() {
        return finalZoneRadiusMeters;
    }

    public void setFinalZoneRadiusMeters(double value) {
        finalZoneRadiusMeters = value;
    }

    public double getZoneShrinkFraction() {
        return zoneShrinkFraction;
    }

    public void setZoneShrinkFraction(double value) {
        zoneShrinkFraction = value;
    }

    public Duration getFinalCountdownDuration() {
        return finalCountdownDuration;
    }

    public void setFinalCountdownDuration(Duration value) {
        finalCountdownDuration = value;
    }

    public double getCatchProximityMeters() {
        return catchProximityMeters;
    }

    public void setCatchProximityMeters(double value) {
        catchProximityMeters = value;
    }

    public Duration getZoneWarningLeadTime() {
        return zoneWarningLeadTime;
    }

    public void setZoneWarningLeadTime(Duration value) {
        zoneWarningLeadTime = value;
    }

    public Duration getReconnectGracePeriod() {
        return reconnectGracePeriod;
    }

    public void setReconnectGracePeriod(Duration value) {
        reconnectGracePeriod = value;
    }
}
