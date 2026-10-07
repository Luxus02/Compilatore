package visitor;

import ast.*;
import symbolTable.*;

/**
 * Visitor che genera il codice dc a partire dall'AST.
 *
 * Durante la visita:
 *  - assegna un registro dc a ogni variabile dichiarata (in visit(NodeDecl))
 *  - genera la stringa di codice dc per ogni nodo
 *  - segnala nel campo log eventuali errori (es. registri esauriti)
 *
 * L'assegnazione dei registri avviene al momento della visita di ogni
 * dichiarazione (non in anticipo), in modo che il codice venga prodotto
 * nell'ordine corretto e che l'errore "registri esauriti" compaia solo
 * quando effettivamente serve.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class CodeGeneratorVisitor implements IVisitor {

    private String code;      // codice dc generato finora
    private String log;       // messaggio di errore
    private boolean hasError; // true se c'è stato un errore

    /**
     * Inizializza il visitor e resetta i registri.
     */
    public CodeGeneratorVisitor() {
        code = "";
        log = "";
        hasError = false;
        Registri.init();
    }

    public String getCode() {
        return code;
    }

    public String getLog() {
        return log;
    }

    public boolean hasError() {
        return hasError;
    }

    @Override
    public void visit(NodeProgram node) {
        for (NodeDecSt nds : node.getDecSts()) {
            nds.accept(this);
            if (hasError) {
                return;
            }
        }
    }

    @Override
    public void visit(NodeDecl node) {
        // Assegna un registro alla variabile dichiarata
        Attributes attributes = node.getId().getDefinition();
        try {
            char register = Registri.newRegister();
            attributes.setRegister(register);
        } catch (RuntimeException e) {
            hasError = true;
            log = e.getMessage();
            return;
        }

        // Se c'è inizializzazione, genera codice come per un assegnamento
        if (node.getInit() != null) {
            node.getInit().accept(this);
            if (hasError) {
                return;
            }
            code += "s" + attributes.getRegister() + " ";
        }
    }

    @Override
    public void visit(NodeAssign node) {
        // Genera codice per l'espressione di destra
        node.getExpr().accept(this);
        if (hasError) {
            return;
        }
        // Memorizza il top dello stack nel registro della variabile
        Attributes attributes = node.getId().getDefinition();
        code += "s" + attributes.getRegister() + " ";
    }

    @Override
    public void visit(NodePrint node) {
        // Carica il valore, stampa e pop
        Attributes attributes = node.getId().getDefinition();
        code += "l" + attributes.getRegister() + " ";
        code += "p P ";
    }

    @Override
    public void visit(NodeBinOp node) {
        // Prima gli operandi, poi l'operatore (notazione polacca inversa)
        node.getLeft().accept(this);
        if (hasError) {
            return;
        }
        node.getRight().accept(this);
        if (hasError) {
            return;
        }
        switch (node.getOp()) {
            case PLUS:
                code += "+ ";
                break;
            case MINUS:
                code += "- ";
                break;
            case TIMES:
                code += "* ";
                break;
            case DIVIDE:
                code += "/ ";
                break;
            case DIV_FLOAT:
                // Divisione con precisione 5: setta, divide, ripristina
                code += "5 k / 0 k ";
                break;
            default:
                hasError = true;
                log = "Operatore sconosciuto: " + node.getOp();
                break;
        }
    }

    @Override
    public void visit(NodeDeref node) {
        // Carica il valore della variabile sullo stack
        Attributes attributes = node.getId().getDefinition();
        code += "l" + attributes.getRegister() + " ";
    }

    @Override
    public void visit(NodeConst node) {
        // Pusha la costante sullo stack
        code += node.getValue() + " ";
    }
}