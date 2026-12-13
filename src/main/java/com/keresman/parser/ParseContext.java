package com.keresman.parser;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.environment.Environment;
import com.keresman.inter.decls.FunctionDecl;
import com.keresman.inter.expr.FieldAccess;
import com.keresman.inter.expr.Id;
import com.keresman.inter.stmt.Stmt;
import com.keresman.inter.stmt.WindowClose;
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

    record FunctionInfo(List<Type> parameterTypes, Type returnType) {
    }

    record ActiveWindow(WindowClose close, Stmt breakTarget) {
    }

    /** The per-function part of the state, saved while a nested one is parsed. */
    record Snapshot(Environment symbols, int usedStorage, Type returnType,
                    boolean inFunction, boolean returnSeen,
                    WindowType windowType, Id windowSelf) {
    }

    Environment symbols;
    int usedStorage = 0;

    final Map<String, FunctionInfo> functionTable = new HashMap<>();
    final List<FunctionDecl> functions = new ArrayList<>();
    final Map<String, WindowType> windowTypes = new HashMap<>();
    final List<ActiveWindow> activeWindows = new ArrayList<>();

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

    Snapshot save() {
        return new Snapshot(symbols, usedStorage, currentReturnType, inFunction,
                returnSeen, currentWindowType, currentWindowSelf);
    }

    void restore(Snapshot saved) {
        symbols = saved.symbols();
        usedStorage = saved.usedStorage();
        currentReturnType = saved.returnType();
        inFunction = saved.inFunction();
        returnSeen = saved.returnSeen();
        currentWindowType = saved.windowType();
        currentWindowSelf = saved.windowSelf();
    }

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

    List<WindowClose> cleanupsForReturn() {
        List<WindowClose> cleanups = new ArrayList<>();
        for (int i = activeWindows.size() - 1; i >= 0; i--) {
            cleanups.add(activeWindows.get(i).close());
        }
        return cleanups;
    }

    List<WindowClose> cleanupsForBreak(Stmt target) {
        List<WindowClose> cleanups = new ArrayList<>();
        for (int i = activeWindows.size() - 1; i >= 0; i--) {
            ActiveWindow active = activeWindows.get(i);
            if (active.breakTarget() == target) {
                cleanups.add(active.close());
            }
        }
        return cleanups;
    }
}