package ru.mephi.core.service.impl;

import ru.mephi.config.AppConfig;
import ru.mephi.core.model.Link;
import ru.mephi.core.service.LinkService;
import ru.mephi.infra.repository.LinkRepository;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class LinkServiceImpl implements LinkService {

    private final LinkRepository linkRepository;
    private final AppConfig config;
    private final SecureRandom random = new SecureRandom();
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public LinkServiceImpl(LinkRepository linkRepository) {
        this.linkRepository = linkRepository;
        this.config = AppConfig.getInstance();
    }

    @Override
    public Link createShortLink(String originalUrl, UUID ownerId, int maxClicks, int ttlHours) {
        linkRepository.deleteExpired();

        String shortCode = generateUniqueCode(ownerId, originalUrl);

        int finalMaxClicks = maxClicks > 0 ? maxClicks : config.getDefaultMaxClicks();
        int finalTtlHours = ttlHours > 0 ? ttlHours : config.getDefaultTtlHours();

        LocalDateTime expiresAt = LocalDateTime.now().plusHours(finalTtlHours);

        Link link = new Link(originalUrl, shortCode, ownerId, finalMaxClicks, expiresAt);
        linkRepository.save(link);
        return link;
    }

    @Override
    public Link getLinkByShortCode(String shortCode) {
        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Ссылка не найдена"));

        if (!link.isAvailable()) {
            throw new IllegalStateException("Ссылка недоступна (истек срок или достигнут лимит переходов)");
        }

        link.incrementClicks();
        linkRepository.save(link);
        return link;
    }

    @Override
    public List<Link> getUserLinks(UUID ownerId) {
        return linkRepository.findByOwnerId(ownerId);
    }

    @Override
    public void updateLinkLimit(String shortCode, UUID ownerId, int newMaxClicks) {
        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Ссылка не найдена"));

        if (!link.getOwnerId().equals(ownerId)) {
            throw new SecurityException("Нет прав на редактирование этой ссылки");
        }

        Link updatedLink = new Link(
                link.getOriginalUrl(),
                link.getShortCode(),
                link.getOwnerId(),
                newMaxClicks,
                link.getExpiresAt(),
                link.getCurrentClicks()
        );
        linkRepository.save(updatedLink);
    }

    @Override
    public void deleteLink(String shortCode, UUID ownerId) {
        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Ссылка не найдена"));

        if (!link.getOwnerId().equals(ownerId)) {
            throw new SecurityException("Нет прав на удаление этой ссылки");
        }

        linkRepository.deleteByShortCode(shortCode);
    }

    @Override
    public boolean isLinkAvailable(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .map(Link::isAvailable)
                .orElse(false);
    }

    private String generateUniqueCode(UUID ownerId, String originalUrl) {
        int length = config.getShortCodeLength();
        while (true) {
            StringBuilder sb = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            String code = sb.toString();

            if (!linkRepository.existsByShortCode(code)) {
                return code;
            }
        }
    }
}