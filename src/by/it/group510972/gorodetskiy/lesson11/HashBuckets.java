package by.it.group510972.gorodetskiy.lesson11;

import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

final class HashBuckets<E> implements Iterable<E> {
    private static final class Node<E> {
        final E value;
        final int hash;
        Node<E> bucketNext, before, after;
        Node(E value, int hash) { this.value = value; this.hash = hash; }
    }

    private final boolean ordered;
    private Node<E>[] buckets = array(16);
    private Node<E> first, last;
    private int size, version;

    HashBuckets(boolean ordered) { this.ordered = ordered; }

    @SuppressWarnings("unchecked")
    private Node<E>[] array(int length) { return (Node<E>[]) new Node<?>[length]; }

    private int hash(Object value) {
        int hash = Objects.hashCode(value);
        return hash ^ (hash >>> 16);
    }

    private int slot(int hash) { return hash & (buckets.length - 1); }
    int size() { return size; }

    private Node<E> find(Object value, int hash) {
        for (Node<E> node = buckets[slot(hash)]; node != null; node = node.bucketNext) {
            if (node.hash == hash && Objects.equals(value, node.value)) return node;
        }
        return null;
    }

    boolean contains(Object value) { return find(value, hash(value)) != null; }

    boolean add(E value) {
        int hash = hash(value);
        if (find(value, hash) != null) return false;
        if (size >= buckets.length - buckets.length / 4) {
            Node<E>[] old = buckets;
            buckets = array(old.length * 2);
            for (Node<E> node : old) {
                while (node != null) {
                    Node<E> next = node.bucketNext;
                    insert(node);
                    node = next;
                }
            }
        }
        Node<E> node = new Node<>(value, hash);
        insert(node);
        if (ordered) {
            node.before = last;
            if (last == null) first = node; else last.after = node;
            last = node;
        }
        size++;
        version++;
        return true;
    }

    private void insert(Node<E> node) {
        int index = slot(node.hash);
        node.bucketNext = buckets[index];
        buckets[index] = node;
    }

    boolean remove(Object value) {
        Node<E> node = find(value, hash(value));
        if (node == null) return false;
        unlink(node);
        return true;
    }

    private void unlink(Node<E> node) {
        int index = slot(node.hash);
        if (buckets[index] == node) {
            buckets[index] = node.bucketNext;
        } else {
            Node<E> previous = buckets[index];
            while (previous.bucketNext != node) previous = previous.bucketNext;
            previous.bucketNext = node.bucketNext;
        }
        if (ordered) {
            if (node.before == null) first = node.after; else node.before.after = node.after;
            if (node.after == null) last = node.before; else node.after.before = node.before;
        }
        size--;
        version++;
    }

    void clear() {
        Arrays.fill(buckets, null);
        first = last = null;
        size = 0;
        version++;
    }

    public Iterator<E> iterator() {
        return new Iterator<>() {
            int bucket, expected = version;
            Node<E> next = ordered ? first : nextBucket(), current;

            private Node<E> nextBucket() {
                while (bucket < buckets.length) {
                    Node<E> node = buckets[bucket++];
                    if (node != null) return node;
                }
                return null;
            }

            public boolean hasNext() { return next != null; }
            public E next() {
                if (expected != version) throw new ConcurrentModificationException();
                if (next == null) throw new NoSuchElementException();
                current = next;
                next = ordered ? next.after : next.bucketNext;
                if (!ordered && next == null) next = nextBucket();
                return current.value;
            }
            public void remove() {
                if (expected != version) throw new ConcurrentModificationException();
                if (current == null) throw new IllegalStateException();
                unlink(current);
                current = null;
                expected = version;
            }
        };
    }
}
