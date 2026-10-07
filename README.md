# Compilatore ac → dc

Progetto per il corso di **Fondamenti, Linguaggi e Traduttori** (Prof.ssa Paola Giannini) – a.a. 2025/2026.

## Descrizione

Questo progetto implementa un **compilatore** in Java che traduce programmi scritti nel linguaggio sorgente **ac** (Adding Calculator) nel linguaggio target **dc** (Desktop Calculator), un calcolatore stack-based che utilizza la notazione polacca inversa.

Il compilatore è realizzato seguendo i principi formali delle grammatiche context-free e degli automi a stati finiti, ed è strutturato in **4 fasi principali**, ciascuna implementata con tecniche di progettazione orientata agli oggetti (in particolare il **Visitor Pattern**).

---

## Linguaggio sorgente: ac

### Tipi di dato
| Tipo | Keyword | Descrizione |
|------|---------|-------------|
| Intero | `int` | Numero intero |
| Float | `float` | Numero a virgola mobile |

### Identificatori
- Pattern: `[a-z][a-z0-9]*`
- Iniziano con una lettera minuscola, seguita da lettere minuscole o cifre.
- Esempi: `temp`, `a1`, `nome3`

### Letterali
- **Interi**: `[0-9]+` (es. `5`, `123`, `0050`)
- **Float**: `[0-9]+\.[0-9]{0,5}` (es. `3.14`, `0.`, `98.`, `89.99999`)
    - Massimo 5 cifre decimali dopo il punto.

### Operatori e delimitatori
| Simbolo | Token | Uso |
|---------|-------|-----|
| `+` | `PLUS` | Addizione |
| `-` | `MINUS` | Sottrazione |
| `*` | `TIMES` | Moltiplicazione |
| `/` | `DIVIDE` | Divisione |
| `=` | `ASSIGN` | Assegnamento |
| `+=` `-=` `*=` `/=` | `OP_ASSIGN` | Assegnamento composto |
| `;` | `SEMI` | Terminatore di istruzione |

### Sintassi
```
Programma → (Dichiarazione | Istruzione)*
Dichiarazione → Tipo ID ; | Tipo ID = Espressione ;
Istruzione → ID OperatoreAssegno Espressione ; | print ID ;
Espressione → Termine (("+" | "-") Termine)*
Termine → Valore (("*" | "/") Valore)*
Valore → ID | INT | FLOAT
```

### Regole semantiche
- Ogni variabile deve essere dichiarata prima dell'uso.
- Non sono ammesse doppie dichiarazioni nello stesso scope.
- Gli operandi di un'operazione binaria devono avere lo stesso tipo.
- È consentita la conversione automatica `int` → `float`, ma **non** il viceversa.
- La divisione tra interi produce un intero (troncato).

---

## Linguaggio target: dc

`dc` (Desktop Calculator) è un calcolatore **stack-based** che utilizza la **notazione polacca inversa** (RPN).

### Istruzioni principali
| Istruzione | Effetto |
|------------|---------|
| `numero` | Pusha il numero sullo stack |
| `+` `-` `*` `/` | Operazioni aritmetiche (pop 2, push 1) |
| `sX` | Pop dallo stack e salva nel registro X (es. `sa`) |
| `lX` | Pusha il contenuto del registro X (es. `la`) |
| `p` | Stampa il top dello stack senza rimuoverlo |
| `P` | Pop dallo stack |
| `k` | Imposta la precisione al valore sul top dello stack |
| `q` | Esce da `dc` |

### Registri
- `dc` supporta registri con nome di un singolo carattere (`a`-`z`).
- Nel nostro compilatore usiamo solo `a`-`z` (26 registri disponibili).
- Se il programma dichiara più di 26 variabili, il compilatore segnala errore.

### Precisione
- La precisione di default è **0 cifre decimali**.
- Per divisioni float, impostiamo `5 k` prima della `/` e `0 k` dopo.

---

## Architettura del compilatore

Il compilatore è suddiviso in **4 fasi**, ognuna delle quali trasforma una rappresentazione del programma in un'altra:

```
Sorgente ac  →  [Scanner]  →  Token  →  [Parser]  →  AST
                                              ↓
                                    [Type Checking]  →  AST annotato
                                              ↓
                                    [Code Generation]  →  Codice dc
```

### 1. Analisi Lessicale (Scanner)
- Legge il file carattere per carattere.
- Riconosce token tramite un **automa a stati finiti deterministico (DFA)**.
- Ignora spazi, tab, newline e carriage return.
- Produce token di tipo: `TYINT`, `TYFLOAT`, `PRINT`, `ID`, `INT`, `FLOAT`, `PLUS`, `MINUS`, `TIMES`, `DIVIDE`, `ASSIGN`, `OP_ASSIGN`, `SEMI`, `EOF`.

### 2. Analisi Sintattica (Parser)
- Implementa un **parser a discesa ricorsiva** per una grammatica **LL(1)**.
- Costruisce l'**Abstract Syntax Tree (AST)** durante il parsing.
- Gestisce il **desugaring** degli operatori composti:
    - `x += y` → `x = x + y`
    - `x -= y` → `x = x - y`
    - `x *= y` → `x = x * y`
    - `x /= y` → `x = x / y`

### 3. Analisi Semantica (Type Checking)
- Visita l'AST con un **Visitor Pattern**.
- Popola la **Symbol Table** con le variabili dichiarate.
- Collega ogni `NodeId` al suo `Attributes` (tipo + registro).
- Verifica:
    - Doppia dichiarazione.
    - Variabile usata ma non dichiarata.
    - Compatibilità di tipo negli assegnamenti e nelle operazioni.
- Modifica l'operatore `DIVIDE` in `DIV_FLOAT` se almeno un operando è float.

### 4. Generazione del Codice (Code Generation)
- Visita l'AST con un **Visitor Pattern**.
- Assegna un **registro** (`a`-`z`) a ogni variabile dichiarata.
- Genera codice `dc` per ogni nodo:
    - `NodeConst` → push della costante.
    - `NodeDeref` → `lX` (load del registro).
    - `NodeBinOp` → codice di left, codice di right, operatore.
    - `NodeAssign` → codice dell'espressione, `sX` (store).
    - `NodePrint` → `lX p P` (load, print, pop).
    - `NodeDecl` → assegna registro, se c'è init genera codice come per assegnamento.
- Segnala errore se i registri finiscono (>26 variabili).

---

## Struttura del progetto

```
Compilatore/
├── src/
│ ├── main/
│ │ └── java/
│ │ ├── token/ # Token e TokenType
│ │ │ ├── Token.java
│ │ │ └── TokenType.java
│ │ ├── exceptions/ # Eccezioni personalizzate
│ │ │ ├── LexicalException.java
│ │ │ └── SyntacticException.java
│ │ ├── scanner/ # Analisi lessicale
│ │ │ └── Scanner.java
│ │ ├── ast/ # Nodi dell'AST
│ │ │ ├── LangType.java
│ │ │ ├── LangOper.java
│ │ │ ├── NodeAST.java
│ │ │ ├── NodeDecSt.java
│ │ │ ├── NodeDecl.java
│ │ │ ├── NodeStm.java
│ │ │ ├── NodeAssign.java
│ │ │ ├── NodePrint.java
│ │ │ ├── NodeExpr.java
│ │ │ ├── NodeBinOp.java
│ │ │ ├── NodeDeref.java
│ │ │ ├── NodeConst.java
│ │ │ ├── NodeId.java
│ │ │ └── NodeProgram.java
│ │ ├── parser/ # Analisi sintattica
│ │ │ └── Parser.java
│ │ ├── symbolTable/ # Symbol Table e supporto
│ │ │ ├── Attributes.java
│ │ │ ├── SymbolTable.java
│ │ │ ├── TypeDescriptor.java
│ │ │ └── Registri.java
│ │ ├── visitor/ # Visitor Pattern
│ │ │ ├── IVisitor.java
│ │ │ ├── TypeCheckingVisitor.java
│ │ │ └── CodeGeneratorVisitor.java
│ │ ├── main/ # Entry point
│ │ │ └── Main.java
│ │ └── test/ # Test JUnit
│ │ ├── TestToken.java
│ │ ├── TestScanner.java
│ │ ├── TestParser.java
│ │ ├── TestTypeChecking.java
│ │ └── TestCodeGenerator.java
│ └── test/
│ └── data/ # File di test
│ ├── testScanner/
│ ├── testParser/
│ ├── testTypeChecking/
│ └── testCodeGenerator/
```

---

## Come compilare ed eseguire

### Prerequisiti
- **Java 17** o superiore
- **IntelliJ IDEA** (o un altro IDE Java)
- **JUnit 5** per i test

### Compilazione
1. Apri il progetto in IntelliJ IDEA.
2. Premi **Build → Build Project**.

### Esecuzione
1. Crea una configurazione di run per la classe `main.Main`.
2. Nel campo **Program arguments**, inserisci il percorso di un file `.ac`, ad esempio:
   ```
   src/test/data/testCodeGenerator/1_assign.txt
   ```
3. Esegui.

**Da terminale:**
```bash
java -cp out/production/Compilatore main.Main src/test/data/testCodeGenerator/1_assign.txt
```

### Esecuzione del codice `dc` generato
Salva l'output in un file (es. `output.txt`) ed esegui:
```bash
dc output.txt
```

---

## Esempi

### Esempio 1: `1_assign.txt`
**Input (ac):**
```c
int temp = 1 / 6; 
print temp;
```

**Output (dc):**
```
1 6 / sa la p P
```

**Esecuzione in dc:** stampa `0`.

---

### Esempio 2: `2_divsioni.txt`
**Input (ac):**
```c
int a=0;
a += 1;
int b=6;
float temp;
temp = 1.0 / 6 + a / b;
print a;
print b;
print temp;
```

**Output (dc):**
```
0 sa la 1 + sa 6 sb 1.0 6 5 k / 0 k la lb / + sc la p P lb p P lc p P
```

**Esecuzione in dc:** stampa
```
1
6
.16666
```

---

### Esempio 3: `4_registriFiniti.txt` (errore)
**Input (ac):**
```c
int a;
int b;
...
int z;
int uno;  // 27ª variabile: registri esauriti
```

**Output:**
```
Errore di generazione: Registri esauriti (a-z)
```

---

## Test

Il progetto include test JUnit per verificare ogni fase:

| **File di test** | **Cosa testa** |
|------------------|----------------|
| `TestToken.java` | Costruzione e `toString()` dei token |
| `TestScanner.java` | Riconoscimento token su file di input |
| `TestParser.java` | Parsing di file corretti e con errori sintattici |
| `TestTypeChecking.java` | Errori semantici (doppia dichiarazione, non dichiarata, tipo incompatibile) |
| `TestCodeGenerator.java` | Codice `dc` generato e gestione registri esauriti |

### Come eseguire i test
In IntelliJ:
1. Clicca destro sulla cartella `src/test/java/test`.
2. Seleziona **Run 'All Tests'**.

Tutti i test devono passare.

---

## Scelte progettuali

### Visitor Pattern
Abbiamo scelto di usare il **Visitor Pattern** per il Type Checking e la Code Generation per:
- **Separare la logica di analisi** dalla struttura dei dati (AST).
- **Non modificare le classi dei nodi** ogni volta che aggiungiamo un'analisi.
- **Riusare il codice** in modo pulito (double dispatch).

### Divisione float
`dc` di default usa precisione 0. Per la divisione float, impostiamo `5 k` prima della `/` e `0 k` dopo:
```
1.0 6 5 k / 0 k
```
Così `1.0 / 6` produce `.16666` invece di `0`.

### Registri
Usiamo solo i registri `a`-`z` (26 disponibili). Se un programma ha più di 26 variabili, il compilatore segnala errore nel campo `log` del `CodeGeneratorVisitor` e interrompe la generazione del codice.

### Desugaring
Gli operatori composti (`+=`, `-=`, `*=`, `/=`) sono trasformati dal parser in assegnamenti semplici durante la costruzione dell'AST:
- `x += y` → `x = x + y`

Questo semplifica il type checking e la code generation.

---

## Autore

- **Nome**: Kevin Kolaveri
- **Matricola**: 20049523
- **Corso**: Fondamenti, Linguaggi e Traduttori (a.a. 2025/2026)

---

## Riferimenti

- Slide del corso "Fondamenti, Linguaggi e Traduttori" – Prof.ssa Paola Giannini.
- Fischer, Cytron, LeBlanc Jr., *"Crafting a Compiler"*, Addison-Wesley.
- Manuale di `dc`: https://www.gnu.org/software/bc/manual/dc-1.05/html_mono/dc.html