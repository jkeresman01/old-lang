package com.keresman.inter.stmt;

import com.keresman.inter.expr.Id;
import lombok.Builder;

/**
 * A try body paired with a recovery body for recoverable warnings.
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
    @Builder
    public TryRecover(Stmt body, Id recoveryCode, Stmt recoveryBody) {
        this.body = body;
        this.recoveryCode = recoveryCode;
        this.recoveryBody = recoveryBody;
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
