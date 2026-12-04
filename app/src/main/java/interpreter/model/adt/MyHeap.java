package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IValue;

import java.util.HashMap;
import java.util.Map;

public class MyHeap implements IHeap
{
    private Map<Integer, IValue> heap = new HashMap<>();
    private int nextFree = 1;

    @Override
    public synchronized int allocate(IValue value)
    {
        int address = this.nextFree++;
        this.heap.put(address, value);
        return address;
    }

    @Override
    public synchronized IValue get(int address) throws ADTException
    {
        if(!this.heap.containsKey(address))
        {
            throw new ADTException("map does not contain key " + address);
        }

        return this.heap.get(address);
    }

    @Override
    public synchronized void update(int address, IValue value) throws ADTException
    {
        if(!this.heap.containsKey(address))
        {
            throw new ADTException("map does not contain key " + address);
        }

        this.heap.replace(address, value);
    }

    @Override
    public synchronized boolean isDefined(int address)
    {
        return this.heap.containsKey(address);
    }

    @Override
    public synchronized Map<Integer, IValue> getContent()
    {
        return Map.copyOf(this.heap);
    }

    @Override
    public synchronized void setContent(Map<Integer, IValue> newContent)
    {
        this.heap = newContent;
    }

    @Override
    public synchronized String toString()
    {
        return this.heap.toString();
    }
}
