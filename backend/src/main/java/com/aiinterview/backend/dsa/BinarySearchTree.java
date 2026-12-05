package com.aiinterview.backend.dsa;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Binary Search Tree written from scratch (no TreeMap).
 * Smaller keys go left, larger keys go right. The tree is not self-balancing, so
 * its height depends on insertion order.
 * In-order and pre-order traversal use our own LinkedStack, and level-order uses our LinkedQueue.
 */
public class BinarySearchTree<K extends Comparable<K>, V> implements Container<V> {

    private static final class Node<K, V> {
        K key;
        V value;
        Node<K, V> left;
        Node<K, V> right;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node<K, V> root;
    private int size;

    /** @return true if a new key was added, false if an existing key's value was replaced */
    public boolean insert(K key, V value) {
        Objects.requireNonNull(key, "key");
        if (root == null) {
            root = new Node<>(key, value);
            size++;
            return true;
        }
        Node<K, V> current = root;
        while (true) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) {
                current.value = value;
                return false;
            }
            if (cmp < 0) {
                if (current.left == null) {
                    current.left = new Node<>(key, value);
                    size++;
                    return true;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new Node<>(key, value);
                    size++;
                    return true;
                }
                current = current.right;
            }
        }
    }

    public Optional<V> search(K key) {
        Objects.requireNonNull(key, "key");
        Node<K, V> current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) {
                return Optional.ofNullable(current.value);
            }
            current = cmp < 0 ? current.left : current.right;
        }
        return Optional.empty();
    }

    public boolean contains(K key) {
        return search(key).isPresent();
    }

    public boolean delete(K key) {
        Objects.requireNonNull(key, "key");
        int before = size;
        root = delete(root, key);
        return size < before;
    }

    private Node<K, V> delete(Node<K, V> node, K key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) {
                size--;
                return node.right;
            }
            if (node.right == null) {
                size--;
                return node.left;
            }
            Node<K, V> successor = node.right;
            while (successor.left != null) {
                successor = successor.left;
            }
            node.key = successor.key;
            node.value = successor.value;
            node.right = delete(node.right, successor.key);
        }
        return node;
    }

    public Optional<V> min() {
        if (root == null) {
            return Optional.empty();
        }
        Node<K, V> n = root;
        while (n.left != null) {
            n = n.left;
        }
        return Optional.ofNullable(n.value);
    }

    public Optional<V> max() {
        if (root == null) {
            return Optional.empty();
        }
        Node<K, V> n = root;
        while (n.right != null) {
            n = n.right;
        }
        return Optional.ofNullable(n.value);
    }

    /** Left, node, right: values come out in ascending key order. Uses our LinkedStack. */
    public List<V> inOrder() {
        List<V> result = new ArrayList<>();
        LinkedStack<Node<K, V>> stack = new LinkedStack<>();
        Node<K, V> current = root;
        while (current != null || !stack.isEmpty()) {
            while (current != null) {
                stack.push(current);
                current = current.left;
            }
            current = stack.pop();
            result.add(current.value);
            current = current.right;
        }
        return result;
    }

    /** Node, left, right. Uses our LinkedStack. */
    public List<V> preOrder() {
        List<V> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        LinkedStack<Node<K, V>> stack = new LinkedStack<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            Node<K, V> n = stack.pop();
            result.add(n.value);
            if (n.right != null) {
                stack.push(n.right);
            }
            if (n.left != null) {
                stack.push(n.left);
            }
        }
        return result;
    }

    /** Left, right, node. */
    public List<V> postOrder() {
        List<V> result = new ArrayList<>();
        postOrder(root, result);
        return result;
    }

    private void postOrder(Node<K, V> n, List<V> out) {
        if (n == null) {
            return;
        }
        postOrder(n.left, out);
        postOrder(n.right, out);
        out.add(n.value);
    }

    /** Level by level. Uses our LinkedQueue. */
    public List<V> levelOrder() {
        List<V> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        LinkedQueue<Node<K, V>> queue = new LinkedQueue<>();
        queue.enqueue(root);
        while (!queue.isEmpty()) {
            Node<K, V> n = queue.dequeue();
            result.add(n.value);
            if (n.left != null) {
                queue.enqueue(n.left);
            }
            if (n.right != null) {
                queue.enqueue(n.right);
            }
        }
        return result;
    }

    /** Values whose keys are between low and high (inclusive), in ascending order. Skips subtrees that cannot match. */
    public List<V> rangeSearch(K low, K high) {
        List<V> result = new ArrayList<>();
        rangeSearch(root, low, high, result);
        return result;
    }

    private void rangeSearch(Node<K, V> n, K low, K high, List<V> out) {
        if (n == null) {
            return;
        }
        if (low.compareTo(n.key) < 0) {
            rangeSearch(n.left, low, high, out);
        }
        if (low.compareTo(n.key) <= 0 && high.compareTo(n.key) >= 0) {
            out.add(n.value);
        }
        if (high.compareTo(n.key) > 0) {
            rangeSearch(n.right, low, high, out);
        }
    }

    /** Number of levels (empty tree = 0). */
    public int height() {
        return height(root);
    }

    private int height(Node<K, V> n) {
        return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }
}
