package structure;

/** Hash table manual dengan separate chaining; tidak memakai java.util.HashMap. */
public class ManualHashMap<V> {
    private static class Node<V> {
        String key;
        V value;
        Node<V> next;

        Node(String k, V v, Node<V> n) {
            key = k;
            value = v;
            next = n;
        }
    }

    private Node<V>[] buckets;
    private int size = 0;

    @SuppressWarnings("unchecked")
    public ManualHashMap() {
        buckets = (Node<V>[]) new Node[2048];
    }

    private int index(String key) {
        return (key.hashCode() & 0x7fffffff) % buckets.length;
    }

    public void put(String key, V value) {
        if (key == null)
            return;
        int i = index(key);
        for (Node<V> n = buckets[i]; n != null; n = n.next)
            if (n.key.equals(key)) {
                n.value = value;
                return;
            }
        buckets[i] = new Node<V>(key, value, buckets[i]);
        size++;
        if (size > buckets.length * 2)
            resize();
    }

    public V get(String key) {
        if (key == null)
            return null;
        for (Node<V> n = buckets[index(key)]; n != null; n = n.next)
            if (n.key.equals(key))
                return n.value;
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<V>[] old = buckets;
        buckets = (Node<V>[]) new Node[old.length * 2];
        size = 0;
        for (Node<V> head : old)
            for (Node<V> n = head; n != null; n = n.next)
                put(n.key, n.value);
    }
}
