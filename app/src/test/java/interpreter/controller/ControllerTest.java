package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest
{
    @TempDir
    private Path dir;

    private PrgState run(IStmt program) throws MyException, InterruptedException
    {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, this.dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep(); // display off
        return state;
    }

    @Test
    void example1Prints2() throws MyException, InterruptedException
    {
        PrgState st = run(Examples.ex1());

        assertTrue(st.getExeStack().isEmpty());
        assertEquals(new IntValue(2), st.getOut().get(0));
    }

    @Test
    void example2Prints18() throws MyException, InterruptedException
    {
        PrgState st = run(Examples.ex2());

        assertTrue(st.getExeStack().isEmpty());
        assertEquals(new IntValue(18), st.getOut().get(0));
    }

    @Test
    void example3Prints2() throws MyException, InterruptedException
    {
        PrgState st = run(Examples.ex3());

        assertTrue(st.getExeStack().isEmpty());
        assertEquals(new IntValue(2), st.getOut().get(0));
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.ex4(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }
    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        run(Examples.ex1());
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void removeCompletedPrgKeepsOnlyRunning() throws MyException
    {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.getExeStack().pop();
        Controller controller = new Controller(new Repository(running, this.dir.resolve("log.txt").toString()), false);

        List<PrgState> result = controller.removeCompletedPrg(List.of(running, completed));

        assertEquals(1, result.size());
        assertSame(running, result.getFirst());
    }

    @Test
    void ex11GivesExpectedResult() throws MyException, InterruptedException
    {
        PrgState st = PrgState.of(Examples.ex11());
        new Controller(new Repository(st, this.dir.resolve("log.txt").toString()), false).allStep();

        assertEquals("{a=(1, int), v=32}", st.getSymTable().toString());
        assertEquals("{1=30}", st.getHeap().toString());
        assertEquals("[30, 30, 32, 32]", st.getOut().toList().stream().map(v -> ((IntValue) v).val()).sorted().toList().toString());
    }
}
