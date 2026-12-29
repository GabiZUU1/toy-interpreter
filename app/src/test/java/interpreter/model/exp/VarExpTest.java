package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

public class VarExpTest
{
    private final IDictionary<String, IValue> symTable = new MyDictionary<>();
    private final IHeap heap = new MyHeap();

    @Test
    void notDefinedThrows()
    {
        var e = assertThrows(ExpressionException.class, () -> new VarExp("a").eval(this.symTable, this.heap));
        assertEquals("variable a is not defined", e.getMessage());
    }

    @Test
    void typecheckThrows() throws MyException
    {
        var ex = assertThrows(TypeCheckException.class, () -> new VarExp("a").typecheck(new MyDictionary<>()));
        assertEquals("variable a is not declared", ex.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IDictionary<String, IType> dict = new MyDictionary<>();
        dict.put("a", new IntType());

        assertEquals(new IntType(), new VarExp("a").typecheck(dict));
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("a", new VarExp("a").toString());
    }
}
