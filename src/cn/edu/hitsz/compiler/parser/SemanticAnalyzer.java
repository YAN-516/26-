package cn.edu.hitsz.compiler.parser;

import cn.edu.hitsz.compiler.lexer.Token;
import cn.edu.hitsz.compiler.parser.table.Production;
import cn.edu.hitsz.compiler.parser.table.Status;
import cn.edu.hitsz.compiler.symtab.SymbolTable;
import cn.edu.hitsz.compiler.symtab.SourceCodeType;

import java.util.Stack;

public class SemanticAnalyzer implements ActionObserver {
    private SymbolTable symbolTable;
    /** 与语法栈同步的语义栈；元素含义：Token / "int" / null */
    private final Stack<Object> semanticStack = new Stack<>();

    @Override
    public void whenAccept(Status currentStatus) {
        // do nothing
    }

    @Override
    public void whenReduce(Status currentStatus, Production production) {
        switch (production.index()) {
            case 4 -> {
                // S -> D id
                Token idToken = (Token) semanticStack.pop();
                semanticStack.pop(); // D
                symbolTable.get(idToken.getText()).setType(SourceCodeType.Int);
                semanticStack.push(null);
            }
            case 5 -> {
                // D -> int
                semanticStack.pop(); // int token
                semanticStack.push(SourceCodeType.Int);
            }
            default -> {
                int popCount = production.body().size();
                for (int i = 0; i < popCount; i++) {
                    semanticStack.pop();
                }
                semanticStack.push(null);
            }
        }
    }

    @Override
    public void whenShift(Status currentStatus, Token currentToken) {
        semanticStack.push(currentToken);
    }

    @Override
    public void setSymbolTable(SymbolTable table) {
        this.symbolTable = table;
    }
}
