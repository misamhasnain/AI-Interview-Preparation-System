package com.aiinterview.backend.dsa;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.aiinterview.backend.dsa.model.InterviewQuestion;

/**
 * Organizes and searches questions using our BinarySearchTree.
 * The tree key is the lower-case question text plus the id, so questions come out
 * in alphabetical order and prefix searches can skip whole subtrees.
 */
public class QuestionIndex implements Container<InterviewQuestion> {

    private final BinarySearchTree<String, InterviewQuestion> tree = new BinarySearchTree<>();

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }

    private static String keyOf(InterviewQuestion q) {
        return normalize(q.getText()) + "|" + String.format("%012d", q.getId());
    }

    public boolean add(InterviewQuestion question) {
        return tree.insert(keyOf(question), question);
    }

    public boolean remove(InterviewQuestion question) {
        return tree.delete(keyOf(question));
    }

    /** All questions in alphabetical order (BST in-order traversal). */
    public List<InterviewQuestion> allSorted() {
        return tree.inOrder();
    }

    /** Questions whose text starts with the prefix, found with a BST range search. */
    public List<InterviewQuestion> searchByPrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return new ArrayList<>();
        }
        String low = normalize(prefix);
        return tree.rangeSearch(low, low + '\uffff');
    }

    /** Questions that match the keyword (each question type decides what "match" means). */
    public List<InterviewQuestion> searchByKeyword(String keyword) {
        List<InterviewQuestion> found = new ArrayList<>();
        for (InterviewQuestion q : tree.inOrder()) {
            if (q.matches(keyword)) {
                found.add(q);
            }
        }
        return found;
    }

    public int height() {
        return tree.height();
    }

    @Override
    public int size() {
        return tree.size();
    }

    @Override
    public void clear() {
        tree.clear();
    }
}
