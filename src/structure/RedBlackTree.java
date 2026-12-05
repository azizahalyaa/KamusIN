package structure;

import java.util.ArrayList;
import java.util.List;

public class RedBlackTree<V, G> {
    public static final class Node<V, G> {
        final String key;
        V value;
        G gimmick;
        boolean isRed = true;
        Node<V, G> parent, left, right;

        Node(String key) {
            this.key = key;
        }

        public V getValue() {
            return value;
        }

        public G getGimmick() {
            return gimmick;
        }
    }

    Node<V, G> root;

    private static int compare(String first, String second) {
        int order = first.compareToIgnoreCase(second);
        return order == 0 ? first.compareTo(second) : order;
    }

    public void insert(String key) {
        if (key != null && !key.isEmpty()) {
            insertNode(key);
        }
    }

    Node<V, G> insertNode(String key) {
        Node<V, G> parent = null;
        Node<V, G> current = root;
        int order = 0;
        while (current != null) {
            order = compare(key, current.key);
            if (order == 0) {
                return current;
            }
            parent = current;
            current = order < 0 ? current.left : current.right;
        }

        Node<V, G> node = new Node<>(key);
        node.parent = parent;
        if (parent == null) {
            root = node;
        } else if (order < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }
        fix(node);
        return node;
    }

    Node<V, G> findNode(String key) {
        Node<V, G> node = root;
        while (node != null) {
            int order = compare(key, node.key);
            if (order == 0) {
                return node;
            }
            node = order < 0 ? node.left : node.right;
        }
        return null;
    }

    private void rotateLeft(Node<V, G> x) {
        Node<V, G> y = x.right;
        x.right = y.left;
        if (y.left != null)
            y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null)
            root = y;
        else if (x == x.parent.left)
            x.parent.left = y;
        else
            x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node<V, G> x) {
        Node<V, G> y = x.left;
        x.left = y.right;
        if (y.right != null)
            y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null)
            root = y;
        else if (x == x.parent.right)
            x.parent.right = y;
        else
            x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void fix(Node<V, G> z) {
        while (z.parent != null && z.parent.isRed) {
            if (z.parent == z.parent.parent.left) {
                Node<V, G> y = z.parent.parent.right;
                if (y != null && y.isRed) {
                    z.parent.isRed = false;
                    y.isRed = false;
                    z.parent.parent.isRed = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.isRed = false;
                    z.parent.parent.isRed = true;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node<V, G> y = z.parent.parent.left;
                if (y != null && y.isRed) {
                    z.parent.isRed = false;
                    y.isRed = false;
                    z.parent.parent.isRed = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.isRed = false;
                    z.parent.parent.isRed = true;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.isRed = false;
    }

    public boolean contains(String key) {
        Node<V, G> n = root;
        while (n != null) {
            int c = key.compareToIgnoreCase(n.key);
            if (c == 0)
                return true;
            n = c < 0 ? n.left : n.right;
        }
        return false;
    }

    public List<String> startsWith(String prefix, int limit) {
        List<String> matches = new ArrayList<>();
        collect(root, prefix, limit, matches);
        return matches;
    }

    private void collect(Node<V, G> node, String prefix, int limit, List<String> matches) {
        if (node == null || matches.size() >= limit) {
            return;
        }
        boolean matchesPrefix = node.key.regionMatches(true, 0, prefix, 0, prefix.length());
        int order = node.key.compareToIgnoreCase(prefix);
        // A matching prefix can continue on both sides of this node.
        if (matchesPrefix || order > 0) {
            collect(node.left, prefix, limit, matches);
        }
        if (matchesPrefix && matches.size() < limit) {
            matches.add(node.key);
        }
        if (matchesPrefix || order < 0) {
            collect(node.right, prefix, limit, matches);
        }
    }
}
