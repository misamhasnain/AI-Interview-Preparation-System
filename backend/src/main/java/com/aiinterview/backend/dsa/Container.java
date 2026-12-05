package com.aiinterview.backend.dsa;

/** Common contract for every data structure in this package (interface / abstraction). */
public interface Container<T> {

    int size();

    void clear();

    default boolean isEmpty() {
        return size() == 0;
    }
}
