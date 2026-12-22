package com.keresman.types;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A named window value type with a fixed, contiguous field layout.
 *
 * Each instance reserves the total field width. The parser resolves fields
 * against this type and emits the corresponding lifecycle-hook names.
 */
public final class WindowType extends Type {

    /**
     * A window field and its byte offset within an instance.
     *
     * @param name source-level field name
     * @param type field's declared type
     * @param offset byte offset from the beginning of the instance
     */
    public record Field(String name, Type type, int offset) {
    }

    private final Map<String, Field> fields;

    /**
     * Creates a window type from its completed field layout.
     *
     * @param name source-level window name
     * @param fields fields in declaration order
     */
    public WindowType(String name, List<Field> fields) {
        super(Tag.BASIC, name, widthOf(fields));
        Map<String, Field> byName = new LinkedHashMap<>();
        for (Field field : fields) {
            byName.put(field.name(), field);
        }
        this.fields = Map.copyOf(byName);
    }

    /**
     * Looks up a field by name.
     *
     * @param name source-level field name
     * @return the matching field, or {@code null} if none exists
     */
    public Field field(String name) {
        return fields.get(name);
    }

    /** @return generated function name for this window's {@code open()} hook */
    public String openFunctionName() {
        return getLexeme() + ".open";
    }

    /** @return generated function name for this window's {@code close()} hook */
    public String closeFunctionName() {
        return getLexeme() + ".close";
    }

    /** Computes the full instance width from the declared field offsets. */
    private static int widthOf(List<Field> fields) {
        int width = 0;
        for (Field field : fields) {
            width = Math.max(width, Math.addExact(field.offset(), field.type().getWidth()));
        }
        return width;
    }
}
