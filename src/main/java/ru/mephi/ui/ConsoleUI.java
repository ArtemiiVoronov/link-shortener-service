package ru.mephi.ui;

import ru.mephi.core.model.Link;
import ru.mephi.core.service.LinkService;
import ru.mephi.infra.repository.LinkRepository;
import ru.mephi.infra.repository.impl.InMemoryLinkRepository;

import java.awt.Desktop;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class ConsoleUI {

    private final LinkService linkService;
    private final LinkRepository linkRepository;
    private final InMemoryLinkRepository memoryRepository;
    private final Scanner scanner;
    private final UUID currentUserUuid;

    public ConsoleUI(LinkService linkService, LinkRepository linkRepository, InMemoryLinkRepository memoryRepository) {
        this.linkService = linkService;
        this.linkRepository = linkRepository;
        this.memoryRepository = memoryRepository;
        this.scanner = new Scanner(System.in);
        this.currentUserUuid = UUID.randomUUID();
        System.out.println("Ваш UUID для текущей сессии: " + currentUserUuid);
    }

    public void start() {
        System.out.println("Сервис сокращения ссылок запущен. Введите 'help' для списка команд.");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) continue;

            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();

            try {
                switch (command) {
                    case "help":
                        printHelp();
                        break;
                    case "create":
                        handleCreate(parts);
                        break;
                    case "list":
                        handleList();
                        break;
                    case "update-limit":
                        handleUpdateLimit(parts);
                        break;
                    case "delete":
                        handleDelete(parts);
                        break;
                    case "shortcode":
                        handleRedirect(parts);
                        break;
                    case "stats":
                        handleStats(parts);
                        break;
                    case "exit":
                        System.out.println("Сохранение данных и выход...");
                        memoryRepository.saveToFile();
                        return;
                    default:
                        System.out.println("Неизвестная команда. Введите 'help'.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Неверный формат числа. Введите целое число.");
            } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            memoryRepository.saveToFile();
        }
    }

    private void printHelp() {
        System.out.println("Доступные команды:");
        System.out.println("  create <url> [max_clicks] [ttl_hours] - создать короткую ссылку");
        System.out.println("  list - показать мои ссылки");
        System.out.println("  update-limit <short_code> <new_max_clicks> - изменить лимит переходов");
        System.out.println("  delete <short_code> - удалить ссылку");
        System.out.println("  shortcode <short_code> - перейти по короткой ссылке (имитация)");
        System.out.println("  stats <short_code> - показать статистику по ссылке");
        System.out.println("  exit - сохранить данные и выйти");
    }

    private void handleCreate(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Использование: create <url> [max_clicks] [ttl_hours]");
            return;
        }
        String url = parts[1];
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            System.out.println("Ошибка: URL должен начинаться с http:// или https://");
            return;
        }
        int maxClicks = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
        int ttlHours = parts.length > 3 ? Integer.parseInt(parts[3]) : 0;

        Link link = linkService.createShortLink(url, currentUserUuid, maxClicks, ttlHours);
        System.out.println("Ссылка создана: " + link.getShortCode() + " -> " + link.getOriginalUrl());
        System.out.println("Истекает: " + link.getExpiresAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    private void handleList() {
        List<Link> links = linkService.getUserLinks(currentUserUuid);
        if (links.isEmpty()) {
            System.out.println("У вас пока нет ссылок.");
            return;
        }
        System.out.println("Ваши ссылки:");
        for (Link link : links) {
            System.out.printf("  [%s] -> %s | Клики: %d/%d | Доступна: %s\n",
                    link.getShortCode(),
                    link.getOriginalUrl(),
                    link.getCurrentClicks(),
                    link.getMaxClicks(),
                    link.isAvailable() ? "Да" : "Нет");
        }
    }

    private void handleUpdateLimit(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Использование: update-limit <short_code> <new_max_clicks>");
            return;
        }
        String shortCode = parts[1];
        int newLimit = Integer.parseInt(parts[2]);
        linkService.updateLinkLimit(shortCode, currentUserUuid, newLimit);
        System.out.println("Лимит обновлен.");
    }

    private void handleDelete(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Использование: delete <short_code>");
            return;
        }
        linkService.deleteLink(parts[1], currentUserUuid);
        System.out.println("Ссылка удалена.");
    }

    private void handleRedirect(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Использование: shortcode <short_code>");
            return;
        }
        Link link = linkService.getLinkByShortCode(parts[1]);
        System.out.println("Перенаправление на: " + link.getOriginalUrl());

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(link.getOriginalUrl()));
            } else {
                System.out.println("(Автоматическое открытие браузера не поддерживается системой)");
            }
        } catch (Exception e) {
            System.out.println("Не удалось открыть браузер: " + e.getMessage());
        }
    }

    private void handleStats(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Использование: stats <short_code>");
            return;
        }
        linkRepository.findByShortCode(parts[1]).ifPresentOrElse(
                link -> {
                    System.out.println("Статистика для " + link.getShortCode() + ":");
                    System.out.println("  Оригинал: " + link.getOriginalUrl());
                    System.out.println("  Клики: " + link.getCurrentClicks() + " / " + link.getMaxClicks());
                    System.out.println("  Истекает: " + link.getExpiresAt());
                    System.out.println("  Владелец: " + link.getOwnerId());
                },
                () -> System.out.println("Ссылка не найдена.")
        );
    }
}