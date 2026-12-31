package com.keresman.inter.stmt;

import com.keresman.inter.expr.Id;

/**
 * A protected body paired with a recovery body for recoverable warnings.
 *
 * <p>The emitted handler is dynamically scoped across function calls. A
 * recoverable raise transfers to the nearest handler and provides its code
 * through the {@code recover_code} operand.
 */
public final class TryRecover extends Stmt {

    private final Stmt body;
    private final Id recoveryCode;
    private final Stmt recoveryBody;

    /**
     * Creates a recover scope.
     *
     * @param body statements protected by the handler
     * @param recoveryCode local variable receiving the warning code
     * @param recoveryBody statements run after a recoverable warning
     */
    public TryRecover(Stmt body, Id recoveryCode, Stmt recoveryBody) {
        this.body = body;
        this.recoveryCode = recoveryCode;
        this.recoveryBody = recoveryBody;
    }

    /** Creates a builder for a tryrecover statement. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the protected body, recovery binding, and recovery body. */
    public static final class Builder {
        private Stmt body;
        private Id recoveryCode;
        private Stmt recoveryBody;

        private Builder() {
        }

        public Builder body(Stmt body) {
            this.body = body;
            return this;
        }

        public Builder recoveryCode(Id recoveryCode) {
            this.recoveryCode = recoveryCode;
            return this;
        }

        public Builder recoveryBody(Stmt recoveryBody) {
            this.recoveryBody = recoveryBody;
            return this;
        }

        /** Creates the tryrecover statement from the configured fields. */
        public TryRecover build() {
            return new TryRecover(body, recoveryCode, recoveryBody);
        }
    }

    /**
     * Emits handler setup, the protected body, and the recovery branch.
     * Normal completion removes the handler; transfer to recovery consumes it.
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        int recoveryLabel = generateNewLabel();
        int normalExitLabel = generateNewLabel();

        emit("push_recover L" + recoveryLabel);
        body.generate(beginLabel, normalExitLabel);
        emitLabel(normalExitLabel);
        new PopRecover().generate();
        emit("goto L" + afterLabel);

        emitLabel(recoveryLabel);
        emit(recoveryCode + " = recover_code");
        recoveryBody.generate(recoveryLabel, afterLabel);
    }
}
