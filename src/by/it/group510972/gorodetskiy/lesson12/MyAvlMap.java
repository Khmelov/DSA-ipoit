package by.it.group510972.gorodetskiy.lesson12;

public class MyAvlMap implements MapOperations {
    private final AvlTree tree = new AvlTree();

    public Tree tree() { return tree; }
    public String toString() { return contents(); }
    public boolean equals(Object other) { return sameEntries(other); }
    public int hashCode() { return entryHash(); }

    private static final class AvlTree extends Tree {
        private int height(Node node) { return node == null ? 0 : node.height; }
        private int balance(Node node) { return height(node.left) - height(node.right); }
        private void refresh(Node node) { node.height = 1 + Math.max(height(node.left), height(node.right)); }

        private Node rotateLeft(Node node) {
            Node top = node.right;
            node.right = top.left;
            top.left = node;
            refresh(node);
            refresh(top);
            return top;
        }

        private Node rotateRight(Node node) {
            Node top = node.left;
            node.left = top.right;
            top.right = node;
            refresh(node);
            refresh(top);
            return top;
        }

        private Node fix(Node node) {
            refresh(node);
            int skew = balance(node);
            if (skew > 1) {
                if (balance(node.left) < 0) node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
            if (skew < -1) {
                if (balance(node.right) > 0) node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
            return node;
        }

        void insert(int key, String value) { root = insert(root, key, value); }

        private Node insert(Node node, int key, String value) {
            if (node == null) return new Node(key, value);
            if (key < node.key) node.left = insert(node.left, key, value);
            else node.right = insert(node.right, key, value);
            return fix(node);
        }

        void delete(Node node) { root = delete(root, node.key); }

        private Node delete(Node node, int key) {
            if (key < node.key) node.left = delete(node.left, key);
            else if (key > node.key) node.right = delete(node.right, key);
            else {
                if (node.left == null) return node.right;
                if (node.right == null) return node.left;
                Node successor = node.right;
                while (successor.left != null) successor = successor.left;
                node.key = successor.key;
                node.value = successor.value;
                node.right = delete(node.right, successor.key);
            }
            return fix(node);
        }
    }
}
