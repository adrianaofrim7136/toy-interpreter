package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

public record PrintStmt(IExp exp) implements IStmt {
    // S4
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();
        IValue val = exp.eval(symTable, heap);
        state.getOut().add(val);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "print(" + exp + ")";
    }
}