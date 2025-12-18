package org.kohi;

public enum TokenType {
    // 1-char Tokens.
    STAR, PLUS, MINUS, DOT, COMMA, SLASH, SEMICOLON, LEFT_BRACE, RIGHT_BRACE, SHARP, BANG, LEFT_PAREN, RIGHT_PAREN,

    // 2-char Tokens.
    BANG_EQUAL, EQUAL, EQUAL_EQUAL, GREATER, GREATER_EQUAL, LESS, LESS_EQUAL,

    // Literals.
    ID, STRING, NUMBER,

    // Keywords.
    FUNCTION, OR, AND, IF, ELSE, CLASS, TRUE, FALSE, LET, FOR, WHILE, RETURN, SUPER, PRINT, THIS, NIL,

    EOF
}


