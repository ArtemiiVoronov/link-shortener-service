package ru.mephi.core.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Link {
    private final String originalUrl;
    private final String shortCode;
    private final UUID ownerId;
    private final int maxClicks;
    private final LocalDateTime expiresAt;

    private int currentClicks;

    @JsonCreator
    public Link(
            @JsonProperty("originalUrl") String originalUrl,
            @JsonProperty("shortCode") String shortCode,
            @JsonProperty("ownerId") UUID ownerId,
            @JsonProperty("maxClicks") int maxClicks,
            @JsonProperty("expiresAt") LocalDateTime expiresAt,
            @JsonProperty("currentClicks") int currentClicks) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.ownerId = ownerId;
        this.maxClicks = maxClicks;
        this.expiresAt = expiresAt;
        this.currentClicks = currentClicks;
    }

    public Link(String originalUrl, String shortCode, UUID ownerId, int maxClicks, LocalDateTime expiresAt) {
        this(originalUrl, shortCode, ownerId, maxClicks, expiresAt, 0);
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public int getMaxClicks() {
        return maxClicks;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public int getCurrentClicks() {
        return currentClicks;
    }

    public void incrementClicks() {
        this.currentClicks++;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isLimitReached() {
        return currentClicks >= maxClicks;
    }

    public boolean isAvailable() {
        return !isExpired() && !isLimitReached();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Link link = (Link) o;
        return Objects.equals(shortCode, link.shortCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shortCode);
    }
}