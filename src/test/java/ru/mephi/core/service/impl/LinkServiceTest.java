package ru.mephi.core.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mephi.core.model.Link;
import ru.mephi.core.service.LinkService;
import ru.mephi.infra.repository.impl.InMemoryLinkRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {

    private LinkService linkService;
    private InMemoryLinkRepository repository;
    private UUID testUser;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLinkRepository();
        linkService = new LinkServiceImpl(repository);
        testUser = UUID.randomUUID();
    }

    @Test
    void testCreateShortLink() {
        Link link = linkService.createShortLink("https://example.com", testUser, 5, 1);
        assertNotNull(link);
        assertEquals("https://example.com", link.getOriginalUrl());
        assertTrue(repository.existsByShortCode(link.getShortCode()));
    }

    @Test
    void testUniqueShortCodesForDifferentUsers() {
        Link link1 = linkService.createShortLink("https://google.com", testUser, 10, 24);
        Link link2 = linkService.createShortLink("https://google.com", UUID.randomUUID(), 10, 24);

        assertNotEquals(link1.getShortCode(), link2.getShortCode(), "Коды должны быть уникальными");
    }

    @Test
    void testLimitReachedThrowsException() {
        Link link = linkService.createShortLink("https://test.com", testUser, 1, 1);

        linkService.getLinkByShortCode(link.getShortCode());

        assertThrows(IllegalStateException.class, () -> {
            linkService.getLinkByShortCode(link.getShortCode());
        });
    }

    @Test
    void testUpdateLimitOnlyByOwner() {
        Link link = linkService.createShortLink("https://test.com", testUser, 5, 1);
        UUID anotherUser = UUID.randomUUID();

        assertThrows(SecurityException.class, () -> {
            linkService.updateLinkLimit(link.getShortCode(), anotherUser, 10);
        });

        assertDoesNotThrow(() -> {
            linkService.updateLinkLimit(link.getShortCode(), testUser, 10);
        });
    }

    @Test
    void testDeleteOnlyByOwner() {
        Link link = linkService.createShortLink("https://test.com", testUser, 5, 1);

        assertThrows(SecurityException.class, () -> {
            linkService.deleteLink(link.getShortCode(), UUID.randomUUID());
        });
    }
}