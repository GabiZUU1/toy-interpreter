package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.view.Examples;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class AssignStmtTest
{
    private PrgState state;

    @BeforeEach
    void setUp()
    {
        this.state = PrgState.of(new NopStmt());

        this.state.getSymTable().put("a", new IntValue(10));
    }

    @Test
    void executeThrows()
    {
        var e = assertThrows(StatementException.class, () -> new AssignStmt("ok", new VarExp("ok")).execute(this.state));
        assertEquals("variable ok was not declared", e.getMessage());

        var ee = assertThrows(StatementException.class, () -> new AssignStmt("a", new ValueExp(new BoolValue(false))).execute(this.state));
        assertEquals("declared type of variable a and type of the assigned expression do not match", ee.getMessage());
    }

    @Test
    void executeCorrect() throws MyException
    {
        var res = new AssignStmt("a", new ValueExp(new IntValue(123))).execute(this.state);
        assertEquals(Optional.empty(), res);
        assertEquals(new IntValue(123), new VarExp("a").eval(this.state.getSymTable(), this.state.getHeap()));
    }

    @Test
    void typecheckThrows() throws MyException
    {
        var ex1 = assertThrows(TypeCheckException.class, () -> new AssignStmt("a", new ValueExp(new IntValue(12))).typecheck(new MyDictionary<>()));
        assertEquals("variable a is not declared", ex1.getMessage());

        IDictionary<String, IType> dict = new MyDictionary<>();
        dict.put("a", new IntType());

        var ex2 = assertThrows(TypeCheckException.class, () -> new AssignStmt("a", new ValueExp(new BoolValue(true))).typecheck(dict));
        assertEquals("assignment a = true: the variable has type int, the expression has type bool", ex2.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IDictionary<String, IType> dict = new MyDictionary<>();
        dict.put("a", new IntType());

        new AssignStmt("a", new ValueExp(new IntValue(12))).typecheck(dict);

        assertEquals(new IntType(), dict.lookup("a"));
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("a = 22", new AssignStmt("a", new ValueExp(new IntValue(22))).toString());
    }
}
