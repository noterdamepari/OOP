package ru.nsu;

import java.util.Objects;

/**
 * Обычный текстовый элемент без форматирования.
 */
public class Text extends Element {
    protected final String content;

    /**
     * Создаёт текстовый элемент из строки.
     */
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

    /**
     * Полужирный текст (**text**).
     */
    public static class Bold extends Text {
        /**
         * Создаёт полужирный текст.
         */
        public Bold(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "**" + content + "**";
        }
    }

    /**
     * Текст курсивом (*text*).
     */
    public static class Italic extends Text {
        /**
         * Создаёт текст курсивом.
         */
        public Italic(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "*" + content + "*";
        }
    }

    /**
     * Зачёркнутый текст (~~text~~).
     */
    public static class Strike extends Text {
        /**
         * Создаёт зачёркнутый текст.
         */
        public Strike(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "~~" + content + "~~";
        }
    }

    /**
     * Однострочный встроенный код (`code`).
     */
    public static class Code extends Text {
        /**
         * Создаёт встроенный фрагмент кода.
         */
        public Code(String content) {
            super(content);
        }

        @Override
        public String toString() {
            return "`" + content + "`";
        }
    }
}
