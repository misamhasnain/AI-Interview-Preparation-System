package com.aiinterview.backend.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared base for the linked-list based Stack and Queue (abstraction + inheritance).
 * It owns the nodes, the size and the traversal; subclasses decide where items are
 * inserted and removed.
 */
public abstract class AbstractLinkedStructure<T> implements LinearStructure<T> {

    protected static final class Node<E> {
        final E value;
        Node<E> next;

        Node(E value) {
            this.value = value;
        }
    }

    protected Node<T> head;
    private int size;

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        head = null;
        size = 0;
    }

    protected void grow() {
        size++;
    }

    protected void shrink() {
        size--;
    }

    protected void requireNotEmpty(String operation) {
        if (isEmpty()) {
            throw new EmptyStructureException("Cannot " + operation + ": " + getClass().getSimpleName() + " is empty");
        }
    }

    /** Items from the front/top to the back/bottom, without changing the structure. */
    public List<T> toList() {
        List<T> items = new ArrayList<>();
        for (Node<T> n = head; n != null; n = n.next) {
            items.add(n.value);
        }
        return items;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + toList();
    }
}
