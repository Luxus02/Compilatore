package ast;

import symbolTable.Attributes;

/**
 * Rappresenta un identificatore (nome di variabile).
 *
 * Non estende NodeAST perché non è visitabile direttamente: viene
 * sempre contenuto in altri nodi (NodeDecl, NodeAssign, NodePrint,
 * NodeDeref). Il campo definition viene popolato durante il type
 * checking per collegare l'uso della variabile ai suoi attributi
 * (tipo, registro) presenti nella Symbol Table.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodeId {

    private String name;
    private Attributes definition; // null finché non viene fatto il type checking

    /**
     * Crea un NodeId a partire dal nome della variabile.
     *
     * @param name il nome dell'identificatore
     */
    public NodeId(String name) {
        this.name = name;
        this.definition = null;
    }

    public String getName() {
        return name;
    }

    public Attributes getDefinition() {
        return definition;
    }

    /**
     * Collega questo identificatore al suo Attributes nella Symbol Table.
     * Chiamato durante la visita di TypeCheckingVisitor.
     *
     * @param definition l'Attributes associato alla variabile
     */
    public void setDefinition(Attributes definition) {
        this.definition = definition;
    }

    @Override
    public String toString() {
        return name;
    }
}
