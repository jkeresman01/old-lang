package com.keresman.inter.stmt;

import com.keresman.inter.Node;
import com.keresman.inter.expr.Id;
import com.keresman.types.WindowType;

/**
 * Cleanup action that invokes a window type's {@code close()} hook.
 */
public final class WindowClose extends Node implements CleanupAction {

    private final Id instance;
    private final WindowType type;

    /**
     * Creates a close action for one window instance.
     *
     * @param instance instance passed to the lifecycle hook
     * @param type window type providing the close-hook entry point
     */
    public WindowClose(Id instance, WindowType type) {
        this.instance = instance;
        this.type = type;
    }

    /**
     * Emits the instance argument and close-hook call.
     */
    @Override
    public void generate() {
        emit("param " + instance);
        emit("call " + type.closeFunctionName() + ", 1");
    }
}
