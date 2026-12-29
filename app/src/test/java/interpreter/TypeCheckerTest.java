package interpreter;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.model.type.IType;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

public class TypeCheckerTest
{
    public static IDictionary<String, IType> emptyEnv()
    {
        return new MyDictionary<>();
    }

    @Test
    void allExamplesAreWellTyped() throws MyException
    {
        var programs = Examples.programs;
        for(IStmt program : programs)
        {
            program.typecheck(emptyEnv());
        }
    }
}
