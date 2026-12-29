package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class ForkStmtTest
{
    private PrgState state;

    @BeforeEach
    void setUp()
    {
        this.state = PrgState.of(new NopStmt());
    }

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures()
            throws MyException
    {
        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(parent);
        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap()); // shared
        assertSame(parent.getOut(), child.getOut()); // shared
        assertNotSame(parent.getSymTable(), child.getSymTable()); // a copy

        child.oneStep(); // v = 32 in the child

        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IDictionary<String, IType> dict = new MyDictionary<>();
        new ForkStmt(new VarDeclStmt("a", new IntType())).typecheck(dict);

        assertFalse(dict.isDefined("a"));
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("fork(v = 1)", new ForkStmt(new AssignStmt("v", new ValueExp(new IntValue(1)))).toString());
    }
}