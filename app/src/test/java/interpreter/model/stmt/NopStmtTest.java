package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.type.IntType;
import interpreter.view.Examples;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class NopStmtTest
{
    private PrgState state;

    @BeforeEach
    void setUp()
    {
        state = PrgState.of(new VarDeclStmt("a", new IntType()));
    }

    @Test
    void executeCorrect()
    {
        var e = new NopStmt().execute(this.state);
        assertFalse(this.state.getSymTable().isDefined("a"));
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("nop", new NopStmt().toString());
    }
}
