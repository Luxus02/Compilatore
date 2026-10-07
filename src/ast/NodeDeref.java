package ast;

import visitor.IVisitor;

/**
 * Rappresenta il "right-value" di una variabile: il suo valore
 * quando viene usata all'interno di un'espressione (es. la 'x' in "x + 3").
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodeDeref extends NodeExpr {

    private NodeId id;

    /**
     * @param id l'identificatore di cui si vuole il valore
     */
    public NodeDeref(NodeId id) {
        this.id = id;
    }

    public NodeId getId() {
        return id;
    }

    @Override
    public String toString() {
        return id.toString();
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }
}