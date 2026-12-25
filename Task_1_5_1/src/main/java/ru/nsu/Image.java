package ru.nsu;

import java.util.Objects;

/**
 * Изображение в формате ![alt](url).
 */
public class Image extends Element {
    private final String alt;
    private final String url;

    public Image(String alt, String url) {
        this.alt = alt;
        this.url = url;
    }

    @Override
    public String toString() {
        return "![" + alt + "](" + url + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Image image = (Image) o;
        return Objects.equals(alt, image.alt) && Objects.equals(url, image.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(alt, url);
    }
}
