package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.ArrayElementId;
import com.keresman.inter.expr.Arith;
import com.keresman.inter.expr.Constant;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.inter.expr.Rel;
import com.keresman.inter.expr.Temp;
import com.keresman.types.Array;
import com.keresman.types.Token;
import com.keresman.types.Type;
import com.keresman.types.Word;

import java.util.Objects;

/**
 * Iterates over an array in element-width byte offsets. The implicit
 * {@code it} binding accesses the current array element directly.
 */
public final class Foreach extends Stmt {

    private final Array arrayType;
    private final Expr initialOffset;
    private final Temp baseOffset;
    private final Temp offset;
    private Stmt body;
    private final ArrayElementId element;

    private Foreach(Builder builder) {
        super(Objects.requireNonNull(builder.sourcePosition, "sourcePosition"));
        this.arrayType = Objects.requireNonNull(builder.arrayType, "arrayType");
        this.initialOffset = builder.initialOffset;
        this.baseOffset = initialOffset == null ? null : new Temp(Type.INT);
        this.offset = new Temp(Type.INT);

        Expr elementOffset = baseOffset == null
                ? offset
                : new Arith(new Token('+'), baseOffset, offset, builder.sourcePosition);

        this.element = ArrayElementId.builder()
                .name(builder.elementName)
                .type(arrayType.getElementType())
                .relativeAddress(builder.elementAddress)
                .sourcePosition(builder.sourcePosition)
                .arrayId(builder.arrayId)
                .byteOffset(elementOffset)
                .build();
    }

    /** Creates a builder for a foreach loop and its write-through binding. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the source array and implicit {@code it} binding. */
    public static final class Builder {
        private Id arrayId;
        private Array arrayType;
        private Expr initialOffset;
        private Word elementName;
        private int elementAddress = -1;
        private SourcePosition sourcePosition;

        private Builder() {
        }

        public Builder arrayId(Id arrayId) {
            this.arrayId = arrayId;
            return this;
        }

        public Builder arrayType(Array arrayType) {
            this.arrayType = arrayType;
            return this;
        }

        public Builder initialOffset(Expr initialOffset) {
            this.initialOffset = initialOffset;
            return this;
        }

        public Builder elementName(Word elementName) {
            this.elementName = elementName;
            return this;
        }

        public Builder elementAddress(int elementAddress) {
            this.elementAddress = elementAddress;
            return this;
        }

        public Builder sourcePosition(SourcePosition sourcePosition) {
            this.sourcePosition = sourcePosition;
            return this;
        }

        /** Creates the loop after validating its required fields. */
        public Foreach build() {
            Objects.requireNonNull(arrayId, "arrayId");
            Objects.requireNonNull(arrayType, "arrayType");
            Objects.requireNonNull(elementName, "elementName");
            Objects.requireNonNull(sourcePosition, "sourcePosition");
            if (elementAddress < 0) {
                throw new IllegalStateException("elementAddress must be non-negative");
            }
            return new Foreach(this);
        }
    }

    /** Supplies the statement executed for each array element. */
    public void init(Stmt body) {
        this.body = body;
    }

    /** Returns the alias used for the current element inside the loop body. */
    public ArrayElementId getElement() {
        return element;
    }

    @Override
    public void generate(int beginLabel, int afterLabel) {
        after = afterLabel;

        if (baseOffset != null) {
            emit(baseOffset + " = " + initialOffset.generate());
        }
        emit(offset + " = 0");

        int testLabel = generateNewLabel();
        int bodyLabel = generateNewLabel();
        int updateLabel = generateNewLabel();

        emitLabel(testLabel);
        new Rel(new Token('<'), offset, new Constant(arrayType.getWidth(), getSourcePosition()),
                getSourcePosition()).jumping(bodyLabel, afterLabel);

        emitLabel(bodyLabel);
        body.generate(bodyLabel, updateLabel);

        emitLabel(updateLabel);
        emit(offset + " = " + offset + " + " + arrayType.getElementType().getWidth());
        emit("goto L" + testLabel);
    }
}
