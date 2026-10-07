package ast;

import visitor.IVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Radice dell'AST. Contiene una UNICA lista ordinata di nodi
 * dichiarazione/istruzione, così da preservare l'ordine del
 * programma sorgente (necessario per la code generation).
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodeProgram extends NodeAST {

    private List<NodeDecSt> decSts;

    /**
     * Costruttore vuoto: inizializza una lista vuota di NodeDecSt.
     */
    public NodeProgram() {
        this.decSts = new ArrayList<>();
    }

    /**
     * @param decSts lista di dichiarazioni/istruzioni
     */
    public NodeProgram(List<NodeDecSt> decSts) {
        this.decSts = decSts;
    }

    public List<NodeDecSt> getDecSts() {
        return decSts;
    }

    /**
     * Aggiunge un nodo (dichiarazione o istruzione) in coda alla lista,
     * mantenendo l'ordine di apparizione nel sorgente.
     *
     * @param decSt il nodo da aggiungere
     */
    public void addDecSt(NodeDecSt decSt) {
        decSts.add(decSt);
    }

    /**
     * Restituisce la concatenazione dei toString() di tutti i nodi,
     * uno per riga. Utile per il debug e i test.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (NodeDecSt nds : decSts) {
            sb.append(nds.toString()).append("\n");
        }
        return sb.toString();
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }
}