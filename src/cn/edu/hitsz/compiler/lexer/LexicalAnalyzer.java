package cn.edu.hitsz.compiler.lexer;

import cn.edu.hitsz.compiler.NotImplementedException;
import cn.edu.hitsz.compiler.symtab.SymbolTable;
import cn.edu.hitsz.compiler.utils.FileUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * TODO: 实验一: 实现词法分析
 * <br>
 * 你可能需要参考的框架代码如下:
 *
 * @see Token 词法单元的实现
 * @see TokenKind 词法单元类型的实现
 */
public class LexicalAnalyzer {
    private final SymbolTable symbolTable;

    public LexicalAnalyzer(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }
    private String sourceCode = "";
    private final List<Token> tokens = new ArrayList<>();
    /**
     * 从给予的路径中读取并加载文件内容
     *
     * @param path 路径
     */
    public void loadFile(String path) {
        // TODO: 词法分析前的缓冲区实现
        // 可自由实现各类缓冲区
        // 或直接采用完整读入方法
        this.sourceCode = FileUtils.readFile(path);
    }

    /**
     * 执行词法分析, 准备好用于返回的 token 列表 <br>
     * 需要维护实验一所需的符号表条目, 而得在语法分析中才能确定的符号表条目的成员可以先设置为 null
     */
    public void run() {
        // TODO: 自动机实现的词法分析过程
        int pos = 0;
        int length = sourceCode.length();

        while (pos < length) {
            char c = sourceCode.charAt(pos);
            // 1. 跳过空白字符
            if (Character.isWhitespace(c)) {
                pos++;
                continue;
            }
            // 2. 处理标识符和关键字
            if (Character.isLetter(c) || c == '_') {
                StringBuilder sb = new StringBuilder();
                while (pos < length && (Character.isLetterOrDigit(sourceCode.charAt(pos)) || sourceCode.charAt(pos) == '_')) {
                    sb.append(sourceCode.charAt(pos++));
                }
                String content = sb.toString();

                if (TokenKind.isAllowed(content)) {
                    tokens.add(Token.simple(content));
                } else {
                    tokens.add(Token.normal("id", content));
                    if (!symbolTable.has(content)) {
                        symbolTable.add(content);
                    }
                }
                continue;
            }
            // 3. 处理数字常量
            if (Character.isDigit(c)) {
                StringBuilder sb = new StringBuilder();
                if (c == '0') {
                    // 如果开头是 0，则该数字只能是 0
                    sb.append(sourceCode.charAt(pos++));
                } else {
                    // 如果开头是 1-9，则继续读取后续所有数字
                    while (pos < length && Character.isDigit(sourceCode.charAt(pos))) {
                        sb.append(sourceCode.charAt(pos++));
                    }
                }
                tokens.add(Token.normal("IntConst", sb.toString()));
                continue;
            }
            // 4. 处理特殊符号
            switch (c) {
                case '+': tokens.add(Token.simple("+")); pos++; break;
                case '-': tokens.add(Token.simple("-")); pos++; break;
                case '*': tokens.add(Token.simple("*")); pos++; break;
                case '/': tokens.add(Token.simple("/")); pos++; break;
                case '=': tokens.add(Token.simple("=")); pos++; break;
                case '(': tokens.add(Token.simple("(")); pos++; break;
                case ')': tokens.add(Token.simple(")")); pos++; break;
                case ';': tokens.add(Token.simple("Semicolon")); pos++; break;
                case ',': tokens.add(Token.simple(",")); pos++; break;
                default:
                    pos++;
            }
        }
        tokens.add(Token.eof());
    }

    /**
     * 获得词法分析的结果, 保证在调用了 run 方法之后调用
     *
     * @return Token 列表
     */
    public Iterable<Token> getTokens() {
        // TODO: 从词法分析过程中获取 Token 列表
        // 词法分析过程可以使用 Stream 或 Iterator 实现按需分析
        // 亦可以直接分析完整个文件
        // 总之实现过程能转化为一列表即可
        return tokens;
    }

    public void dumpTokens(String path) {
        FileUtils.writeLines(
            path,
            StreamSupport.stream(getTokens().spliterator(), false).map(Token::toString).toList()
        );
    }


}
