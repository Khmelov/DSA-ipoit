package by.it.group510972.gorodetskiy.lesson09;

public class ListC<E> implements ArrayListOperations<E> {
    private final Storage storage = new Storage();

    public Storage storage() { return storage; }
    public String toString() { return contents(); }
    public boolean equals(Object other) { return sameElements(other); }
    public int hashCode() { return elementHash(); }
}
