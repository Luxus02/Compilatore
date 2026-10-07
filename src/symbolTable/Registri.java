package symbolTable;

/**
 * Gestore dei registri dc.
 *
 * dc supporta registri con nome di un singolo carattere. In questo
 * compilatore usiamo solo i registri minuscoli 'a'-'z' (26 disponibili).
 *
 * Il metodo newRegister() assegna il prossimo registro disponibile;
 * se i registri sono esauriti, lancia RuntimeException, che il
 * CodeGeneratorVisitor cattura per segnalare l'errore nel campo log.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class Registri {

    /** Prossimo registro da assegnare (inizia da 'a'). */
    private static char current = 'a';

    /**
     * Riporta il contatore dei registri a 'a'.
     * Utile per resettare lo stato tra un test e l'altro.
     */
    public static void init() {
        current = 'a';
    }

    /**
     * Restituisce il prossimo registro disponibile e incrementa il contatore.
     *
     * @return il registro assegnato ('a'-'z')
     * @throws RuntimeException se i registri sono esauriti
     */
    public static char newRegister() {
        if (current > 'z') {
            throw new RuntimeException("Registri esauriti (a-z)");
        }
        char result = current;
        current++;
        return result;
    }
}