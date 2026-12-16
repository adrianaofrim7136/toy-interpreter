package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

import java.util.Optional;

public record VarDeclStmt(String name, IType type) implements IStmt {
    //S3
    @Override
    public Optional<PrgState> execute(PrgState state) throws StatementException {
        var symTable = state.getSymTable();
        if (symTable.isDefined(name))
            throw new StatementException("Variable " + name + " is already defined");
        symTable.put(name, type.defaultValue());
        return Optional.empty();
    }


    @Override
    // VarDeclStmt – the only statement that changes the environment
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (typeEnv.isDefined(name))
            throw new TypeCheckException("variable " + name + " is already declared");
        typeEnv.put(name, type);
        return typeEnv;
    }

    @Override
    public String toString() {
        return type + " " + name;
    }
}

