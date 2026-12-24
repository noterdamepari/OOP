package ru.nsu;

import java.util.Objects;

/**
 * Гиперссылка в формате [text](url).
 */
public class Link extends Element {
    private final String text;
    private final String url;

    /**
     * Создаёт ссылку с отображаемым текстом и URL.
     */
    public Link(String text, String url) {
        this.text = text;
        this.url = url;
    }

    @Override
    public String toString() {
        return "[" + text + "](" + url + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Link link = (Link) o;
        return Objects.equals(text, link.text) && Objects.equals(url, link.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, url);
    }
}
