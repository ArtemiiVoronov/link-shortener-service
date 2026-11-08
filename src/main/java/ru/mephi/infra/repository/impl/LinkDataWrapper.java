package ru.mephi.infra.repository.impl;

import ru.mephi.core.model.Link;

import java.util.List;

public class LinkDataWrapper {
    private List<Link> links;

    public LinkDataWrapper() {
    }

    public LinkDataWrapper(List<Link> links) {
        this.links = links;
    }

    public List<Link> getLinks() {
        return links;
    }

    public void setLinks(List<Link> links) {
        this.links = links;
    }
}