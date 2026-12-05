package structure;

/** HashMap manual dengan pohon merah-hitam di setiap bucket yang terpakai. */
public class ManualHashMap<V, G> {
    private RedBlackTree<V, G>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public ManualHashMap() {
        buckets = (RedBlackTree<V, G>[]) new RedBlackTree<?, ?>[2048];
    }

    private int index(String key) {
        return (key.hashCode() & 0x7fffffff) % buckets.length;
    }

    private RedBlackTree.Node<V, G> nodeFor(String key) {
        int i = index(key);
        if (buckets[i] == null) {
            buckets[i] = new RedBlackTree<>();
        }
        RedBlackTree.Node<V, G> node = buckets[i].findNode(key);
        if (node != null) {
            return node;
        }
        size++;
        return buckets[i].insertNode(key);
    }

    public void put(String key, V value) {
        if (key != null) {
            nodeFor(key).value = value;
            growIfNeeded();
        }
    }

    public void putGimmick(String key, G gimmick) {
        if (key != null) {
            nodeFor(key).gimmick = gimmick;
            growIfNeeded();
        }
    }

    public RedBlackTree.Node<V, G> findNode(String key) {
        if (key == null) {
            return null;
        }
        RedBlackTree<V, G> bucket = buckets[index(key)];
        return bucket == null ? null : bucket.findNode(key);
    }

    public V get(String key) {
        RedBlackTree.Node<V, G> node = findNode(key);
        return node == null ? null : node.value;
    }

    public boolean containsKey(String key) {
        return findNode(key) != null;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void growIfNeeded() {
        if (size <= buckets.length * 2) {
            return;
        }
        RedBlackTree<V, G>[] old = buckets;
        buckets = (RedBlackTree<V, G>[]) new RedBlackTree<?, ?>[old.length * 2];
        size = 0;
        for (RedBlackTree<V, G> bucket : old) {
            if (bucket != null) {
                copyNodes(bucket.root);
            }
        }
    }

    private void copyNodes(RedBlackTree.Node<V, G> node) {
        if (node == null) {
            return;
        }
        RedBlackTree.Node<V, G> replacement = nodeFor(node.key);
        replacement.value = node.value;
        replacement.gimmick = node.gimmick;
        copyNodes(node.left);
        copyNodes(node.right);
    }
}
