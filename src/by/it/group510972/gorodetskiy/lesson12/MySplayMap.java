package by.it.group510972.gorodetskiy.lesson12;

public class MySplayMap implements NavigableOperations {
    private final SplayTree tree = new SplayTree();

    public Tree tree() { return tree; }
    public String toString() { return contents(); }
    public boolean equals(Object other) { return sameEntries(other); }
    public int hashCode() { return entryHash(); }

    private static final class SplayTree extends Tree {
        private void rotate(Node node) {
            Node parent = node.parent, grandparent = parent.parent;
            if (node == parent.left) {
                parent.left = node.right;
                if (parent.left != null) parent.left.parent = parent;
                node.right = parent;
            } else {
                parent.right = node.left;
                if (parent.right != null) parent.right.parent = parent;
                node.left = parent;
            }
            parent.parent = node;
            node.parent = grandparent;
            if (grandparent == null) root = node;
            else if (parent == grandparent.left) grandparent.left = node;
            else grandparent.right = node;
        }

        void accessed(Node node) {
            if (node == null) return;
            while (node.parent != null) {
                Node parent = node.parent, grandparent = parent.parent;
                if (grandparent != null) {
                    if ((node == parent.left) == (parent == grandparent.left)) rotate(parent);
                    else rotate(node);
                }
                rotate(node);
            }
        }

        void insert(int key, String value) {
            Node node = new Node(key, value);
            if (root != null) {
                if (key < root.key) {
                    node.left = root.left;
                    if (node.left != null) node.left.parent = node;
                    root.left = null;
                    node.right = root;
                } else {
                    node.right = root.right;
                    if (node.right != null) node.right.parent = node;
                    root.right = null;
                    node.left = root;
                }
                root.parent = node;
            }
            root = node;
        }

        void delete(Node node) {
            Node right = node.right;
            if (right != null) right.parent = null;
            root = node.left;
            if (root == null) {
                root = right;
            } else {
                root.parent = null;
                Node maximum = root;
                while (maximum.right != null) maximum = maximum.right;
                accessed(maximum);
                root.right = right;
                if (right != null) right.parent = root;
            }
        }
    }
}
