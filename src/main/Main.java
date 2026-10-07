package main;

import java.io.FileNotFoundException;
import ast.NodeProgram;
import parser.Parser;
import exceptions.*;
import scanner.Scanner;
import visitor.CodeGeneratorVisitor;
import visitor.TypeCheckingVisitor;

/**
 * Entry point del compilatore ac -> dc.
 *
 * Esegue in sequenza le 4 fasi del compilatore sul file sorgente
 * passato come argomento:
 *  1. Scanner      (analisi lessicale)
 *  2. Parser       (analisi sintattica, costruzione AST)
 *  3. TypeChecking (analisi semantica)
 *  4. CodeGenerator(generazione codice dc)
 *
 * Uso: java main.Main <file.ac>
 *
 * @author Kevin Kolaveri, 20049523
 */
public class Main {

    public static void main(String[] args) {
        // Verifica che sia stato passato esattamente un argomento
        if (args.length != 1) {
            System.out.println("Uso: java Main <file.ac>");
            return;
        }

        try {
            String fileName = args[0];

            // Fase 1 e 2: scanner + parser -> AST
            Scanner scanner = new Scanner(fileName);
            Parser parser = new Parser(scanner);
            NodeProgram nodeProgram = parser.parse();

            // Fase 3: type checking
            TypeCheckingVisitor visitor = new TypeCheckingVisitor();
            nodeProgram.accept(visitor);
            if (visitor.hasError()) {
                System.out.println("Errore semantico: " + visitor.getLog());
                return;
            }

            // Fase 4: code generation
            CodeGeneratorVisitor codeGeneratorVisitor = new CodeGeneratorVisitor();
            nodeProgram.accept(codeGeneratorVisitor);
            if (codeGeneratorVisitor.hasError()) {
                System.out.println("Errore di generazione: " + codeGeneratorVisitor.getLog());
                return;
            }

            // Stampa del codice dc generato
            System.out.println(codeGeneratorVisitor.getCode());

        } catch (FileNotFoundException e) {
            System.err.println("File non trovato: " + e.getMessage());
        } catch (SyntacticException e) {
            System.err.println("Errore sintattico: " + e.getMessage());
        }
    }
}











