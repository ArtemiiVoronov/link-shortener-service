package ru.mephi.infra.repository.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.mephi.core.model.Link;
import ru.mephi.infra.repository.LinkRepository;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryLinkRepository implements LinkRepository {

    private final Map<String, Link> storage = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    private final String filePath = "data/links.json";

    public InMemoryLinkRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        loadFromFile();
    }

    @Override
    public void save(Link link) {
        storage.put(link.getShortCode(), link);
    }

    @Override
    public Optional<Link> findByShortCode(String shortCode) {
        return Optional.ofNullable(storage.get(shortCode));
    }

    @Override
    public List<Link> findByOwnerId(UUID ownerId) {
        return storage.values().stream()
                .filter(link -> link.getOwnerId().equals(ownerId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Link> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public void deleteByShortCode(String shortCode) {
        storage.remove(shortCode);
    }

    @Override
    public void deleteExpired() {
        storage.values().removeIf(Link::isExpired);
    }

    @Override
    public boolean existsByShortCode(String shortCode) {
        return storage.containsKey(shortCode);
    }

    public void saveToFile() {
        try {
            File file = new File(filePath);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            LinkDataWrapper wrapper = new LinkDataWrapper(List.copyOf(storage.values()));
            objectMapper.writeValue(file, wrapper);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении в файл: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(filePath);
        if (file.exists()) {
            try {
                LinkDataWrapper wrapper = objectMapper.readValue(file, LinkDataWrapper.class);
                if (wrapper != null && wrapper.getLinks() != null) {
                    for (Link link : wrapper.getLinks()) {
                        storage.put(link.getShortCode(), link);
                    }
                }
            } catch (IOException e) {
                System.err.println("Ошибка при загрузке из файла: " + e.getMessage());
            }
        }
    }
}