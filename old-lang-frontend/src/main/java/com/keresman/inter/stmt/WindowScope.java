package com.keresman.inter.stmt;

import com.keresman.inter.expr.Id;
import com.keresman.types.WindowType;

/**
 * A lexical scope that owns one window instance.
 *
 * Generation invokes {@code open()}, emits the body, and places the normal
 * {@code close()} call at the body's exit. {@link Break} and {@link Return}
 * carry explicit cleanup actions for control-flow paths that bypass it.
 */
public final class WindowScope extends Stmt {

    private final Id instance;
    private final WindowType type;
    private final Stmt body;

    /**
     * Creates a scope for a window instance and its statements.
     *
     * @param instance instance allocated for this scope
     * @param type window definition and field layout
     * @param body statements executed while the instance is open
     */
    public WindowScope(Id instance, WindowType type, Stmt body) {
        this.instance = instance;
        this.type = type;
        this.body = body;
    }

    /** Creates a builder for a window scope. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the scoped instance, type, and body. */
    public static final class Builder {
        private Id instance;
        private WindowType type;
        private Stmt body;

        private Builder() {
        }

        public Builder instance(Id instance) {
            this.instance = instance;
            return this;
        }

        public Builder type(WindowType type) {
            this.type = type;
            return this;
        }

        public Builder body(Stmt body) {
            this.body = body;
            return this;
        }

        /** Creates the scope from the configured fields. */
        public WindowScope build() {
            return new WindowScope(instance, type, body);
        }
    }

    /**
     * Emits open, body, and normal-exit cleanup code.
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        emit("param " + instance);
        emit("call " + type.openFunctionName() + ", 1");

        int cleanupLabel = generateNewLabel();
        body.generate(beginLabel, cleanupLabel);
        emitLabel(cleanupLabel);
        new WindowClose(instance, type).generate();
    }
}
