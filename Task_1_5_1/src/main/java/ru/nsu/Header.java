package ru.nsu;

import java.util.Objects;

/**
 * Заголовок Markdown (уровни от 1 до 6).
 */
public class Header extends Element {
    private final int level;
    private final Element text;

    /**
     * Создаёт заголовок указанного уровня из строки.
     */
    public Header(int level, String text) {
        this(level, new Text(text));
    }

    /**
     * Создаёт заголовок указанного уровня из элемента Markdown.
     */
    public Header(int level, Element text) {
        this.level = Math.max(1, Math.min(6, level));
        this.text = text;
    }

    @Override
    public String toString() {
        return "#".repeat(level) + " " + text;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Header header = (Header) o;
        return level == header.level && Objects.equals(text, header.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(level, text);
    }
}
