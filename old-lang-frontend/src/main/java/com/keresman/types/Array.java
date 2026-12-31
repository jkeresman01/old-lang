package com.keresman.types;

/**
 * An array type: a fixed number of elements of one element type.
 *
 * Array extends Type so it can be used wherever a type is expected. Its width
 * is the element count times the element width, which is what storage
 * allocation needs. A multi-dimensional array is an array whose element type
 * is itself an array, so int[2][3] is an array of 2 arrays of 3 ints.
 */
public class Array extends Type {

    private final Type elementType;

    private final int size;

    /**
     * Creates an array type.
     *
     * @param size the number of elements
     * @param elementType the type of each element, possibly another array
     * @throws IllegalArgumentException if size is not positive
     */
    public Array(int size, Type elementType) {
        super(Tag.INDEX, "[]", checkedWidth(size, elementType));
        this.elementType = elementType;
        this.size = size;
    }

    /** Returns the type of each array element. */
    public Type getElementType() {
        return elementType;
    }

    /** Returns the number of elements in this array dimension. */
    public int getSize() {
        return size;
    }

    /** Validates the dimension and computes its storage width without overflow. */
    private static int checkedWidth(int size, Type elementType) {
        if (size <= 0) {
            throw new IllegalArgumentException("Array size must be positive: " + size);
        }
        return Math.multiplyExact(size, elementType.getWidth());
    }

    /**
     * Returns the type in source-like form, for example "[2][3]int".
     *
     * @return the size in brackets followed by the element type
     */
    @Override
    public String toString() {
        return "[" + size + "]" + elementType;
    }
}