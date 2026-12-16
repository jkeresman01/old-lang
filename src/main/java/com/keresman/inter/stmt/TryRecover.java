package com.keresman.inter.stmt;

import com.keresman.inter.expr.Id;

/**
 * A try body paired with a recovery body for recoverable warnings.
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
