package ast;

import visitor.IVisitor;

/**
 * Rappresenta un'istruzione di stampa: "print id;"
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodePrint extends NodeStm {

    private NodeId id;

    /**
     * @param id la variabile da stampare
     */
    public NodePrint(NodeId id) {
        this.id = id;
    }

    public NodeId getId() {
        return id;
    }

    @Override
    public String toString() {
        return "print " + id + ";";
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }
}