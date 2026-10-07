package visitor;

import ast.*;
import symbolTable.*;

/**
 * Visitor che esegue l'analisi semantica (type checking) sull'AST.
 *
 * Durante la visita:
 *  - popola la Symbol Table con le variabili dichiarate
 *  - collega ogni NodeId al suo Attributes
 *  - verifica doppie dichiarazioni e usi di variabili non dichiarate
 *  - verifica la compatibilità di tipo negli assegnamenti e nelle
 *    operazioni binarie (INT -> FLOAT è consentita, il viceversa no)
 *  - modifica l'operatore DIVIDE in DIV_FLOAT quando almeno un operando
 *    è FLOAT (per generare la divisione con precisione 5 in dc)
 *
 * Il risultato della visita di un nodo è memorizzato in resultType.
 * In caso di errore, hasError diventa true e log contiene il messaggio.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class TypeCheckingVisitor implements IVisitor {

    private TypeDescriptor resultType;  // risultato dell'ultima visita
    private boolean hasError;           // true se c'è stato un errore
    private String log;                 // messaggio di errore

    /**
     * Inizializza il visitor e resetta la Symbol Table.
     */
    public TypeCheckingVisitor() {
        hasError = false;
        log = "";
        resultType = null;
        SymbolTable.init();
    }

    public TypeDescriptor getResultType() {
        return resultType;
    }

    public boolean hasError() {
        return hasError;
    }

    public String getLog() {
        return log;
    }

    @Override
    public void visit(NodeProgram node) {
        for (NodeDecSt nds : node.getDecSts()) {
            nds.accept(this);
        }
    }

    @Override
    public void visit(NodeDecl node) {
        // Verifica doppia dichiarazione
        if (SymbolTable.isDeclared(node.getId().getName())) {
            hasError = true;
            log = "Variabile già dichiarata";
            return;
        }
        // Inserisce la variabile nella Symbol Table e collega il NodeId
        Attributes attributes = new Attributes(node.getType());
        SymbolTable.enter(node.getId().getName(), attributes);
        node.getId().setDefinition(attributes);

        // Se c'è inizializzazione, verifica la compatibilità di tipo
        if (node.getInit() != null) {
            node.getInit().accept(this);
            TypeDescriptor varType = fromLangType(node.getType());
            if (!varType.isCompatible(resultType)) {
                hasError = true;
                log = "Tipo incompatibile per inizializzazione di " + node.getId().getName();
                return;
            }
        }
        resultType = new TypeDescriptor(TypeDescriptor.TypeKind.VOID);
    }

    @Override
    public void visit(NodeAssign node) {
        // Verifica che la variabile sia dichiarata
        Attributes attributes = SymbolTable.lookup(node.getId().getName());
        if (attributes == null) {
            hasError = true;
            log = "Variabile non dichiarata";
            return;
        }
        node.getId().setDefinition(attributes);

        // Verifica la compatibilità del tipo dell'espressione con la variabile
        node.getExpr().accept(this);
        TypeDescriptor varType = fromLangType(attributes.getType());
        if (!varType.isCompatible(resultType)) {
            hasError = true;
            log = "Tipo incompatibile per assegnamento a " + node.getId().getName();
            return;
        }
        resultType = new TypeDescriptor(TypeDescriptor.TypeKind.VOID);
    }

    @Override
    public void visit(NodePrint node) {
        Attributes attributes = SymbolTable.lookup(node.getId().getName());
        if (attributes == null) {
            hasError = true;
            log = "Variabile non dichiarata";
            return;
        }
        node.getId().setDefinition(attributes);
        resultType = new TypeDescriptor(TypeDescriptor.TypeKind.VOID);
    }

    @Override
    public void visit(NodeBinOp node) {
        node.getLeft().accept(this);
        TypeDescriptor leftType = resultType;
        node.getRight().accept(this);
        TypeDescriptor rightType = resultType;

        // Gestione errori (se entrambi errori, concatena i messaggi)
        if (leftType.isError() && rightType.isError()) {
            resultType = new TypeDescriptor(leftType.getErrorMsg() + " " + rightType.getErrorMsg());
            return;
        }
        if (leftType.isError()) {
            resultType = leftType;
            return;
        }
        if (rightType.isError()) {
            resultType = rightType;
            return;
        }

        // Se è una divisione con almeno un float, cambia operatore in DIV_FLOAT
        if (node.getOp() == LangOper.DIVIDE) {
            if (leftType.getKind() == TypeDescriptor.TypeKind.FLOAT
                    || rightType.getKind() == TypeDescriptor.TypeKind.FLOAT) {
                node.setOp(LangOper.DIV_FLOAT);
            }
        }
        resultType = leftType.combine(rightType);
    }

    @Override
    public void visit(NodeDeref node) {
        Attributes attributes = SymbolTable.lookup(node.getId().getName());
        if (attributes == null) {
            hasError = true;
            log = "Variabile non dichiarata";
            return;
        }
        node.getId().setDefinition(attributes);
        resultType = fromLangType(attributes.getType());
    }

    @Override
    public void visit(NodeConst node) {
        resultType = fromLangType(node.getType());
    }

    /**
     * Converte un LangType (INT/FLOAT) in un TypeDescriptor.
     *
     * @param langType il tipo da convertire
     * @return il TypeDescriptor corrispondente
     */
    private TypeDescriptor fromLangType(LangType langType) {
        if (langType == LangType.INT) {
            return new TypeDescriptor(TypeDescriptor.TypeKind.INT);
        }
        return new TypeDescriptor(TypeDescriptor.TypeKind.FLOAT);
    }
}