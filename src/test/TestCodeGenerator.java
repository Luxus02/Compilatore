package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;

import org.junit.jupiter.api.Test;

import ast.NodeProgram;
import parser.Parser;
import exceptions.*;
import scanner.Scanner;
import visitor.TypeCheckingVisitor;
import visitor.CodeGeneratorVisitor;

/**
 * Test per il CodeGeneratorVisitor.
 * Verifica che il codice dc generato sia corretto per programmi
 * ben formati e che venga segnalato l'errore di registri esauriti
 * per il file 4_registriFiniti.txt.
 *
 * @author Kevin Kolaveri, 20049523
 */
class TestCodeGenerator {

    /**
     * Restituisce il percorso completo di un file di test del code generator.
     *
     * @param fileName il nome del file
     * @return il percorso completo
     */
    private String getPath(String fileName) {
        return "src/test/data/testCodeGenerator/" + fileName;
    }

    // ============================================================
    // FILE CORRETTI
    // ============================================================

    @Test
    void test1Assign() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("1_assign.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor typeCheckingVisitor = new TypeCheckingVisitor();
        nodeProgram.accept(typeCheckingVisitor);
        assertFalse(typeCheckingVisitor.hasError());

        CodeGeneratorVisitor codeGeneratorVisitor = new CodeGeneratorVisitor();
        nodeProgram.accept(codeGeneratorVisitor);
        assertFalse(codeGeneratorVisitor.hasError());

        System.out.println(codeGeneratorVisitor.getCode());
    }

    @Test
    void test2Divsioni() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("2_divsioni.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor typeCheckingVisitor = new TypeCheckingVisitor();
        nodeProgram.accept(typeCheckingVisitor);
        assertFalse(typeCheckingVisitor.hasError());

        CodeGeneratorVisitor codeGeneratorVisitor = new CodeGeneratorVisitor();
        nodeProgram.accept(codeGeneratorVisitor);
        assertFalse(codeGeneratorVisitor.hasError());

        System.out.println(codeGeneratorVisitor.getCode());
    }

    @Test
    void test3Generale() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("3_generale.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor typeCheckingVisitor = new TypeCheckingVisitor();
        nodeProgram.accept(typeCheckingVisitor);
        assertFalse(typeCheckingVisitor.hasError());

        CodeGeneratorVisitor codeGeneratorVisitor = new CodeGeneratorVisitor();
        nodeProgram.accept(codeGeneratorVisitor);
        assertFalse(codeGeneratorVisitor.hasError());

        System.out.println(codeGeneratorVisitor.getCode());
    }

    // ============================================================
    // FILE CON ERRORE DI GENERAZIONE (registri esauriti)
    // ============================================================

    @Test
    void test4RegistriFiniti() throws FileNotFoundException, SyntacticException {
        Scanner scanner = new Scanner(getPath("4_registriFiniti.txt"));
        Parser parser = new Parser(scanner);
        NodeProgram nodeProgram = parser.parse();

        TypeCheckingVisitor typeCheckingVisitor = new TypeCheckingVisitor();
        nodeProgram.accept(typeCheckingVisitor);
        assertFalse(typeCheckingVisitor.hasError());

        CodeGeneratorVisitor codeGeneratorVisitor = new CodeGeneratorVisitor();
        nodeProgram.accept(codeGeneratorVisitor);
        assertTrue(codeGeneratorVisitor.hasError());

        assertTrue(codeGeneratorVisitor.getLog().contains("Registri esauriti"));
        assertTrue(codeGeneratorVisitor.getCode().contains("la p P "));
    }
}