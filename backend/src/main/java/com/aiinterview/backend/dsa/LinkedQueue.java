package com.aiinterview.backend.dsa;

import java.util.Objects;

/** Queue (FIFO) built on a singly linked list with head (front) and tail (back) pointers. */
public class LinkedQueue<T> extends AbstractLinkedStructure<T> {

    private Node<T> tail;

    public void enqueue(T item) {
        Objects.requireNonNull(item, "item");
        Node<T> node = new Node<>(item);
        if (isEmpty()) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        grow();
    }

    public T dequeue() {
        requireNotEmpty("dequeue");
        T value = head.value;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        shrink();
        return value;
    }

    @Override
    public T peek() {
        requireNotEmpty("peek");
        return head.value;
    }

    @Override
    public void clear() {
        super.clear();
        tail = null;
    }

    @Override
    public void add(T item) {
        enqueue(item);
    }

    @Override
    public T remove() {
        return dequeue();
    }
}
