package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.inter.expr.Rel;
import com.keresman.inter.expr.Temp;
import com.keresman.types.Token;
import com.keresman.types.TypeUtils;

/**
 * A dotimes loop that evaluates its count once and iterates from
 * zero up to, but not including, that count.
 */
public final class Dotimes extends Stmt {

    private final Id variable;
    private final Expr count;
    private Stmt body;

    /**
     * Creates a counted loop and validates its iterator and count types.
     *
     * @param variable iterator initialized to zero and incremented each pass
     * @param count expression evaluated once for the iteration bound
     * @param sourcePosition location of the {@code dotimes} keyword
     */
    public Dotimes(Id variable, Expr count, SourcePosition sourcePosition) {
        super(sourcePosition);
        this.variable = variable;
        this.count = count;

        if (!TypeUtils.isNumeric(variable.getType())) {
            error("dotimes variable must numeric type", variable.getSourcePosition());
        }
        if (!TypeUtils.isNumeric(count.getType())) {
            error("dotimes count must numeric", count.getSourcePosition());
        }
    }

    /** Creates a builder for a counted loop. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the iterator, iteration count, and source location. */
    public static final class Builder {
        private Id variable;
        private Expr count;
        private SourcePosition sourcePosition;

        private Builder() {
        }

        public Builder variable(Id variable) {
            this.variable = variable;
            return this;
        }

        public Builder count(Expr count) {
            this.count = count;
            return this;
        }

        public Builder sourcePosition(SourcePosition sourcePosition) {
            this.sourcePosition = sourcePosition;
            return this;
        }

        /** Creates the loop; its body is supplied with {@link Dotimes#init(Stmt)}. */
        public Dotimes build() {
            return new Dotimes(variable, count, sourcePosition);
        }
    }

    /** Supplies the statement executed on each iteration. */
    public void init(Stmt body) {
        this.body = body;
    }

    /** Emits initialization, test, body, and iterator update instructions. */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        after = afterLabel;

        Expr countValue = count.reduce();
        Temp countAddress = new Temp(countValue.getType());
        emit(countAddress + " = " + countValue);
        emit(variable + " = 0");

        int testLabel = generateNewLabel();
        int bodyLabel = generateNewLabel();
        int updateLabel = generateNewLabel();

        emitLabel(testLabel);
        new Rel(new Token('<'),
                variable,
                countAddress,
                getSourcePosition()
        ).jumping(bodyLabel, afterLabel);

        emitLabel(bodyLabel);
        body.generate(bodyLabel, updateLabel);

        emitLabel(updateLabel);
        emit(variable + " = " + variable + " + 1");
        emit("goto L" + testLabel);
    }
}
