package ru.nsu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Quote extends Element {
    private final List<Element> lines;

    private Quote(Builder builder) {
        this.lines = List.copyOf(builder.lines);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            String[] split = lines.get(i).toString().split("\n");
            for (int j = 0; j < split.length; j++) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append("> ").append(split[j]);
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Quote quote = (Quote) o;
        return Objects.equals(lines, quote.lines);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lines);
    }

    public static class Builder {
        private final List<Element> lines = new ArrayList<>();

        public Builder addLine(String text) {
            return addLine(new Text(text));
        }

        public Builder addLine(Element element) {
            lines.add(element);
            return this;
        }

        public Quote build() {
            return new Quote(this);
        }
    }
}
