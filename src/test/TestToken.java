package test;

import org.junit.jupiter.api.Test;
import token.Token;
import token.TokenType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per la classe Token.
 * Verifica la corretta costruzione dei token e il formato del toString().
 *
 * @author Kevin Kolaveri, 20049523
 */
class TestToken {

    /**
     * Token con valore (ID): verifica campi e toString().
     */
    @Test
    void testTokenWithValue() {
        Token tk = new Token(TokenType.ID, 1, "temp");
        assertEquals(TokenType.ID, tk.getType());
        assertEquals(1, tk.getLine());
        assertEquals("temp", tk.getValue());
        assertEquals("<ID,r:1,temp>", tk.toString());
    }

    /**
     * Token senza valore (SEMI): verifica campi e toString().
     */
    @Test
    void testTokenWithoutValue() {
        Token tk = new Token(TokenType.SEMI, 3, null);
        assertEquals(TokenType.SEMI, tk.getType());
        assertEquals(3, tk.getLine());
        assertNull(tk.getValue());
        assertEquals("<SEMI,r:3>", tk.toString());
    }

    /**
     * Token EOF: verifica il formato del toString().
     */
    @Test
    void testEofToken() {
        Token tk = new Token(TokenType.EOF, 5);
        assertEquals("<EOF,r:5>", tk.toString());
    }
}