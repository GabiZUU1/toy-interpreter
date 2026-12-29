package interpreter.model.adt;

import interpreter.exceptions.MyException;
import interpreter.model.type.IType;

import java.util.Map;

public interface IDictionary<K, V>
{
    boolean isDefined(K key);
    V lookup(K key) throws MyException;
    void put(K key, V value);
    void update(K key, V newValue) throws MyException;
    void remove(K key) throws MyException;
    Map<K, V> toMap();
    IDictionary<K, V> copy();

    IDictionary<K, V> ci();
}
