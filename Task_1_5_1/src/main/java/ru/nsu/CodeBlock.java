package ru.nsu;

import java.util.Objects;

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

    public static class Builder {
        private final StringBuilder code = new StringBuilder();
        private String language = "";

        public Builder withLanguage(String language) {
            this.language = language;
            return this;
        }

        public Builder addLine(String line) {
            if (code.length() > 0) {
                code.append("\n");
            }
            code.append(line);
            return this;
        }

        public CodeBlock build() {
            return new CodeBlock(this);
        }
    }
}
