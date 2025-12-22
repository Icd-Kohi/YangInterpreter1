package org.kohi;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import static org.kohi.TokenType.*;

public class Lexer {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();

    private int start = 0;
    private int current = 0;
    private int line = 0;

    private int commentCount = 0;

    private static final Map<String, TokenType> keywords;

    static{
        keywords = new HashMap<>();
        keywords.put("fn",            FUNCTION);
        keywords.put("or",            OR);
        keywords.put("and",           AND);
        keywords.put("if",            IF);
        keywords.put("else",          ELSE);
        keywords.put("class",         CLASS);
        keywords.put("true",          TRUE);
        keywords.put("false",         FALSE);
        keywords.put("let",           LET);
        keywords.put("for",           FOR);
        keywords.put("while",         WHILE);
        keywords.put("return",        RETURN);
        keywords.put("super",         SUPER);
        keywords.put("print",         PRINT);
        keywords.put("this",          THIS);
        keywords.put("nil",           NIL);
    }

    Lexer(String source){
        this.source = source;
    }

    public List<Token> scanTokens(){
        while(!isAtEnd()){
            start = current;
            scanToken();
        }

        tokens.add(new Token(EOF, "", null, line));
        return tokens;
    }

    private void scanToken(){
        char c = advance();
        switch(c){
            case '(': addToken(LEFT_PAREN); break;
            case ')': addToken(RIGHT_PAREN); break;
            case '{': addToken(LEFT_BRACE); break;
            case '}': addToken(RIGHT_BRACE); break;
            case ',': addToken(COMMA); break;
            case '.': addToken(DOT); break;
            case '-': addToken(MINUS); break;
            case '+': addToken(PLUS); break;
            case ';': addToken(SEMICOLON); break;
            case '*': addToken(STAR); break;
            case '!':
                addToken(match('=') ? BANG_EQUAL : BANG);
                break;
            case '=':
                addToken(match('=') ? EQUAL_EQUAL : EQUAL);
                break;
            case '>':
                addToken(match('=') ? GREATER_EQUAL : GREATER);
                break;
            case '<':
                addToken(match('=') ? LESS_EQUAL : LESS);
                break;
            case '/':
                if(match('/')) {
                    while(peek() != '\n' && !isAtEnd()) {
                        advance();
                    }
                }else if(match('*')){
                    // commentBlock();
                    nestedCommentBlock();
                }else {
                    addToken(SLASH);
                }
                break;
            // Thought: To build linters we probably keep track of those.
            case ' ':
            case '\r':
            case '\t':
                // Ignore whitespaces.
                break;
            case '\n':
                line++;
                break;
            case '"':
                string();
                break;

            // Lexical level error handling.
            default:
                if(isDigit(c)){
                    number();
                }else if(isAlpha(c)){
                    identifier();
                }else{
                    Yang.error(line, "Unexpected character.");
                }
                break;
        }
    }

    private void nestedCommentBlock(){
        while(!isAtEnd()) {
            if(peek() == '\n'){
               line++;
            }
            if(peek() == '*' && peekNext() == '/'){
                if(commentCount == 0){
                    if(current + 1 != source.length()){
                        advance();
                        advance();
                    }
                    break;
                }
                commentCount--;
            }else if(peek() == '/' && peekNext() == '*'){
                commentCount++;
            }
            advance();
        }
    }

    private void commentBlock(){
        while(!isAtEnd() && (peek() != '*' || peekNext() != '/')){
            if(peek() == '\n'){
                line++;
            }
            advance();
        }
        if(peek() != source.length()){
            advance();
            advance();
        }
    }

    private void identifier(){
        while(isAlphaNumeric(peek())){
            advance();
        }

        String text = source.substring(start, current);
        TokenType token = keywords.get(text);

        if(token == null){
            token = ID;
        }

        addToken(ID, token);
    }

    private boolean isAlpha(char c){
        return (c >= 'a' && c <= 'z') ||
                (c >= 'A' && c <= 'Z') ||
                c == '_';
    }

    private boolean isDigit(char c){
        return c >= '0' && c <= '9';
    }

    private boolean isAlphaNumeric(char c){
        return isAlpha(c) || isDigit(c);
    }

    private void number(){
        while(isDigit(peek())){
            advance();
        }

        if(peek() == '.' && isDigit(peekNext())){
            advance();

            while(isDigit(peek())){
                advance();
            }
        }

        addToken(NUMBER, Double.parseDouble(source.substring(start, current)));
    }

    private void string(){
        while(peek() != '"' && !isAtEnd()){
            if(peek() == '\n'){
                line++;
            }
            advance();
        }
        if(isAtEnd()){
            Yang.error(line, "Unexpected end of string");
            return;
        }

        advance();

        String value = source.substring(start + 1, current - 1);
        addToken(STRING, value);
    }

    //lookahead
    private char peek(){
        if (isAtEnd()){
            return '\0';
        }
        return source.charAt(current);
    }

    // lookahead + 1
    private char peekNext(){
        if (current + 1 >= source.length()){
            return '\0';
        }
        return source.charAt(current + 1);
    }

    private boolean match(char expected){
        if(isAtEnd()) return false;
        if(source.charAt(current) != expected) {
            return false;
        }

        current++;
        return true;
    }

    public boolean isAtEnd(){
        return current >= source.length();
    }

    private char advance(){
        current++;
        return source.charAt(current - 1);
    }

    private void addToken(TokenType type){
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal){
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }
}
