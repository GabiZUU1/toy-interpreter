package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GarbageCollectorTest
{
    // the state of Ex9 after new(v, 30): v -> (3, int), a -> (2, Ref(int))
    private final List<IValue> symTable = List.of(
            new RefValue(3, new IntType()), new RefValue(2, new RefType(new IntType())));

    private final Map<Integer, IValue> heap = Map.of(
            1, new IntValue(20), 2, new RefValue(1, new IntType()),
            3, new IntValue(30), 4, new IntValue(7));


    @TempDir
    private Path dir;

    @Test
    void keepsTheLocationsReachableThroughTheHeap()
    {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTable);
        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);
        assertEquals(Set.of(1, 2, 3), kept.keySet()); // 4 is garbage, 1 is not
    }

    @Test
    void unreachableLocationsAreRemoved()
    {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTable);
        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);
        assertFalse(kept.containsKey(4));
    }

    @Test
    void locationReachableFromChildIsKept() throws MyException
    {
        PrgState state = PrgState.of(new NopStmt());
        PrgState child = new ForkStmt(new NopStmt()).execute(state).orElseThrow();

        int adr1 = state.getHeap().allocate(new IntValue(10));
        int adr2 = state.getHeap().allocate(new IntValue(45));

        child.getSymTable().put("r", new RefValue(adr1, new IntType()));

        new Controller(new Repository(state, this.dir.resolve("log.txt").toString()), false).collectGarbage(List.of(state, child));

        assertTrue(state.getHeap().isDefined(adr1));
        assertFalse(state.getHeap().isDefined(adr2));
    }
}
