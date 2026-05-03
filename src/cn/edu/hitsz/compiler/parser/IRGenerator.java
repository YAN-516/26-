package cn.edu.hitsz.compiler.parser;

import cn.edu.hitsz.compiler.ir.IRImmediate;
import cn.edu.hitsz.compiler.ir.IRValue;
import cn.edu.hitsz.compiler.ir.IRVariable;
import cn.edu.hitsz.compiler.ir.Instruction;
import cn.edu.hitsz.compiler.lexer.Token;
import cn.edu.hitsz.compiler.parser.table.Production;
import cn.edu.hitsz.compiler.parser.table.Status;
import cn.edu.hitsz.compiler.symtab.SymbolTable;
import cn.edu.hitsz.compiler.utils.FileUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class IRGenerator implements ActionObserver {

    private SymbolTable symbolTable;
    private final List<Instruction> instructions = new ArrayList<>();
    private final Stack<IRValue> irStack = new Stack<>();

    @Override
    public void whenShift(Status currentStatus, Token currentToken) {
        switch (currentToken.getKindId()) {
            case "id" -> irStack.push(IRVariable.named(currentToken.getText()));
            case "IntConst" -> irStack.push(IRImmediate.of(Integer.parseInt(currentToken.getText())));
            default -> irStack.push(null);
        }
    }

    @Override
    public void whenReduce(Status currentStatus, Production production) {
        switch (production.index()) {
            case 1, 2, 3 -> {
                // P -> S_list, S_list -> S Semicolon S_list, S_list -> S Semicolon
                int popCount = production.body().size();
                for (int i = 0; i < popCount; i++) {
                    irStack.pop();
                }
                irStack.push(null);
            }
            case 4 -> {
                // S -> D id
                irStack.pop(); // id
                irStack.pop(); // D
                irStack.push(null);
            }
            case 5 -> {
                // D -> int
                irStack.pop(); // int
                irStack.push(null);
            }
            case 6 -> {
                // S -> id = E
                IRValue val = irStack.pop(); // E
                irStack.pop(); // =
                IRVariable var = (IRVariable) irStack.pop(); // id
                instructions.add(Instruction.createMov(var, val));
                irStack.push(null);
            }
            case 7 -> {
                // S -> return E
                IRValue val = irStack.pop(); // E
                irStack.pop(); // return
                instructions.add(Instruction.createRet(val));
                irStack.push(null);
            }
            case 8 -> {
                // E -> E + A
                IRValue rhs = irStack.pop(); // A
                irStack.pop(); // +
                IRValue lhs = irStack.pop(); // E
                IRVariable temp = IRVariable.temp();
                instructions.add(Instruction.createAdd(temp, lhs, rhs));
                irStack.push(temp);
            }
            case 9 -> {
                // E -> E - A
                IRValue rhs = irStack.pop(); // A
                irStack.pop(); // -
                IRValue lhs = irStack.pop(); // E
                IRVariable temp = IRVariable.temp();
                instructions.add(Instruction.createSub(temp, lhs, rhs));
                irStack.push(temp);
            }
            case 11 -> {
                // A -> A * B
                IRValue rhs = irStack.pop(); // B
                irStack.pop(); // *
                IRValue lhs = irStack.pop(); // A
                IRVariable temp = IRVariable.temp();
                instructions.add(Instruction.createMul(temp, lhs, rhs));
                irStack.push(temp);
            }
            case 13 -> {
                // B -> ( E )
                irStack.pop(); // )
                IRValue val = irStack.pop(); // E
                irStack.pop(); // (
                irStack.push(val);
            }
            // case 10 (E -> A), 12 (A -> B), 14 (B -> id), 15 (B -> IntConst):
            // body size is 1, value already on stack, do nothing
            default -> {
                // no-op for single-symbol productions
            }
        }
    }

    @Override
    public void whenAccept(Status currentStatus) {
        // do nothing
    }

    @Override
    public void setSymbolTable(SymbolTable table) {
        this.symbolTable = table;
    }

    public List<Instruction> getIR() {
        return instructions;
    }

    public void dumpIR(String path) {
        FileUtils.writeLines(path, getIR().stream().map(Instruction::toString).toList());
    }
}
