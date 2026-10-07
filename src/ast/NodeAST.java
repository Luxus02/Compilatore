package ast;

import visitor.IVisitor;

/**
 * Classe astratta base di tutti i nodi dell'AST.
 *
 * Definisce il metodo accept() richiesto dal Visitor Pattern:
 * ogni nodo concreto lo implementa come visitor.visit(this),
 * abilitando il "double dispatch" verso il visitor corretto.
 *
 * @author Kevin Kolaveri, 20049523
 */
public abstract class NodeAST {

    /**
     * Accetta un visitor e gli delega la visita di questo nodo.
     *
     * @param visitor il visitor da applicare
     */
    public abstract void accept(IVisitor visitor);
}
