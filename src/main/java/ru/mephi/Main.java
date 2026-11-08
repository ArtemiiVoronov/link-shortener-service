package ru.mephi;

import ru.mephi.core.service.LinkService;
import ru.mephi.core.service.impl.LinkServiceImpl;
import ru.mephi.infra.repository.LinkRepository;
import ru.mephi.infra.repository.impl.InMemoryLinkRepository;
import ru.mephi.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        LinkRepository linkRepository = new InMemoryLinkRepository();

        LinkService linkService = new LinkServiceImpl(linkRepository);

        ConsoleUI consoleUI = new ConsoleUI(linkService, linkRepository, (InMemoryLinkRepository) linkRepository);

        consoleUI.start();
    }
}