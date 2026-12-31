package com.keresman.inter.decls;

import com.keresman.inter.Node;
import com.keresman.inter.stmt.Stmt;

import java.util.List;

/**
 * A named function and its statement body.
 *
 * Generates a function label, binds incoming arguments to parameter names,
 * emits the body, and closes with the function's end marker.
 */
public final class FunctionDecl extends Node {

    private final String name;
    private final List<String> parameters;
    private final boolean returnsValue;
    private final Stmt body;

    /**
     * Creates a function declaration.
     *
     * @param name function name
     * @param parameters parameter names in call order
     * @param returnsValue whether the function returns a value
     * @param body parsed function body
     */
    public FunctionDecl(String name, List<String> parameters, boolean returnsValue, Stmt body) {
        this.name = name;
        this.parameters = List.copyOf(parameters);
        this.returnsValue = returnsValue;
        this.body = body;
    }

    /** Creates a builder for a function declaration. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the function name, parameters, return shape, and body. */
    public static final class Builder {
        private String name;
        private List<String> parameters;
        private boolean returnsValue;
        private Stmt body;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder parameters(List<String> parameters) {
            this.parameters = parameters;
            return this;
        }

        public Builder returnsValue(boolean returnsValue) {
            this.returnsValue = returnsValue;
            return this;
        }

        public Builder body(Stmt body) {
            this.body = body;
            return this;
        }

        /** Creates the declaration using the configured fields. */
        public FunctionDecl build() {
            return new FunctionDecl(name, parameters, returnsValue, body);
        }
    }

    /**
     * Emits this function as three-address code.
     */
    public void generate() {
        emit("function " + name + ":");
        for (int i = 0; i < parameters.size(); i++) {
            emit(parameters.get(i) + " = arg " + i);
        }
        int beginLabel = generateNewLabel();
        int afterLabel = generateNewLabel();
        emitLabel(beginLabel);
        body.generate(beginLabel, afterLabel);
        emitLabel(afterLabel);
        if (!returnsValue) {
            emit("return");
        }
        emit("end " + name);
    }
}
