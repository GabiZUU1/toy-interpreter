package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;

import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T>
{
    private final ArrayList<T> list = new ArrayList<T>();

    @Override
    public synchronized void add(T item)
    {
        this.list.add(item);
    }

    @Override
    public synchronized T get(int index) throws MyException
    {
        if(index < 0 || index >= this.list.size())
        {
            throw new ADTException("index " + index + " is out of bounds");
        }

        return this.list.get(index);
    }

    @Override
    public synchronized int size()
    {
        return this.list.size();
    }

    @Override
    public synchronized List<T> toList()
    {
        return new ArrayList<>(this.list);
    }

    @Override
    public synchronized String toString()
    {
        return this.list.toString();
    }
}
