package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import interpreter.view.Examples;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class NewStmtTest
{
    private PrgState state;

    @BeforeEach
    void setUp()
    {
        this.state = PrgState.of(new NopStmt());
    }

    @Test
    void executeCorrect() throws MyException
    {
        new VarDeclStmt("a", new RefType(new IntType())).execute(this.state);
        var res = new NewStmt("a", new ValueExp(new IntValue(10))).execute(this.state);

        assertEquals(Optional.empty(), res);
        assertEquals(new IntValue(10), this.state.getHeap().get(1));
    }

    @Test
    void varNotDeclThrows()
    {
        var e = assertThrows(StatementException.class, () -> new NewStmt("a", new ValueExp(new IntValue(0))).execute(this.state));
        assertEquals("new: a is not declared", e.getMessage());
    }

    @Test
    void varNotRefThrows() throws MyException
    {
        new VarDeclStmt("a", new IntType()).execute(this.state);
        var e = assertThrows(StatementException.class, () -> new NewStmt("a", new ValueExp(new IntValue(10))).execute(this.state));
        assertEquals("new: a is not a reference", e.getMessage());
    }

    @Test
    void varWrongTypeThrows() throws MyException
    {
        new VarDeclStmt("a", new RefType(new IntType())).execute(this.state);
        var e = assertThrows(StatementException.class, () -> new NewStmt("a", new ValueExp(new StringValue("asd"))).execute(this.state));
        assertEquals("new: asd has type string, expected int", e.getMessage());
    }

    @Test
    void typecheckThrows() throws MyException
    {
        var ex1 = assertThrows(TypeCheckException.class, () -> new NewStmt("a", new ValueExp(new IntValue(10))).typecheck(new MyDictionary<>()));
        assertEquals("new: variable a is not declared", ex1.getMessage());

        IDictionary<String, IType> dict = new MyDictionary<>();
        dict.put("a", new IntType());

        var ex2 = assertThrows(TypeCheckException.class, () -> new NewStmt("a", new ValueExp(new IntValue(1))).typecheck(dict));
        assertEquals("new: the variable has type int, the expression has type int", ex2.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IDictionary<String, IType> dict = new MyDictionary<>();
        dict.put("a", new RefType(new IntType()));
        new NewStmt("a", new ValueExp(new IntValue(10))).typecheck(dict);

        assertEquals(new RefType(new IntType()), dict.lookup("a"));
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("new(a, 1)", new NewStmt("a", new ValueExp(new IntValue(1))).toString());
    }
}
