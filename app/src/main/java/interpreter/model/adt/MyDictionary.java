package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!map.containsKey(key))
            throw new ADTException("key" + key + "is not in the dictionary");
        return map.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!map.containsKey(key))
            throw new ADTException("key " + key + " is not in the dictionary");
        map.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException
    {
        if (!map.containsKey(key))
            throw new ADTException("key" + key + "is not in the dictionary");
        map.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() // new: a read-only copy (Map.copyOf)
    {
        return Map.copyOf(map);
    }

    @Override
    public synchronized IDictionary<K,V> copy() {
        MyDictionary<K, V> c = new MyDictionary<>();
        c.map.putAll(map);
        return c;
    }

    @Override
    public synchronized String toString() {
        return map.toString();
    }
}
