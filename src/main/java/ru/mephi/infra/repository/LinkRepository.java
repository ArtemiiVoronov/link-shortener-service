package ru.mephi.infra.repository;

import ru.mephi.core.model.Link;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LinkRepository {
    void save(Link link);
    Optional<Link> findByShortCode(String shortCode);
    List<Link> findByOwnerId(UUID ownerId);
    List<Link> findAll();
    void deleteByShortCode(String shortCode);
    void deleteExpired();
    boolean existsByShortCode(String shortCode);
}