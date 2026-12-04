package interpreter.model.adt;


import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V>
{
    private final HashMap<K, V> map = new HashMap<K, V>();

    @Override
    public synchronized boolean isDefined(K key)
    {
        return this.map.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws MyException
    {
        if(!this.isDefined(key))
        {
            throw new ADTException("map does not contain key " + key);
        }

        return this.map.get(key);
    }

    @Override
    public synchronized void put(K key, V value)
    {
        this.map.put(key, value);
    }

    @Override
    public synchronized void update(K key, V newValue) throws MyException
    {
        if(!this.map.containsKey(key))
        {
            throw new ADTException("map does not contain key " + key);
        }

        this.map.replace(key, newValue);
    }

    @Override
    public synchronized void remove(K key) throws MyException
    {
        if(!this.map.containsKey(key))
        {
            throw new ADTException("map does not contain key " + key);
        }

        this.map.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap()
    {
        return Map.copyOf(this.map);
    }

    @Override
    public synchronized IDictionary<K, V> copy()
    {
        MyDictionary<K, V> dict = new MyDictionary<>();
        dict.map.putAll(this.map);
        return dict;
    }

    @Override
    public synchronized String toString()
    {
        return this.map.toString();
    }
}
