package ru.nsu;

import java.util.Objects;

public class Text extends Element {
    protected final String content;

    public Text(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return content;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Text text = (Text) o;
        return Objects.equals(content, text.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content);
    }

    public static class Bold extends Text {
        public Bold(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "**" + content + "**";
        }
    }

    public static class Italic extends Text {
        public Italic(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "*" + content + "*";
        }
    }

    public static class Strike extends Text {
        public Strike(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "~~" + content + "~~";
        }
    }

    public static class Code extends Text {
        public Code(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "`" + content + "`";
        }
    }
}
