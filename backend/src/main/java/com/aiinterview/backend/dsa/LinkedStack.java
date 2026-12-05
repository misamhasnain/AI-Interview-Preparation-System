package com.aiinterview.backend.dsa;

import java.util.Objects;

/** Stack (LIFO) built on a singly linked list. The top of the stack is the head node. */
public class LinkedStack<T> extends AbstractLinkedStructure<T> {

    public void push(T item) {
        Objects.requireNonNull(item, "item");
        Node<T> node = new Node<>(item);
        node.next = head;
        head = node;
        grow();
    }

    public T pop() {
        requireNotEmpty("pop");
        T value = head.value;
        head = head.next;
        shrink();
        return value;
    }

    @Override
    public T peek() {
        requireNotEmpty("peek");
        return head.value;
    }

    @Override
    public void add(T item) {
        push(item);
    }

    @Override
    public T remove() {
        return pop();
    }
}
