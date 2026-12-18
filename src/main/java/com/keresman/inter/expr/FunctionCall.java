package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Type;
import com.keresman.types.Word;

import java.util.List;

/**
 * A prefix-style call expression, written {@code { name arg1 arg2 }}.
 *
 * Arguments are evaluated from left to right, then emitted as parameters
 * before the call instruction.
 */
public final class FunctionCall extends Expr {

    private final Word name;
    private final List<Expr> arguments;

    /**
     * Creates a typed function call.
     *
     * @param name function name
     * @param returnType function result type
     * @param arguments call arguments in source order
     * @param sourcePosition position of the function name
     */
    public FunctionCall(Word name, Type returnType, List<Expr> arguments, SourcePosition sourcePosition) {
        super(name, returnType, sourcePosition);
        this.name = name;
        this.arguments = List.copyOf(arguments);
    }

    /**
     * Emits the call and returns its result temporary.
     */
    @Override
    public Expr generate() {
        return invoke();
    }

    /**
     * Calls must be reduced to a temporary before they can be used as operands.
     */
    @Override
    public Expr reduce() {
        return invoke();
    }

    /** Emits arguments and the call, returning the result temporary. */
    private Expr invoke() {
        for (Expr argument : arguments) {
            emit("param " + argument.reduce());
        }

        Temp result = new Temp(getType());
        emit(result + " = call " + name + ", " + arguments.size());
        return result;
    }
}
