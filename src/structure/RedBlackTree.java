package structure;

import java.util.*;

/** Red-Black Tree manual untuk indeks alfabetis dan pencarian prefix. */
public class RedBlackTree {
    private static final boolean RED = true, BLACK = false;

    private class Node {
        String key;
        boolean color;
        Node left, right, parent;

        Node(String k) {
            key = k;
            color = RED;
        }
    }

    private Node root;
    private Set<String> seen = new HashSet<String>();

    public void insert(String key) {
        if (key == null || key.isEmpty() || seen.contains(key))
            return;
        seen.add(key);
        Node z = new Node(key), y = null, x = root;
        while (x != null) {
            y = x;
            x = key.compareToIgnoreCase(x.key) < 0 ? x.left : x.right;
        }
        z.parent = y;
        if (y == null)
            root = z;
        else if (key.compareToIgnoreCase(y.key) < 0)
            y.left = z;
        else
            y.right = z;
        fix(z);
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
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

    private void rotateRight(Node x) {
        Node y = x.left;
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

    private void fix(Node z) {
        while (z.parent != null && z.parent.color == RED) {
            if (z.parent == z.parent.parent.left) {
                Node y = z.parent.parent.right;
                if (y != null && y.color == RED) {
                    z.parent.color = BLACK;
                    y.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node y = z.parent.parent.left;
                if (y != null && y.color == RED) {
                    z.parent.color = BLACK;
                    y.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    public boolean contains(String key) {
        Node n = root;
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

    private void collect(Node node, String prefix, int limit, List<String> matches) {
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
