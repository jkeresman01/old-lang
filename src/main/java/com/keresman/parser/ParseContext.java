package com.keresman.parser;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.environment.Environment;
import com.keresman.inter.decls.FunctionDecl;
import com.keresman.inter.expr.FieldAccess;
import com.keresman.inter.expr.Id;
import com.keresman.inter.stmt.CleanupAction;
import com.keresman.inter.stmt.Stmt;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Type;
import com.keresman.types.WindowType;
import com.keresman.types.Word;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The state shared by all sub-parsers: the scope being parsed, the
 * program-wide tables, and what is known about the enclosing function or
 * window hook.
 */
final class ParseContext {

    /**
     * Signature information used to validate function calls.
     *
     * @param parameterTypes parameter types in declaration order
     * @param returnType result type, or {@code null} for a void function
     */
    record FunctionInfo(List<Type> parameterTypes, Type returnType) {
    }

    /**
     * A scope cleanup active during parsing.
     *
     * @param action cleanup emitted when control leaves the scope
     * @param breakTarget statement whose break leaves the scope
     */
    record ActiveCleanup(CleanupAction action, Stmt breakTarget) {
    }

    /**
     * The per-function parser state saved while a nested function or window
     * hook is parsed.
     *
     * @param symbols active symbol scope
     * @param usedStorage next available storage address
     * @param returnType expected return type, or {@code null} for void
     * @param inFunction whether parsing is inside a function or hook
     * @param returnSeen whether a return statement has been parsed
     * @param windowType active window type, if parsing a hook
     * @param windowSelf identifier representing the active hook's instance
     */
    record Snapshot(Environment symbols, int usedStorage, Type returnType,
                    boolean inFunction, boolean returnSeen,
                    WindowType windowType, Id windowSelf) {
    }

    Environment symbols;
    int usedStorage = 0;

    final Map<String, FunctionInfo> functionTable = new HashMap<>();
    final List<FunctionDecl> functions = new ArrayList<>();
    final Map<String, WindowType> windowTypes = new HashMap<>();
    final List<ActiveCleanup> activeCleanups = new ArrayList<>();

    // The function or window hook currently being parsed.
    Type currentReturnType;
    boolean inFunction;
    boolean returnSeen;
    WindowType currentWindowType;
    Id currentWindowSelf;

    /** Reserves {@code width} units of storage and returns the address of the first. */
    int allocate(int width) {
        int address = usedStorage;
        usedStorage = Math.addExact(usedStorage, width);
        return address;
    }

    /** Captures the current function and window-hook state. */
    Snapshot save() {
        return new Snapshot(symbols, usedStorage, currentReturnType, inFunction,
                returnSeen, currentWindowType, currentWindowSelf);
    }

    /** Restores state captured by {@link #save()}. */
    void restore(Snapshot saved) {
        symbols = saved.symbols();
        usedStorage = saved.usedStorage();
        currentReturnType = saved.returnType();
        inFunction = saved.inFunction();
        returnSeen = saved.returnSeen();
        currentWindowType = saved.windowType();
        currentWindowSelf = saved.windowSelf();
    }

    /** Returns whether an identifier token names a declared window type. */
    boolean isWindowTypeName(Token token) {
        return token.getTag() == Tag.ID
                && windowTypes.containsKey(((Word) token).getLexeme());
    }

    /**
     * Resolves a bare name to a field of the window whose hook is being
     * parsed, or returns null if there is no such field.
     */
    FieldAccess implicitFieldAccess(Token name, SourcePosition position) {
        if (currentWindowType == null || currentWindowSelf == null) {
            return null;
        }
        WindowType.Field field = currentWindowType.field(((Word) name).getLexeme());
        return field == null ? null : new FieldAccess(currentWindowSelf, field, position);
    }

    /** Returns active scope cleanups in innermost-first order for a return. */
    List<CleanupAction> cleanupsForReturn() {
        List<CleanupAction> cleanups = new ArrayList<>();
        for (int i = activeCleanups.size() - 1; i >= 0; i--) {
            cleanups.add(activeCleanups.get(i).action());
        }
        return cleanups;
    }

    /**
     * Returns cleanups for scopes nested inside {@code target}, in
     * innermost-first order.
     */
    List<CleanupAction> cleanupsForBreak(Stmt target) {
        List<CleanupAction> cleanups = new ArrayList<>();
        for (int i = activeCleanups.size() - 1; i >= 0; i--) {
            ActiveCleanup active = activeCleanups.get(i);
            if (active.breakTarget() == target) {
                cleanups.add(active.action());
            }
        }
        return cleanups;
    }
}