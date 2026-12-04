package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public class MyListTest
{
    private IList<IValue> lis;

    private static IValue num(int n)
    {
        return new IntValue(n);
    }

    private static IValue bool(boolean n)
    {
        return new BoolValue(n);
    }

    @BeforeEach
    void setup()
    {
        lis = new MyList<>();
        lis.add(num(10));
        lis.add(bool(false));
        lis.add(num(30));
    }

    @Test
    void addCorrect()
    {
        lis.add(bool(true));
        assertEquals(4, lis.size());
    }

    @Test
    void getThrows()
    {
        var e = assertThrows(ADTException.class, () -> lis.get(-1));
        assertEquals("index -1 is out of bounds", e.getMessage());

        var ee = assertThrows(ADTException.class, () -> lis.get(3));
        assertEquals("index 3 is out of bounds", ee.getMessage());
    }

    @Test
    void getCorrect() throws MyException
    {
        assertEquals(num(30), lis.get(2));
    }

    @Test
    void sizeCorrect()
    {
        assertEquals(3, lis.size());
    }

    @Test
    void toListCorrect()
    {
        assertInstanceOf(List.class, this.lis.toList());
        assertEquals(List.of(num(10), bool(false), num(30)), this.lis.toList());
    }

    @Test
    void concurrentAllocationsGetDistinctAddresses()
    {
        IList<Integer> list = new MyList<>();
        try (var executor = Executors.newFixedThreadPool(8))
        {
            IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> list.add(i)));
        } // waits for all the tasks
        assertEquals(10_000, list.size()); // no allocation is lost
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("[10, false, 30]", lis.toString());
    }
}
