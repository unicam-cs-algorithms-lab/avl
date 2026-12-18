# Alberi AVL — Laboratorio ASDL

## Obiettivi dell'esercitazione

Realizzare il **ribilanciamento di un albero AVL dopo l'inserimento**, applicando rotazioni semplici e doppie a un albero binario di ricerca con nodi collegati.

Il lavoro concentra l'attenzione su:

- proprietà BST e **invariante di bilanciamento AVL**;
- altezze memorizzate nei nodi, aggiornate senza visitare ogni volta il sottoalbero;
- fattore di bilanciamento `height(left) - height(right)`;
- rotazioni a sinistra e a destra, con ricollegamento corretto dei padri;
- quattro casi di sbilanciamento **SS, SD, DD e DS**;
- verifica strutturale dopo inserimenti ordinati e casuali.

**Riferimento teorico:** slide `AVLTrees.pdf`, in particolare definizione del fattore di bilanciamento e rotazioni. Per la proprietà di ricerca e la rappresentazione collegata sono utili anche `L7-BST.pdf` e `L5-strutture.pdf`.

Questa è una **esercitazione autonoma**: tutte le operazioni di base BST necessarie sono già presenti in `AVLTree.java`. Non occorre importare o consegnare alcuna classe `BinarySearchTree`.

## Progetto e consegna

- Cartella Maven: `avl`.
- Classe da completare e consegnare: **`AVLTree.java`**.
- Package della versione studenti: `it.unicam.cs.asdl.esavl`.
- Test: `AVLTreeTest` e `AVLTreeInvariantiTest`.
- Java SE 8 e JUnit 5; conservare firme, package e test.

### Modello dei dati e duplicati

`AVLTree<E extends Comparable<E>>` rappresenta un **multinsieme**. Ogni nodo contiene una chiave `el` e un contatore positivo `count`: gli inserimenti di una chiave già presente incrementano `count`, senza creare nuovi nodi o effettuare rotazioni. `getSize()` conta tutte le occorrenze; `getNumberOfNodes()` conta le chiavi distinte. La visita `inOrderVisit()` ripete ogni chiave tante volte quanto indicato dal suo contatore. Le chiavi `null` non sono ammesse.

La classe interna non statica `AVLTreeNode` contiene `el`, `count`, `left`, `right`, `parent` e `height`. L'ordinamento tra nodi distinti è **stretto**: sinistra minore del nodo, destra maggiore. I collegamenti dei padri devono essere coerenti e il padre della radice deve essere `null`.

### Convenzioni delle altezze e del bilanciamento

`height(null) = -1` e `height(foglia) = 0`. Il fattore di bilanciamento di un nodo `v` è:

`bf(v) = height(v.left) - height(v.right)`.

L'invariante AVL richiede `-1 <= bf(v) <= 1` per **ogni nodo**, non soltanto per la radice. Dopo un inserimento, le altezze si aggiornano dal basso verso l'alto, senza ricorsioni sull'intero albero. Le rotazioni cambiano i collegamenti dei nodi, ma **non l'ordine in visita simmetrica**. L'altezza mantenuta logaritmica comporta ricerca e inserimento in `O(log n)` rispetto al numero di chiavi distinte.

## Metodi da implementare

I cinque TODO sono concentrati nella gestione del bilanciamento; inserimento BST, ricerca, duplicati e visite sono già forniti.

| TODO | Metodo | Compito |
|---|---|---|
| AVL 4 | `AVLTreeNode.getBalanceFactor()` | Differenza tra le altezze dei due figli. |
| AVL 5 | `AVLTreeNode.updateHeight()` | Altezza `1 + max(h(left),h(right))`, senza discese ricorsive. |
| AVL 2 | `rotateLeft(AVLTreeNode x)` | Rotazione semplice sinistra, compresi `parent`, sottoalbero intermedio e `root`. |
| AVL 3 | `rotateRight(AVLTreeNode x)` | Rotazione semplice destra, simmetrica alla precedente. |
| AVL 1 | `rebalanceFrom(AVLTreeNode start)` | Risalita dai nodi modificati, scelta delle rotazioni, altezze. |

### Rotazioni: corrispondenza tra teoria e codice

Le sigle SS, DS, DD e SD seguono la convenzione delle slide
teoriche di ASDL: indicano la direzione del percorso di inserimento
che ha provocato lo sbilanciamento.

| Caso | Condizione sul nodo `x` | Condizione sul figlio | Rotazioni |
|---|---|---|---|
| **SS / LL** | `bf(x) > 1` | `bf(x.left) >= 0` | `rotateRight(x)` |
| **DS / LR** | `bf(x) > 1` | `bf(x.left) < 0` | `rotateLeft(x.left)`, poi `rotateRight(x)` |
| **DD / RR** | `bf(x) < -1` | `bf(x.right) <= 0` | `rotateLeft(x)` |
| **SD / RL** | `bf(x) < -1` | `bf(x.right) > 0` | `rotateRight(x.right)`, poi `rotateLeft(x)` |

Le condizioni sul figlio servono a determinare da quale lato il suo sottoalbero è più alto. Non implicano necessariamente che il figlio sia sbilanciato secondo la definizione AVL: un fattore pari a \(+1\) o \(-1\) è ancora ammissibile.

Nel caso del ribilanciamento successivo a un inserimento, considerando il primo antenato che diventa sbilanciato, il fattore del figlio interessato è \(+1\) oppure \(-1\). I casi con fattore del figlio uguale a zero sono inclusi nelle condizioni del codice per generalità, ma non si verificano in questa situazione.

I casi SS e DD richiedono una rotazione semplice.
I casi DS e SD richiedono due rotazioni semplici successive.

Le lettere DS e SD descrivono il percorso di inserimento,
non l'ordine delle rotazioni.

Le dispense teoriche mostrano direttamente la riorganizzazione
finale dei nodi; nell'esercitazione tale risultato si ottiene
componendo le due operazioni primitive rotateLeft e rotateRight.

Per una rotazione occorre collegare la nuova radice del sottoalbero al vecchio padre, aggiornare l'eventuale `root` esterno, non perdere il sottoalbero intermedio e aggiornare le altezze **prima del nodo che scende, poi del nodo che sale**. `rebalanceFrom` deve quindi continuare la risalita dall'antenato corretto.

**Non è richiesta la cancellazione AVL**: il ribilanciamento riguarda esclusivamente gli inserimenti. Una cancellazione potrebbe richiedere più ribilanciamenti lungo il percorso verso la radice.

## Percorso di lavoro consigliato

1. Aprire in IntelliJ la cartella `avl`, che contiene il file `pom.xml`.
2. Leggere la Javadoc della classe e dei cinque metodi assegnati, oltre alla già fornita implementazione di `insert`.
3. Implementare prima `getBalanceFactor()` e `updateHeight()`.
4. Implementare `rotateLeft()` e `rotateRight()`, controllando i riferimenti `parent` e il caso in cui ruota la radice dell'intero albero.
5. Implementare `rebalanceFrom()`, distinguendo le rotazioni semplici e doppie.
6. Verificare le sequenze classiche di tre inserimenti:
   - `30,20,10` (SS / LL);
   - `10,20,30` (DD / RR);
   - `30,10,20` (DS / LR);
   - `10,30,20` (SD / RL).
7. Eseguire i test di ribilanciamento a profondità maggiore, duplicati, altezze, insert ordinati e casuali. Nessun `TODO` deve restare nella classe consegnata.

## Test, compilazione e documentazione

```sh
mvn test
mvn -DskipTests compile
mvn javadoc:javadoc
```

La Javadoc HTML è generata normalmente in `target/reports/apidocs/index.html`.

- `AVLTreeTest`: casi base, quattro rotazioni e comportamento dei duplicati.
- `AVLTreeInvariantiTest`: verifica indipendente di collegamenti, altezze, contatori e bilanciamento in sequenze complesse.

I test JUnit sono parte del materiale didattico: **leggere i commenti** e non modificare le asserzioni per farle passare. Nella versione studenti, i test sui metodi ancora da implementare possono fallire.

## Consegna su Moodle

Caricare **solo `AVLTree.java`**, completata, nel package `it.unicam.cs.asdl.esavl`. Non consegnare il progetto intero, i test, il README o i file generati. Per la scadenza fare riferimento all'attività Moodle.
