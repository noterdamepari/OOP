package ru.nsu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Таблица Markdown с поддержкой выравнивания столбцов.
 */
public class Table extends Element {

    /**
     * Варианты выравнивания столбцов таблицы.
     */
    public enum Alignment {
        LEFT, RIGHT, CENTER
    }

    /**
     * Выравнивание содержимого столбца по левому краю.
     */
    public static final Alignment ALIGN_LEFT = Alignment.LEFT;
    /**
     * Выравнивание содержимого столбца по правому краю.
     */
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;
    /**
     * Выравнивание содержимого столбца по центру.
     */
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;

    private final List<List<Element>> rows;
    private final List<Alignment> alignments;

    private Table(Builder builder) {
        List<List<Element>> copy = new ArrayList<>();
        for (List<Element> row : builder.rows) {
            copy.add(List.copyOf(row));
        }
        this.rows = List.copyOf(copy);
        this.alignments = List.copyOf(builder.alignments);
    }

    @Override
    public String toString() {
        if (rows.isEmpty()) {
            return "";
        }

        int cols = rows.get(0).size();
        int[] widths = new int[cols];

        for (List<Element> row : rows) {
            for (int c = 0; c < Math.min(cols, row.size()); c++) {
                widths[c] = Math.max(widths[c], row.get(c).toString().length());
            }
        }

        StringBuilder sb = new StringBuilder();
        appendRow(sb, rows.get(0), widths, true);
        appendSeparator(sb, widths);
        for (int r = 1; r < rows.size(); r++) {
            appendRow(sb, rows.get(r), widths, false);
        }
        return sb.toString().trim();
    }

    private void appendRow(StringBuilder sb, List<Element> row, int[] widths, boolean isHeader) {
        sb.append("|");
        for (int c = 0; c < widths.length; c++) {
            String cell = c < row.size() ? row.get(c).toString() : "";
            Alignment align = (!isHeader && c < alignments.size()) ? alignments.get(c) : Alignment.LEFT;
            sb.append(" ").append(pad(cell, widths[c], align)).append(" |");
        }
        sb.append("\n");
    }

    private void appendSeparator(StringBuilder sb, int[] widths) {
        sb.append("|");
        for (int c = 0; c < widths.length; c++) {
            Alignment align = c < alignments.size() ? alignments.get(c) : Alignment.LEFT;
            int w = Math.max(1, widths[c]);
            if (align == Alignment.RIGHT) {
                sb.append(" ").append("-".repeat(w)).append(":|");
            } else if (align == Alignment.CENTER) {
                sb.append(":").append("-".repeat(w)).append(":|");
            } else {
                sb.append(" ").append("-".repeat(w)).append(" |");
            }
        }
        sb.append("\n");
    }

    private String pad(String text, int width, Alignment align) {
        int spaces = width - text.length();
        if (spaces <= 0) {
            return text;
        }
        if (align == Alignment.RIGHT) {
            return " ".repeat(spaces) + text;
        }
        if (align == Alignment.CENTER) {
            int left = spaces / 2;
            return " ".repeat(left) + text + " ".repeat(spaces - left);
        }
        return text + " ".repeat(spaces);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Table table = (Table) o;
        return Objects.equals(rows, table.rows) && Objects.equals(alignments, table.alignments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, alignments);
    }

    /**
     * Билдер для пошаговой сборки таблицы.
     */
    public static class Builder {
        private final List<List<Element>> rows = new ArrayList<>();
        private final List<Alignment> alignments = new ArrayList<>();
        private int rowLimit = Integer.MAX_VALUE;

        /**
         * Задаёт выравнивание для столбцов таблицы.
         */
        public Builder withAlignments(Alignment... aligns) {
            alignments.clear();
            for (Alignment a : aligns) {
                alignments.add(a == null ? Alignment.LEFT : a);
            }
            return this;
        }

        /**
         * Ограничивает максимальное количество строк в таблице (включая заголовок).
         */
        public Builder withRowLimit(int limit) {
            this.rowLimit = limit;
            return this;
        }

        /**
         * Добавляет строку ячеек (строки, числа или элементы Element).
         */
        public Builder addRow(Object... cells) {
            if (rows.size() >= rowLimit) {
                return this;
            }
            if (!rows.isEmpty() && cells.length > rows.get(0).size()) {
                throw new IllegalArgumentException("Too many columns: " + cells.length);
            }
            List<Element> row = new ArrayList<>();
            for (Object cell : cells) {
                if (cell instanceof Element) {
                    row.add((Element) cell);
                } else {
                    row.add(new Text(String.valueOf(cell)));
                }
            }
            rows.add(row);
            return this;
        }

        /**
         * Собирает неизменяемый объект Table.
         */
        public Table build() {
            return new Table(this);
        }
    }
}
