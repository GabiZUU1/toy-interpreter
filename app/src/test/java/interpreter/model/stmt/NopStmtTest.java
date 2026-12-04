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

import java.util.Optional;

public class NopStmtTest
{
    private PrgState state;

    @BeforeEach
    void setUp()
    {
        this.state = PrgState.of(new NopStmt());
    }

    @Test
    void executeCorrect()
    {
        var res = new NopStmt().execute(this.state);
        assertEquals(Optional.empty(), res);
        assertFalse(this.state.getSymTable().isDefined("a"));
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("nop", new NopStmt().toString());
    }
}
