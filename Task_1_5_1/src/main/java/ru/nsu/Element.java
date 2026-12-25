package ru.nsu;

/**
 * Базовый класс для всех элементов Markdown.
 */
public abstract class Element {
    /**
     * Возвращает строковое представление элемента в формате Markdown.
     */
    @Override
    public abstract String toString();

    /**
     * Сравнивает текущий элемент с другим объектом на равенство.
     */
    @Override
    public abstract boolean equals(Object o);

    /**
     * Возвращает хеш элемента.
     */
    @Override
    public abstract int hashCode();
}
