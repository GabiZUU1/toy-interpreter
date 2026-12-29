package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body) implements IStmt
{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException
    {
        if(!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean result)))
        {
            throw new StatementException("condition of the while statement is not a boolean");
        }

        if(result)
        {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }

        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException
    {
        IType typeCond = cond.typecheck(typeEnv);
        if(!typeCond.equals(new BoolType()))
        {
            throw new TypeCheckException("the condition of " + this + " is not a boolean");
        }

        body.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override
    public String toString()
    {
        return "(while (" + cond + ") " + body + ")";
    }
}
