package com.keresman.ir.text;

import com.keresman.Instr;
import com.keresman.LinearFunction;
import com.keresman.LinearFunction.Line;
import com.keresman.Op;
import com.keresman.Operand;
import com.keresman.Operand.BoolConst;
import com.keresman.Operand.FloatConst;
import com.keresman.Operand.IntConst;
import com.keresman.Operand.Var;
import com.keresman.UnOp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the compiler's textual three-address code into {@link Instr}
 * objects. This is the one place that knows the text format: if the code
 * generator changes how something is printed, adapt the patterns here.
 *
 * <p>Layout: {@code function NAME:} opens a function and {@code end NAME}
 * closes it (an {@code end} may carry a label). A label is {@code L<number>:}
 * and may stand on its own line. Lines outside functions, such as the
 * initial {@code call main, 0}, are returned untouched as the preamble.
  */
public final class IrReader {

    public record Program(List<String> preamble, List<LinearFunction> functions) {
    }

    private static final Pattern FUNCTION = Pattern.compile("^function\\s+(\\S+?)\\s*:$");
    private static final Pattern END = Pattern.compile("^end\\s+(\\S+)$");
    private static final Pattern LABEL = Pattern.compile("^(L\\d+)\\s*:\\s*(.*)$");

    private static final Pattern GOTO = Pattern.compile("^goto\\s+(\\S+)$");
    private static final Pattern COND = Pattern.compile("^(if|iffalse|iftrue)\\s+(.+?)\\s+goto\\s+(\\S+)$");
    private static final Pattern RETURN = Pattern.compile("^return\\s+(\\S+)$");
    private static final Pattern RAISE_HALT = Pattern.compile("^(raise|halt)\\s+(\\w+)\\s+(\\S+)$");
    private static final Pattern PUSH = Pattern.compile("^push_recover\\s+(\\S+)$");
    private static final Pattern PARAM = Pattern.compile("^param\\s+(.+)$");
    private static final Pattern CALL = Pattern.compile("^(?:(\\S+?)\\s*=\\s*)?call\\s+([^\\s,]+)\\s*,\\s*(\\d+)$");
    private static final Pattern ARG = Pattern.compile("^(\\S+?)\\s*=\\s*arg\\s+(\\d+)$");
    private static final Pattern RECOVER_CODE = Pattern.compile("^(\\S+?)\\s*=\\s*recover_code$");
    private static final Pattern STORE = Pattern.compile("^([^\\s\\[]+)\\s*\\[\\s*(\\S+?)\\s*\\]\\s*=\\s*(\\S+)$");
    private static final Pattern LOAD = Pattern.compile("^(\\S+?)\\s*=\\s*([^\\s\\[=]+)\\s*\\[\\s*(\\S+?)\\s*\\]$");
    private static final Pattern UNARY = Pattern.compile("^(\\S+?)\\s*=\\s*(minus\\s+|!\\s*)(\\S+)$");
    private static final Pattern BINARY = Pattern.compile("^(\\S+?)\\s*=\\s*(\\S+)\\s+(\\S+)\\s+(\\S+)$");
    private static final Pattern COPY = Pattern.compile("^(\\S+?)\\s*=\\s*(\\S+)$");

    private static final Pattern INT = Pattern.compile("-?\\d+");
    private static final Pattern FLOAT = Pattern.compile("-?\\d+\\.\\d+(?:[eE][+-]?\\d+)?");
    private static final Pattern IDENT = Pattern.compile("[A-Za-z_][A-Za-z_0-9]*");

    private IrReader() {
    }

    public static Program read(List<String> lines) {
        List<String> preamble = new ArrayList<>();
        List<LinearFunction> functions = new ArrayList<>();

        String name = null;
        List<Line> code = null;
        List<String> pending = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNo = i + 1;
            String text = lines.get(i).strip();
            if (text.isEmpty()) {
                continue;
            }

            Matcher function = FUNCTION.matcher(text);
            if (function.matches()) {
                if (code != null) {
                    throw new IrFormatException(lineNo, "function " + name + " has no 'end'");
                }
                name = function.group(1);
                code = new ArrayList<>();
                pending.clear();
                continue;
            }

            if (code == null) {
                preamble.add(text);
                continue;
            }

            Matcher label = LABEL.matcher(text);
            if (label.matches()) {
                pending.add(label.group(1));
                text = label.group(2).strip();
            }
            if (text.isEmpty()) {
                continue; // a label on its own line belongs to the next instruction
            }

            if (END.matcher(text).matches()) {
                if (!pending.isEmpty()) {
                    code.add(new Line(List.copyOf(pending), new Instr.Nop()));
                    pending.clear();
                }
                functions.add(new LinearFunction(name, code));
                code = null;
                continue;
            }

            code.add(new Line(List.copyOf(pending), parseInstr(text, lineNo)));
            pending.clear();
        }

        if (code != null) {
            throw new IrFormatException(lines.size(), "function " + name + " has no 'end'");
        }
        return new Program(preamble, functions);
    }

    private static Instr parseInstr(String text, int line) {
        Matcher m;

        if (text.equals("nop")) {
            return new Instr.Nop();
        }
        if (text.equals("pop_recover")) {
            return new Instr.PopRecover();
        }
        if (text.equals("return")) {
            return new Instr.Return(null);
        }
        if ((m = RETURN.matcher(text)).matches()) {
            return new Instr.Return(operand(m.group(1), line));
        }
        if ((m = GOTO.matcher(text)).matches()) {
            return new Instr.Jump(m.group(1));
        }
        if ((m = COND.matcher(text)).matches()) {
            return condJump(m.group(1), m.group(2), m.group(3), line);
        }
        if ((m = PUSH.matcher(text)).matches()) {
            return new Instr.PushRecover(m.group(1));
        }
        if ((m = RAISE_HALT.matcher(text)).matches()) {
            Operand code = operand(m.group(3), line);
            return m.group(1).equals("raise")
                    ? new Instr.Raise(m.group(2), code)
                    : new Instr.Halt(m.group(2), code);
        }
        if ((m = PARAM.matcher(text)).matches()) {
            return new Instr.Param(operand(m.group(1).strip(), line));
        }
        if ((m = CALL.matcher(text)).matches()) {
            Var dest = m.group(1) == null ? null : variable(m.group(1), line);
            return new Instr.Call(dest, m.group(2), Integer.parseInt(m.group(3)));
        }
        if ((m = ARG.matcher(text)).matches()) {
            return new Instr.Arg(variable(m.group(1), line), Integer.parseInt(m.group(2)));
        }
        if ((m = RECOVER_CODE.matcher(text)).matches()) {
            return new Instr.RecoverCode(variable(m.group(1), line));
        }
        if ((m = STORE.matcher(text)).matches()) {
            return new Instr.Store(variable(m.group(1), line), operand(m.group(2), line), operand(m.group(3), line));
        }
        if ((m = LOAD.matcher(text)).matches()) {
            return new Instr.Load(variable(m.group(1), line), variable(m.group(2), line), operand(m.group(3), line));
        }
        if ((m = UNARY.matcher(text)).matches()) {
            UnOp op = UnOp.fromSymbol(m.group(2).strip()).orElseThrow();
            return new Instr.Unary(variable(m.group(1), line), op, operand(m.group(3), line));
        }
        if ((m = BINARY.matcher(text)).matches()) {
            Optional<Op> op = Op.fromSymbol(m.group(3));
            if (op.isEmpty()) {
                throw new IrFormatException(line, "unknown operator '" + m.group(3) + "' in: " + text);
            }
            return new Instr.Binary(variable(m.group(1), line), operand(m.group(2), line), op.get(),
                    operand(m.group(4), line));
        }
        if ((m = COPY.matcher(text)).matches()) {
            return new Instr.Copy(variable(m.group(1), line), operand(m.group(2), line));
        }

        throw new IrFormatException(line, "unrecognized instruction: " + text);
    }

    private static Instr condJump(String keyword, String condition, String target, int line) {
        String[] tokens = condition.split("\\s+");
        Operand left;
        Op op;
        Operand right;

        Optional<Op> relational = tokens.length == 3
                ? Op.fromSymbol(tokens[1]).filter(Op::isRelational)
                : Optional.empty();

        if (relational.isPresent()) {
            left = operand(tokens[0], line);
            op = relational.get();
            right = operand(tokens[2], line);
        } else if (tokens.length == 1) {
            left = operand(tokens[0], line);
            op = Op.NE;
            right = new IntConst(0);
        } else {
            throw new IrFormatException(line,
                    "expected 'operand' or 'operand comparison operand' but found: " + condition);
        }

        if (keyword.equals("iffalse")) {
            op = op.negate();
        }
        return new Instr.CondJump(left, op, right, target);
    }

    private static Var variable(String token, int line) {
        if (!IDENT.matcher(token).matches()) {
            throw new IrFormatException(line, "expected a variable but found '" + token + "'");
        }
        return new Var(token);
    }

    private static Operand operand(String token, int line) {
        try {
            if (INT.matcher(token).matches()) {
                return new IntConst(Long.parseLong(token));
            }
        } catch (NumberFormatException e) {
            throw new IrFormatException(line, "integer out of range: " + token);
        }
        if (FLOAT.matcher(token).matches()) {
            return new FloatConst(token);
        }
        if (token.equals("true") || token.equals("false")) {
            return new BoolConst(token.equals("true"));
        }
        if (IDENT.matcher(token).matches()) {
            return new Var(token);
        }
        throw new IrFormatException(line, "expected a single operand but found '" + token
                + "' (an unreduced expression such as 'minus 1' must be put in a temporary first)");
    }
}
