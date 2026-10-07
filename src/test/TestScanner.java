package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;

import org.junit.jupiter.api.Test;

import exceptions.LexicalException;
import scanner.Scanner;
import token.Token;
import token.TokenType;

/**
 * Test per la classe Scanner.
 * Verifica il riconoscimento dei token su file di input corretti
 * e la corretta segnalazione di errori lessicali.
 *
 * @author Kevin Kolaveri, 20049523
 */
class TestScanner {

    /**
     * Restituisce il percorso completo di un file di test dello Scanner.
     *
     * @param fileName il nome del file
     * @return il percorso completo
     */
    private String getPath(String fileName) {
        return "src/test/data/testScanner/" + fileName;
    }

    /**
     * Verifica che i caratteri di skip vengano ignorati.
     */
    @Test
    void testSkipChars() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("skipChars.txt"));

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.TYINT, tk1.getType());

        Token tk2 = scanner.nextToken();
        assertEquals(TokenType.EOF, tk2.getType());
    }

    /**
     * Verifica il riconoscimento di identificatori e parole chiave.
     */
    @Test
    void testIdKeywords() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("testIdKeyWords.txt"));

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.TYINT, tk1.getType());

        Token tk2 = scanner.nextToken();
        assertEquals(TokenType.ID, tk2.getType());
        assertEquals("inta", tk2.getValue());
    }

    /**
     * Verifica il riconoscimento dei numeri interi (inclusi quelli con zero iniziale).
     */
    @Test
    void testInts() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("testInt.txt"));

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.INT, tk1.getType());
        assertEquals("0050", tk1.getValue());

        Token tk2 = scanner.nextToken();
        assertEquals(TokenType.INT, tk2.getType());
        assertEquals("698", tk2.getValue());

        Token tk3 = scanner.nextToken();
        assertEquals(TokenType.INT, tk3.getType());
        assertEquals("560099", tk3.getValue());

        Token tk4 = scanner.nextToken();
        assertEquals(TokenType.INT, tk4.getType());
        assertEquals("1234", tk4.getValue());

        Token tk5 = scanner.nextToken();
        assertEquals(TokenType.EOF, tk5.getType());
    }

    /**
     * Verifica il riconoscimento dei numeri float (inclusi 0. e 98. con 0 cifre decimali).
     */
    @Test
    void testFloats() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("testFloat.txt"));

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.FLOAT, tk1.getType());
        assertEquals("098.8095", tk1.getValue());

        Token tk2 = scanner.nextToken();
        assertEquals(TokenType.FLOAT, tk2.getType());
        assertEquals("0.", tk2.getValue());

        Token tk3 = scanner.nextToken();
        assertEquals(TokenType.FLOAT, tk3.getType());
        assertEquals("98.", tk3.getValue());

        Token tk4 = scanner.nextToken();
        assertEquals(TokenType.FLOAT, tk4.getType());
        assertEquals("89.99999", tk4.getValue());

        Token tk5 = scanner.nextToken();
        assertEquals(TokenType.EOF, tk5.getType());
    }

    /**
     * Verifica il riconoscimento di operatori singoli e composti.
     */
    @Test
    void testOperators() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("testOpsDels.txt"));

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.PLUS, tk1.getType());

        Token tk2 = scanner.nextToken();
        assertEquals(TokenType.MINUS, tk2.getType());

        Token tk3 = scanner.nextToken();
        assertEquals(TokenType.TIMES, tk3.getType());

        Token tk4 = scanner.nextToken();
        assertEquals(TokenType.DIVIDE, tk4.getType());

        Token tk5 = scanner.nextToken();
        assertEquals(TokenType.ASSIGN, tk5.getType());

        Token tk6 = scanner.nextToken();
        assertEquals(TokenType.SEMI, tk6.getType());

        Token tk7 = scanner.nextToken();
        assertEquals(TokenType.OP_ASSIGN, tk7.getType());
        assertEquals("+=", tk7.getValue());

        Token tk8 = scanner.nextToken();
        assertEquals(TokenType.OP_ASSIGN, tk8.getType());
        assertEquals("-=", tk8.getValue());

        Token tk9 = scanner.nextToken();
        assertEquals(TokenType.OP_ASSIGN, tk9.getType());
        assertEquals("*=", tk9.getValue());

        Token tk10 = scanner.nextToken();
        assertEquals(TokenType.OP_ASSIGN, tk10.getType());
        assertEquals("/=", tk10.getValue());

        Token tk11 = scanner.nextToken();
        assertEquals(TokenType.EOF, tk11.getType());
    }

    /**
     * Verifica il riconoscimento dei token su un programma ac completo.
     */
    @Test
    void testFullProgram() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("testGenerale.txt"));

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.TYINT, tk1.getType());

        Token tk2 = scanner.nextToken();
        assertEquals(TokenType.ID, tk2.getType());
        assertEquals("temp", tk2.getValue());

        Token tk3 = scanner.nextToken();
        assertEquals(TokenType.SEMI, tk3.getType());

        Token tk4 = scanner.nextToken();
        assertEquals(TokenType.TYINT, tk4.getType());

        Token tk5 = scanner.nextToken();
        assertEquals(TokenType.ID, tk5.getType());
        assertEquals("temp1", tk5.getValue());

        Token tk6 = scanner.nextToken();
        assertEquals(TokenType.SEMI, tk6.getType());

        Token tk7 = scanner.nextToken();
        assertEquals(TokenType.ID, tk7.getType());
        assertEquals("temp", tk7.getValue());

        Token tk8 = scanner.nextToken();
        assertEquals(TokenType.OP_ASSIGN, tk8.getType());
        assertEquals("+=", tk8.getValue());

        Token tk9 = scanner.nextToken();
        assertEquals(TokenType.FLOAT, tk9.getType());
        assertEquals("5.", tk9.getValue());

        Token tk10 = scanner.nextToken();
        assertEquals(TokenType.SEMI, tk10.getType());

        Token tk11 = scanner.nextToken();
        assertEquals(TokenType.TYFLOAT, tk11.getType());

        Token tk12 = scanner.nextToken();
        assertEquals(TokenType.ID, tk12.getType());
        assertEquals("b", tk12.getValue());

        Token tk13 = scanner.nextToken();
        assertEquals(TokenType.SEMI, tk13.getType());

        Token tk14 = scanner.nextToken();
        assertEquals(TokenType.ID, tk14.getType());
        assertEquals("b", tk14.getValue());

        Token tk15 = scanner.nextToken();
        assertEquals(TokenType.ASSIGN, tk15.getType());

        Token tk16 = scanner.nextToken();
        assertEquals(TokenType.ID, tk16.getType());
        assertEquals("temp1", tk16.getValue());

        Token tk17 = scanner.nextToken();
        assertEquals(TokenType.PLUS, tk17.getType());

        Token tk18 = scanner.nextToken();
        assertEquals(TokenType.FLOAT, tk18.getType());
        assertEquals("3.2", tk18.getValue());

        Token tk19 = scanner.nextToken();
        assertEquals(TokenType.SEMI, tk19.getType());

        Token tk20 = scanner.nextToken();
        assertEquals(TokenType.PRINT, tk20.getType());

        Token tk21 = scanner.nextToken();
        assertEquals(TokenType.ID, tk21.getType());
        assertEquals("b", tk21.getValue());

        Token tk22 = scanner.nextToken();
        assertEquals(TokenType.SEMI, tk22.getType());

        Token tk23 = scanner.nextToken();
        assertEquals(TokenType.EOF, tk23.getType());
    }

    /**
     * Verifica che i caratteri illegali generino LexicalException.
     */
    @Test
    void testIllegalChars() throws FileNotFoundException {
        Scanner scanner = new Scanner(getPath("caratteriNonCaratteri.txt"));

        LexicalException ex = assertThrows(LexicalException.class, () -> {
            scanner.nextToken();
        });

        assertTrue(ex.getMessage().contains("@"));
        assertTrue(ex.getMessage().contains("1"));
    }

    /**
     * Verifica gli errori nei numeri: troppe cifre decimali e due punti.
     */
    @Test
    void testNumberErrors() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("erroriNumbers.txt"));

        LexicalException ex1 = assertThrows(LexicalException.class, () -> {
            scanner.nextToken();
        });
        assertTrue(ex1.getMessage().contains("Troppe cifre dopo il punto"));

        Token validFloat = scanner.nextToken();
        assertEquals(TokenType.FLOAT, validFloat.getType());
        assertEquals("123.123", validFloat.getValue());

        LexicalException ex2 = assertThrows(LexicalException.class, () -> {
            scanner.nextToken();
        });
        assertTrue(ex2.getMessage().contains("Carattere illegale"));
    }

    /**
     * Verifica che peekToken() non consumi l'input.
     */
    @Test
    void testPeekToken() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("testPeek.txt"));

        Token peek1 = scanner.peekToken();
        assertEquals(TokenType.TYINT, peek1.getType());

        Token peek2 = scanner.peekToken();
        assertEquals(TokenType.TYINT, peek2.getType());

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.TYINT, tk1.getType());

        Token peek3 = scanner.peekToken();
        assertEquals(TokenType.ID, peek3.getType());
        assertEquals("temp", peek3.getValue());

        Token tk2 = scanner.nextToken();
        assertEquals(TokenType.ID, tk2.getType());
        assertEquals("temp", tk2.getValue());
    }

    /**
     * Verifica che uno stream vuoto produca subito il token EOF.
     */
    @Test
    void testEof() throws FileNotFoundException, LexicalException {
        Scanner scanner = new Scanner(getPath("testEOF.txt"));

        Token tk1 = scanner.nextToken();
        assertEquals(TokenType.EOF, tk1.getType());
    }
}