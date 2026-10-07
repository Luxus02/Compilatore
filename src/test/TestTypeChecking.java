package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;

import org.junit.jupiter.api.Test;

import ast.NodeProgram;
import parser.Parser;
import exceptions.*;
import scanner.Scanner;
import visitor.TypeCheckingVisitor;

/**
 * Test per il TypeCheckingVisitor.
 * Verifica che programmi corretti dal punto di vista semantico non
 * producano errori e che programmi con errori semantici (doppia
 * dichiarazione, variabile non dichiarata, tipo incompatibile)
 * vengano segnalati con hasError() == true.
 *
 * @author Kevin Kolaveri, 20049523
 */
class TestTypeChecking {

    /**
     * Restituisce il percorso completo di un file di test del type checking.
     *
     * @param fileName il nome del file
     * @return il percorso completo
     */
    private String getPath(String fileName) {
        return "src/test/data/testTypeChecking/" + fileName;
    }

    // ============================================================
    // FILE CORRETTI (hasError() == false)
    // ============================================================

    @Test
    void test5Corretto() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("5_corretto.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor visitor = new TypeCheckingVisitor();
        nodeProgram.accept(visitor);

        assertFalse(visitor.hasError());
    }

    @Test
    void test6Corretto() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("6_corretto.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor visitor = new TypeCheckingVisitor();
        nodeProgram.accept(visitor);

        assertFalse(visitor.hasError());
    }

    @Test
    void test7Corretto() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("7_corretto.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor visitor = new TypeCheckingVisitor();
        nodeProgram.accept(visitor);

        assertFalse(visitor.hasError());
    }

    // ============================================================
    // FILE CON ERRORI SEMANTICI (hasError() == true)
    // ============================================================

    @Test
    void test1DicRipetute() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("1_dicRipetute.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor visitor = new TypeCheckingVisitor();
        nodeProgram.accept(visitor);

        assertTrue(visitor.hasError());
    }

    @Test
    void test2IdNonDec() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("2_idNonDec.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor visitor = new TypeCheckingVisitor();
        nodeProgram.accept(visitor);

        assertTrue(visitor.hasError());
    }

    @Test
    void test3IdNonDec() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("3_idNonDec.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram program = parser.parse();

        TypeCheckingVisitor visitor = new TypeCheckingVisitor();
        program.accept(visitor);

        assertTrue(visitor.hasError());
    }

    @Test
    void test4TipoNonCompatibile() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("4_tipoNonCompatibile.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor visitor = new TypeCheckingVisitor();
        nodeProgram.accept(visitor);

        assertTrue(visitor.hasError());
    }
}