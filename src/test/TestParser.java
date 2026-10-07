package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;

import org.junit.jupiter.api.Test;

import parser.Parser;
import exceptions.*;
import scanner.Scanner;

/**
 * Test per la classe Parser.
 * Verifica che il Parser accetti programmi sintatticamente corretti
 * (senza lanciare eccezioni) e rifiuti quelli con errori sintattici
 * (lanciando SyntacticException).
 *
 * @author Kevin Kolaveri, 20049523
 */
class TestParser {

    /**
     * Restituisce il percorso completo di un file di test del Parser.
     *
     * @param fileName il nome del file
     * @return il percorso completo
     */
    private String getPath(String fileName) {
        return "src/test/data/testParser/" + fileName;
    }

    // ============================================================
    // FILE CORRETTI (non devono lanciare eccezioni)
    // ============================================================

    @Test
    void testSoloDich() throws FileNotFoundException {
        assertDoesNotThrow(() -> {
            Scanner scanner = new Scanner(getPath("testSoloDich.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testSoloDichPrint() throws FileNotFoundException {
        assertDoesNotThrow(() -> {
            Scanner scanner = new Scanner(getPath("testSoloDichPrint.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserCorretto1() throws FileNotFoundException {
        assertDoesNotThrow(() -> {
            Scanner scanner = new Scanner(getPath("testParserCorretto1.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserCorretto2() throws FileNotFoundException {
        assertDoesNotThrow(() -> {
            Scanner scanner = new Scanner(getPath("testParserCorretto2.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    // ============================================================
    // FILE CON ERRORI SINTATTICI (devono lanciare SyntacticException)
    // ============================================================

    @Test
    void testParserEcc0() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_0.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserEcc1() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_1.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserEcc2() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_2.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserEcc3() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_3.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserEcc4() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_4.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserEcc5() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_5.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserEcc6() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_6.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }

    @Test
    void testParserEcc7() throws FileNotFoundException {
        assertThrows(SyntacticException.class, () -> {
            Scanner scanner = new Scanner(getPath("testParserEcc_7.txt"));
            Parser parser = new Parser(scanner);
            parser.parse();
        });
    }
}
