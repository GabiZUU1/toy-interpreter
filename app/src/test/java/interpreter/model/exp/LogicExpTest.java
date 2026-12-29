package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.BoolType;
import interpreter.model.type.BoolTypeTest;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class LogicExpTest
{
    private final IDictionary<String, IValue> symTable = new MyDictionary<>();
    private final IHeap heap = new MyHeap();
    private static IExp bool(boolean b)
    {
        return new ValueExp(new BoolValue(b));
    }

    @Test
    void firstOperandNotBooleanThrows()
    {
        IExp e = new LogicExp(LogicOp.AND, new ValueExp(new IntValue(1)), bool(false));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(this.symTable, this.heap));
        assertEquals("first operand is not a boolean", ex.getMessage());
    }

    @Test
    void secondOperandNotBooleanThrows()
    {
        IExp e = new LogicExp(LogicOp.OR, bool(false), new ValueExp(new IntValue(1)));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(this.symTable, this.heap));
        assertEquals("second operand is not a boolean", ex.getMessage());
    }

    @Test
    void testAndCorrect() throws MyException
    {
        IExp e1 = new LogicExp(LogicOp.AND, bool(true), bool(true));
        IExp e2 = new LogicExp(LogicOp.AND, bool(false), bool(true));

        assertEquals(new BoolValue(true), e1.eval(this.symTable, this.heap));
        assertEquals(new BoolValue(false), e2.eval(this.symTable, this.heap));
    }

    @Test
    void testOrCorrect() throws MyException
    {
        IExp e1 = new LogicExp(LogicOp.OR, bool(true), bool(false));
        IExp e2 = new LogicExp(LogicOp.OR, bool(false), bool(false));
        IExp e3 = new LogicExp(LogicOp.OR, bool(true), bool(true));

        assertEquals(new BoolValue(true), e1.eval(this.symTable, this.heap));
        assertEquals(new BoolValue(false), e2.eval(this.symTable, this.heap));
        assertEquals(new BoolValue(true), e3.eval(this.symTable, this.heap));
    }

    @Test
    void typecheckThrows() throws MyException
    {
        IExp e1 = new LogicExp(LogicOp.AND, new ValueExp(new IntValue(2)), bool(true));
        var ex1 = assertThrows(TypeCheckException.class, () -> e1.typecheck(new MyDictionary<>()));
        assertEquals("first operand of (2 and true) is not a bool", ex1.getMessage());

        IExp e2 = new LogicExp(LogicOp.AND, bool(true), new ValueExp(new IntValue(1)));
        var ex2 = assertThrows(TypeCheckException.class, () -> e2.typecheck(new MyDictionary<>()));
        assertEquals("second operand of (true and 1) is not a bool", ex2.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IExp e = new LogicExp(LogicOp.AND, bool(true), bool(true));
        assertEquals(new BoolType(), e.typecheck(new MyDictionary<>()));
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("(true and false)", new LogicExp(LogicOp.AND, bool(true), bool(false)).toString());
    }
}
