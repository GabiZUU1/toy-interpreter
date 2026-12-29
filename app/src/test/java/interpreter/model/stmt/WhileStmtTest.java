package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class WhileStmtTest
{
    private PrgState state;

    @BeforeEach
    void setUp() throws MyException
    {
        this.state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(this.state);
        new AssignStmt("v", new ValueExp(new IntValue(-1))).execute(this.state);
    }

    @Test
    void notBooleanThrows()
    {
        var e = assertThrows(StatementException.class, () -> new WhileStmt(new ValueExp(new IntValue(23)), new NopStmt()).execute(this.state));
        assertEquals("condition of the while statement is not a boolean", e.getMessage());
    }

    @Test
    void whileRuns0Times() throws MyException
    {
        new WhileStmt(new ValueExp(new BoolValue(false)), new AssignStmt("v", new ValueExp(new IntValue(110)))).execute(this.state);
        assertEquals(new IntValue(-1), new VarExp("v").eval(this.state.getSymTable(), this.state.getHeap()));
    }

    @Test
    void whileRuns1Time() throws MyException
    {
        IStmt st = new WhileStmt(new RelationalExp(RelOp.EQ, new VarExp("v"), new ValueExp(new IntValue(-1))),
                                 new AssignStmt("v", new ValueExp(new IntValue(10))));
        var res = st.execute(this.state);

        assertEquals(Optional.empty(), res);
        assertEquals(new AssignStmt("v", new ValueExp(new IntValue(10))), this.state.getExeStack().pop());
    }

    @Test
    void whileRunsSeveralTimes() throws MyException
    {
        IStmt st = new WhileStmt(new RelationalExp(RelOp.LE, new VarExp("v"), new ValueExp(new IntValue(4))),
                                 new AssignStmt("v", new ArithExp(ArithOp.ADD, new VarExp("v"), new ValueExp(new IntValue(1)))));
        st.execute(this.state);

        while(!this.state.getExeStack().isEmpty())
        {
            this.state.getExeStack().pop().execute(this.state);
        }

        assertEquals(new IntValue(5), new VarExp("v").eval(this.state.getSymTable(), this.state.getHeap()));
    }

    @Test
    void typecheckThrows() throws MyException
    {
        IStmt stmt = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());

        var ex = assertThrows(TypeCheckException.class, () -> stmt.typecheck(new MyDictionary<>()));
        assertEquals("the condition of (while (1) nop) is not a boolean", ex.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IStmt stmt = new WhileStmt(new ValueExp(new BoolValue(true)), new VarDeclStmt("a", new IntType()));
        IDictionary<String, IType> dict = new MyDictionary<>();

        stmt.typecheck(dict);

        assertFalse(dict.isDefined("a"));
    }

    @Test
    void toStringCorrect()
    {
        IStmt st = new WhileStmt(new ValueExp(new BoolValue(true)), new AssignStmt("v", new ArithExp(ArithOp.ADD, new VarExp("v"), new ValueExp(new IntValue(1)))));
        assertEquals("(while (true) v = (v + 1))", st.toString());
    }
}
