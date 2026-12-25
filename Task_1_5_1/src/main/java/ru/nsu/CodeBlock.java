package ru.nsu;

import java.util.Objects;

/**
 * Многострочный блок кода с опциональной подсветкой синтаксиса.
 */
public class CodeBlock extends Element {
    private final String language;
    private final String code;

    private CodeBlock(Builder builder) {
        this.language = builder.language;
        this.code = builder.code.toString();
    }

    @Override
    public String toString() {
        return "```" + language + "\n" + code + "\n```";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CodeBlock codeBlock = (CodeBlock) o;
        return Objects.equals(language, codeBlock.language) && Objects.equals(code, codeBlock.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(language, code);
    }

    /**
     * Билдер для создания блока кода.
     */
    public static class Builder {
        private final StringBuilder code = new StringBuilder();
        private String language = "";

        /**
         * Задаёт язык программирования для подсветки синтаксиса.
         */
        public Builder withLanguage(String language) {
            this.language = language;
            return this;
        }

        /**
         * Добавляет очередную строку кода в блок.
         */
        public Builder addLine(String line) {
            if (code.length() > 0) {
                code.append("\n");
            }
            code.append(line);
            return this;
        }

        /**
         * Собирает неизменяемый объект CodeBlock.
         */
        public CodeBlock build() {
            return new CodeBlock(this);
        }
    }
}
