package parkinglot.codeStructure.InMemoryKVStore;

import java.util.*;

class KVStore {

    private final Map<String, Entry> entries = new HashMap<>();
    private final int capacity;
    private final EvictionPolicy evictionPolicy;

    KVStore(int capacity, EvictionPolicy evictionPolicy) {
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
    }

    public synchronized void put(String key, String value, long ttlMillis) {

        Entry existing = entries.get(key);

        if (existing != null && existing.isExpired()) {
            entries.remove(key);
            evictionPolicy.onRemove(key);
            existing = null;
        }

        if (existing == null) {
            if (entries.size() >= capacity) {
                cleanupExpiredEntries();
            }

            if (entries.size() >= capacity) {
                String victim = evictionPolicy.selectVictim();
                entries.remove(victim);
                evictionPolicy.onRemove(victim);
            }

            entries.put(key, new Entry(key, value, ttlMillis));
            evictionPolicy.onInsert(key);

        } else {
            entries.put(key, new Entry(key, value, ttlMillis));
            evictionPolicy.onAccess(key);
        }
    }

    public synchronized String get(String key) {
        Entry entry = entries.get(key);

        if (entry == null || entry.isExpired()) {
            if (entry != null) {
                entries.remove(key);
                evictionPolicy.onRemove(key);
            }
            throw new NoSuchElementException("Key not found");
        }

        evictionPolicy.onAccess(key);
        return entry.value;
    }

    public synchronized void delete(String key) {
        if (entries.remove(key) != null) {
            evictionPolicy.onRemove(key);
        }
    }

    private void cleanupExpiredEntries() {
        Iterator<Map.Entry<String, Entry>> it =
                entries.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<String, Entry> item = it.next();

            if (item.getValue().isExpired()) {
                evictionPolicy.onRemove(item.getKey());
                it.remove();
            }
        }
    }
}

class Entry {
    String key;
    String value;
    long expiresAt;

    Entry(String key, String value, long ttlMillis) {
        this.key = key;
        this.value = value;
        this.expiresAt = ttlMillis == -1
                ? Long.MAX_VALUE
                : System.currentTimeMillis() + ttlMillis;
    }

    boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }
}

interface EvictionPolicy {
    void onInsert(String key);
    void onAccess(String key);
    void onRemove(String key);
    String selectVictim();
}

class LRUEvictionPolicy implements EvictionPolicy {

    private final LinkedHashSet<String> order = new LinkedHashSet<>();

    public void onInsert(String key) {
        order.add(key);
    }

    public void onAccess(String key) {
        order.remove(key);
        order.add(key);
    }

    public void onRemove(String key) {
        order.remove(key);
    }

    public String selectVictim() {
        return order.iterator().next();
    }
}

class FIFOEvictionPolicy implements EvictionPolicy {

    private final LinkedHashSet<String> order = new LinkedHashSet<>();

    public void onInsert(String key) {
        order.add(key);
    }

    public void onAccess(String key) {
        // FIFO order remains unchanged
    }

    public void onRemove(String key) {
        order.remove(key);
    }

    public String selectVictim() {
        return order.iterator().next();
    }
}