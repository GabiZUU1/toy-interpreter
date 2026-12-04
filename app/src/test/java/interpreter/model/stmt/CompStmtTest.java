package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.view.Examples;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class CompStmtTest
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
        var res = new CompStmt(new VarDeclStmt("a", new IntType()), new AssignStmt("a", new ValueExp(new IntValue(12)))).execute(this.state);

        assertFalse(this.state.getExeStack().isEmpty());
        assertEquals(Optional.empty(), res);
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("(int a; a = 10)", new CompStmt(new VarDeclStmt("a", new IntType()), new AssignStmt("a", new ValueExp(new IntValue(10)))).toString());
    }
}
