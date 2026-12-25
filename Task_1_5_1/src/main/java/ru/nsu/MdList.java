package ru.nsu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Маркированный или нумерованный список Markdown.
 */
public class MdList extends Element {
    private final boolean ordered;
    private final List<Element> items;

    private MdList(Builder builder) {
        this.ordered = builder.ordered;
        this.items = List.copyOf(builder.items);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            String prefix = ordered ? (i + 1) + ". " : "- ";
            sb.append(prefix).append(items.get(i));
            if (i < items.size() - 1) {
                sb.append("\n");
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
        MdList mdList = (MdList) o;
        return ordered == mdList.ordered && Objects.equals(items, mdList.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ordered, items);
    }

    /**
     * Билдер для создания списка.
     */
    public static class Builder {
        private final List<Element> items = new ArrayList<>();
        private boolean ordered = false;

        /**
         * Переключает режим списка: true — нумерованный, false — маркированный.
         */
        public Builder ordered(boolean ordered) {
            this.ordered = ordered;
            return this;
        }

        /**
         * Добавляет текстовый пункт в список.
         */
        public Builder addItem(String text) {
            return addItem(new Text(text));
        }

        /**
         * Добавляет элемент Markdown как пункт списка.
         */
        public Builder addItem(Element element) {
            items.add(element);
            return this;
        }

        /**
         * Собирает неизменяемый объект MdList.
         */
        public MdList build() {
            return new MdList(this);
        }
    }
}
