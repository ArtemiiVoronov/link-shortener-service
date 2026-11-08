package ru.mephi.core.service;

import ru.mephi.core.model.Link;

import java.util.List;
import java.util.UUID;

public interface LinkService {
    Link createShortLink(String originalUrl, UUID ownerId, int maxClicks, int ttlHours);
    Link getLinkByShortCode(String shortCode);
    List<Link> getUserLinks(UUID ownerId);
    void updateLinkLimit(String shortCode, UUID ownerId, int newMaxClicks);
    void deleteLink(String shortCode, UUID ownerId);
    boolean isLinkAvailable(String shortCode);
}