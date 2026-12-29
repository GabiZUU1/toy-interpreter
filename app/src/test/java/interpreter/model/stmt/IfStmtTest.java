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
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.view.Examples;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.datatransfer.MimeTypeParseException;
import java.util.Optional;

public class IfStmtTest
{   private PrgState state;

    @BeforeEach
    void setUp()
    {
        this.state = PrgState.of(new NopStmt());
    }

    @Test
    void executeThrows()
    {
        var e = assertThrows(StatementException.class, () -> new IfStmt(new ValueExp(new IntValue(-12)), new NopStmt(), new NopStmt()).execute(this.state));
        assertEquals("condition of the if statement is not a boolean", e.getMessage());
    }

    @Test
    void executeCorrect() throws MyException
    {
        this.state.getSymTable().put("a", new IntValue(0));

        IStmt st = new IfStmt(new ValueExp(new BoolValue(true)),
                              new AssignStmt("a", new ValueExp(new IntValue(1))),
                              new AssignStmt("a", new ValueExp(new IntValue(-1))));
        st.execute(this.state);
        assertEquals(new AssignStmt("a", new ValueExp(new IntValue(1))),
                this.state.getExeStack().pop());

        IStmt st2 = new IfStmt(new ValueExp(new BoolValue(false)),
                              new AssignStmt("a", new ValueExp(new IntValue(1))),
                              new AssignStmt("a", new ValueExp(new IntValue(-1))));
        var res = st2.execute(this.state);
        assertEquals(new AssignStmt("a", new ValueExp(new IntValue(-1))),
                this.state.getExeStack().pop());
        assertEquals(Optional.empty(), res);
    }

    @Test
    void typecheckThrows() throws MyException
    {
        IStmt stmt = new IfStmt(new ValueExp(new IntValue(1)), new NopStmt(), new NopStmt());

        var ex = assertThrows(TypeCheckException.class, () -> stmt.typecheck(new MyDictionary<>()));
        assertEquals("the condition of (if 1 then nop else nop) is not a bool", ex.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IDictionary<String, IType> dict = new MyDictionary<>();
        IStmt stmt = new IfStmt(new ValueExp(new BoolValue(true)), new VarDeclStmt("a", new IntType()), new VarDeclStmt("b", new BoolType()));

        stmt.typecheck(dict);

        assertFalse(dict.isDefined("a"));
    }

    @Test
    void toStringCorrect()
    {
        IStmt st = new IfStmt(new ValueExp(new BoolValue(true)),
                new AssignStmt("a", new ValueExp(new IntValue(1))),
                new AssignStmt("a", new ValueExp(new IntValue(-1))));

        assertEquals("(if true then a = 1 else a = -1)", st.toString());
    }
}
