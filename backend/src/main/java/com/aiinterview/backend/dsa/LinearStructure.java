package com.aiinterview.backend.dsa;

/**
 * A structure where items go in at one end and come out in a defined order.
 * Stack (LIFO) and Queue (FIFO) both implement it, so code can work with either one
 * without knowing which it is (polymorphism).
 */
public interface LinearStructure<T> extends Container<T> {

    void add(T item);

    T remove();

    T peek();
}
