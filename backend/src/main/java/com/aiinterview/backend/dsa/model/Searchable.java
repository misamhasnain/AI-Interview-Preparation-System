package com.aiinterview.backend.dsa.model;

/** Anything that can say whether it matches a search keyword. */
public interface Searchable {

    boolean matches(String keyword);
}
