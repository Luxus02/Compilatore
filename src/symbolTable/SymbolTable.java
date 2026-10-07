package symbolTable;

import java.util.HashMap;
import java.util.Map;

/**
 * Symbol Table del compilatore.
 *
 * Associa il nome di ogni variabile dichiarata ai suoi Attributes
 * (tipo e registro dc). Viene popolata dal TypeCheckingVisitor durante
 * la visita delle dichiarazioni e consultata dalle fasi successive.
 *
 * La tabella è statica perché esiste una sola Symbol Table per l'intero
 * compilatore (il linguaggio ac non ha scope annidati/blocchi).
 *
 * @author Kevin Kolaveri, 20049523
 */
public class SymbolTable {

    private static Map<String, Attributes> table = new HashMap<>();

    /**
     * Svuota la Symbol Table. Utile per resettare lo stato tra un test e l'altro.
     */
    public static void init() {
        table.clear();
    }

    /**
     * Inserisce una nuova associazione nome -> Attributes.
     *
     * @param id    il nome della variabile
     * @param entry gli attributi associati
     * @return true se inserito, false se il nome era già presente
     */
    public static boolean enter(String id, Attributes entry) {
        if (table.containsKey(id)) {
            return false;
        }
        table.put(id, entry);
        return true;
    }

    /**
     * Cerca gli attributi associati a un nome.
     *
     * @param id il nome della variabile
     * @return gli Attributes associati, oppure null se non trovato
     */
    public static Attributes lookup(String id) {
        return table.get(id);
    }

    /**
     * Verifica se un nome è già stato dichiarato.
     *
     * @param id il nome da verificare
     * @return true se il nome è presente nella tabella
     */
    public static boolean isDeclared(String id) {
        return table.containsKey(id);
    }

    /**
     * @return il numero di variabili dichiarate
     */
    public static int size() {
        return table.size();
    }

    @Override
    public String toString() {
        return table.toString();
    }
}