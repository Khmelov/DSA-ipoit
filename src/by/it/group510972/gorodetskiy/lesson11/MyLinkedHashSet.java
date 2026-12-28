package by.it.group510972.gorodetskiy.lesson11;

import java.util.Iterator;

public class MyLinkedHashSet<E> implements SetOperations<E> {
    private final HashBuckets<E> buckets = new HashBuckets<>(true);

    public int size() { return buckets.size(); }
    public boolean add(E value) { return buckets.add(value); }
    public boolean contains(Object value) { return buckets.contains(value); }
    public boolean remove(Object value) { return buckets.remove(value); }
    public void clear() { buckets.clear(); }
    public Iterator<E> iterator() { return buckets.iterator(); }
    public String toString() { return contents(); }
    public boolean equals(Object other) { return sameElements(other); }
    public int hashCode() { return elementHash(); }
}
