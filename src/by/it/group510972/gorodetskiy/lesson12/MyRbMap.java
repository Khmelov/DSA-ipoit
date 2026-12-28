package by.it.group510972.gorodetskiy.lesson12;

public class MyRbMap implements SortedOperations {
    private final RedBlackTree tree = new RedBlackTree();

    public Tree tree() { return tree; }
    public String toString() { return contents(); }
    public boolean equals(Object other) { return sameEntries(other); }
    public int hashCode() { return entryHash(); }

    private static final class RedBlackTree extends Tree {
        private boolean red(Node node) { return node != null && node.red; }

        private Node rotateLeft(Node node) {
            Node top = node.right;
            node.right = top.left;
            top.left = node;
            top.red = node.red;
            node.red = true;
            return top;
        }

        private Node rotateRight(Node node) {
            Node top = node.left;
            node.left = top.right;
            top.right = node;
            top.red = node.red;
            node.red = true;
            return top;
        }

        private void flip(Node node) {
            node.red = !node.red;
            node.left.red = !node.left.red;
            node.right.red = !node.right.red;
        }

        private Node fix(Node node) {
            if (red(node.right) && !red(node.left)) node = rotateLeft(node);
            if (red(node.left) && red(node.left.left)) node = rotateRight(node);
            if (red(node.left) && red(node.right)) flip(node);
            return node;
        }

        private Node moveRedLeft(Node node) {
            flip(node);
            if (red(node.right.left)) {
                node.right = rotateRight(node.right);
                node = rotateLeft(node);
                flip(node);
            }
            return node;
        }

        private Node moveRedRight(Node node) {
            flip(node);
            if (red(node.left.left)) {
                node = rotateRight(node);
                flip(node);
            }
            return node;
        }

        void insert(int key, String value) {
            root = insert(root, key, value);
            root.red = false;
        }

        private Node insert(Node node, int key, String value) {
            if (node == null) return new Node(key, value);
            if (key < node.key) node.left = insert(node.left, key, value);
            else node.right = insert(node.right, key, value);
            return fix(node);
        }

        void delete(Node node) {
            if (!red(root.left) && !red(root.right)) root.red = true;
            root = delete(root, node.key);
            if (root != null) root.red = false;
        }

        private Node deleteMin(Node node) {
            if (node.left == null) return null;
            if (!red(node.left) && !red(node.left.left)) node = moveRedLeft(node);
            node.left = deleteMin(node.left);
            return fix(node);
        }

        private Node delete(Node node, int key) {
            if (key < node.key) {
                if (!red(node.left) && !red(node.left.left)) node = moveRedLeft(node);
                node.left = delete(node.left, key);
            } else {
                if (red(node.left)) node = rotateRight(node);
                if (key == node.key && node.right == null) return null;
                if (!red(node.right) && !red(node.right.left)) node = moveRedRight(node);
                if (key == node.key) {
                    Node successor = node.right;
                    while (successor.left != null) successor = successor.left;
                    node.key = successor.key;
                    node.value = successor.value;
                    node.right = deleteMin(node.right);
                } else {
                    node.right = delete(node.right, key);
                }
            }
            return fix(node);
        }
    }
}
