package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Logical;
import com.keresman.inter.expr.Rel;
import com.keresman.types.Array;
import com.keresman.types.Word;

import java.util.List;

/**
 * Selects one statement by comparing a single evaluated value against cases.
 * Branches do not fall through; each branch continues after the switch unless
 * it contains a break.
 */
public final class Switch extends Stmt {

    /** One literal case value and its statement. */
    public record CaseArm(Expr value, Stmt statement) {
        /** Emits case comparisons followed by their branch bodies and default. */
        @Override
        public String toString() {
            return "CaseArm{" +
                    "value=" + value +
                    ", statement=" + statement +
                    '}';
        }
    }

    private final Expr value;
    private List<CaseArm> cases = List.of();
    private Stmt defaultStatement;

    /**
     * Creates a switch shell so it can be registered as the enclosing target
     * while its branch statements are parsed.
     *
     * @param value expression evaluated once to select a branch
     * @param sourcePosition source position of the switch keyword
     */
    public Switch(Expr value, SourcePosition sourcePosition) {
        super(sourcePosition);
        this.value = value;
        if (value.getType() instanceof Array) {
            error("Array values cannot be switched on", sourcePosition);
        }
    }

    /** Creates a builder for a switch shell. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the value and source location used by the switch. */
    public static final class Builder {
        private Expr value;
        private SourcePosition sourcePosition;

        private Builder() {
        }

        public Builder value(Expr value) {
            this.value = value;
            return this;
        }

        public Builder sourcePosition(SourcePosition sourcePosition) {
            this.sourcePosition = sourcePosition;
            return this;
        }

        /** Creates the switch shell; call {@link Switch#init(List, Stmt)} after parsing its arms. */
        public Switch build() {
            return new Switch(value, sourcePosition);
        }
    }

    /**
     * Completes the switch after its branches have been parsed.
     *
     * @param cases case values and their statements
     * @param defaultStatement statement selected when no case matches
     */
    public void init(List<CaseArm> cases, Stmt defaultStatement) {
        for (CaseArm arm : cases) {
            if (arm.value().getType() != value.getType()) {
                error("switch case type %s does not match expression type %s"
                        .formatted(arm.value().getType(), value.getType()),
                        arm.value().getSourcePosition());
            }
        }

        this.cases = List.copyOf(cases);
        this.defaultStatement = defaultStatement;
    }

    @Override
    public void generate(int beginLabel, int afterLabel) {
        after = afterLabel;
        Expr valueAddress = value instanceof Logical ? value.generate() : value.reduce();

        int[] caseLabels = new int[cases.size()];
        for (int i = 0; i < caseLabels.length; ++i) {
            caseLabels[i] = generateNewLabel();
        }
        int defaultLabel = generateNewLabel();

        for (int i = 0; i < cases.size(); i++) {
            CaseArm arm = cases.get(i);

            Rel rel = new Rel(Word.EQ,
                    valueAddress,
                    arm.value(),
                    arm.value().getSourcePosition());

            rel.jumping(caseLabels[i], FALLTHROUGH);
        }
        emit("goto L" + defaultLabel);

        for (int i = 0; i < cases.size(); i++) {
            emitLabel(caseLabels[i]);
            cases.get(i).statement().generate(caseLabels[i], afterLabel);
        }

        emitLabel(defaultLabel);
        defaultStatement.generate(defaultLabel, afterLabel);
        emit("goto L" + afterLabel);
    }
}
