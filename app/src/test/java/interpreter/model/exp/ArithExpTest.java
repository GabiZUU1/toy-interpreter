package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ArithExpTest
{
    private final IDictionary<String, IValue> symTable = new MyDictionary<>();
    private final IHeap heap = new MyHeap();
    private static IExp num(int n)
    {
        return new ValueExp(new IntValue(n));
    }

    @Test
    void respectsOperatorPrecedenceInTheTree() throws MyException
    {
        IExp e = new ArithExp(ArithOp.ADD, num(2),
                              new ArithExp(ArithOp.MUL, num(3), num(5)));
        IExp ee = new ArithExp(ArithOp.SUB, num(2),
                              new ArithExp(ArithOp.MUL, num(3), num(5)));

        assertEquals(new IntValue(17), e.eval(this.symTable, this.heap));
        assertEquals(new IntValue(-13), ee.eval(this.symTable, this.heap));
    }

    @Test
    void firstOperandNotIntegerThrows() throws MyException
    {
        IExp e = new ArithExp(ArithOp.ADD, new ValueExp(new BoolValue(true)), num(2));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(this.symTable, this.heap));
        assertEquals("first operand is not an integer", ex.getMessage());
    }

    @Test
    void secondOperandNotIntegerThrows() throws MyException
    {
        IExp e = new ArithExp(ArithOp.ADD, num(2), new ValueExp(new BoolValue(true)));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(this.symTable, this.heap));
        assertEquals("second operand is not an integer", ex.getMessage());
    }

    @Test
    void divisionByZeroThrows()
    {
        IExp e = new ArithExp(ArithOp.DIV, num(1), num(0));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(this.symTable, this.heap));
        assertEquals("division by zero", ex.getMessage());
    }

    @Test
    void typecheckThrows() throws MyException
    {
        IExp exp1 = new ArithExp(ArithOp.ADD, new ValueExp(new BoolValue(true)), num(2));
        var ex1 = assertThrows(TypeCheckException.class, () -> exp1.typecheck(new MyDictionary<>()));
        assertEquals("first operand of (true + 2) is not an integer", ex1.getMessage());

        IExp exp2 = new ArithExp(ArithOp.ADD, num(2), new ValueExp(new BoolValue(false)));
        var ex2 = assertThrows(TypeCheckException.class, () -> exp2.typecheck(new MyDictionary<>()));
        assertEquals("second operand of (2 + false) is not an integer", ex2.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IExp exp = new ArithExp(ArithOp.ADD, num(1), num(2));
        assertEquals(new IntType(), exp.typecheck(new MyDictionary<>()));
    }

    @Test
    void toStringCorrect() throws MyException
    {
        IExp e = new ArithExp(ArithOp.DIV, num(10), num(2));
        e.eval(this.symTable, this.heap);
        assertEquals("(10 / 2)", e.toString());
    }
}
