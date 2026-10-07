package ast;

import visitor.IVisitor;

/**
 * Rappresenta un'istruzione di assegnamento: "id = expr;"
 *
 * Nota: gli operatori composti (+=, -=, *=, /=) vengono "desugarati"
 * dal Parser e prodotti come NodeAssign con un NodeBinOp a destra.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodeAssign extends NodeStm {

    private NodeId id;
    private NodeExpr expr;

    /**
     * @param id   variabile a sinistra dell'assegnamento
     * @param expr espressione a destra
     */
    public NodeAssign(NodeId id, NodeExpr expr) {
        this.id = id;
        this.expr = expr;
    }

    public NodeId getId() {
        return id;
    }

    public NodeExpr getExpr() {
        return expr;
    }

    @Override
    public String toString() {
        return id + " = " + expr + ";";
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }
}