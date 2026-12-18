package it.unicam.cs.asdl.esavl;

import java.util.ArrayList;
import java.util.List;

/**
 * Albero AVL: un BST autobilanciato che ammette chiavi ripetute.
 *
 * <p>Ogni nodo rappresenta una sola chiave distinta, con molteplicità
 * {@code count}. L'inserimento di un duplicato incrementa {@code count} ma
 * non modifica la forma dell'albero: {@code getSize()} conta le occorrenze,
 * {@code getNumberOfNodes()} le chiavi distinte.
 *
 * <p><b>Invarianti:</b>
 * <ul>
 *   <li>BST stretto tra nodi distinti: sinistra &lt; nodo &lt; destra;</li>
 *   <li>padre e figli coerenti, padre della radice {@code null};</li>
 *   <li>altezza di un riferimento nullo -1, di una foglia 0;</li>
 *   <li>fattore di bilanciamento {@code h(left) - h(right)} in [-1, +1].</li>
 * </ul>
 *
 * <p>La struttura mantiene altezza O(log n), pertanto la ricerca e
 * l'inserimento costano O(log n). Le rotazioni cambiano i collegamenti,
 * ma preservano l'ordinamento delle chiavi.
 *
 * <p><b>Perimetro:</b> in questa esercitazione si implementa il
 * ribilanciamento dopo inserimento; la cancellazione AVL non è prevista.
 * Nessun elemento può essere null.
 *
 * @param <E> tipo delle chiavi, con ordinamento naturale
 */
public class AVLTree<E extends Comparable<E>> {

    private AVLTreeNode root;
    private int size;           // Numero totale di occorrenze, inclusi duplicati.
    private int numberOfNodes;  // Numero di chiavi distinte, cioè nodi fisici.

    /** Crea un AVL vuoto. */
    public AVLTree() { }

    /**
     * Crea un AVL con una singola occorrenza della chiave indicata.
     * @param rootElement chiave iniziale, non nulla
     * @throws NullPointerException se rootElement è null
     */
    public AVLTree(E rootElement) {
        if (rootElement == null) throw new NullPointerException("Chiave null");
        root = new AVLTreeNode(rootElement, null);
        size = 1;
        numberOfNodes = 1;
    }

    /**
     * Verifica se la struttura è vuota.
     * @return true se l'albero non contiene alcun nodo
     */
    public boolean isEmpty() { return root == null; }

    /**
     * Restituisce il numero totale delle occorrenze.
     * @return numero totale di occorrenze inserite
     */
    public int getSize() { return size; }

    /**
     * Restituisce il numero di nodi fisici.
     * @return numero di chiavi distinte (nodi fisici)
     */
    public int getNumberOfNodes() { return numberOfNodes; }

    /**
     * Restituisce l'altezza della struttura.
     * @return altezza della radice, oppure -1 se l'albero è vuoto
     */
    public int getHeight() { return root == null ? -1 : root.height; }

    /**
     * Fornisce l'accesso in sola lettura alla radice per l'ispezione didattica.
     * Non modificare la struttura tramite i riferimenti restituiti.
     * @return radice o null
     */
    public AVLTreeNode getRoot() { return root; }

    /** Svuota l'albero, azzerando entrambi i contatori. */
    public void clear() { root = null; size = 0; numberOfNodes = 0; }

    /**
     * Cerca una chiave mediante l'ordinamento naturale.
     * @param el chiave non nulla
     * @return true se è presente almeno una occorrenza
     * @throws NullPointerException se el è null
     */
    public boolean contains(E el) { return getNodeOf(el) != null; }

    /**
     * Ricerca iterativa: a ogni confronto si sceglie un solo sottoalbero.
     * @param el chiave da cercare
     * @return nodo con chiave equivalente, oppure null
     * @throws NullPointerException se el è null
     */
    public AVLTreeNode getNodeOf(E el) {
        if (el == null) throw new NullPointerException("Chiave null");
        AVLTreeNode cur = root;
        while (cur != null) {
            int cmp = el.compareTo(cur.el);
            if (cmp == 0) return cur;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    /**
     * Cerca la molteplicità della chiave specificata.
     * @param el chiave da cercare
     * @return molteplicità della chiave, 0 se assente
     * @throws NullPointerException se el è null
     */
    public int getCount(E el) {
        AVLTreeNode n = getNodeOf(el);
        return n == null ? 0 : n.count;
    }

    /**
     * Visita simmetrica: ogni chiave compare {@code count} volte.
     * @return nuova lista ordinata contenente tutte le occorrenze
     */
    public List<E> inOrderVisit() {
        List<E> result = new ArrayList<>();
        if (root != null) root.inOrderVisit(result);
        return result;
    }

    /**
     * Inserisce un'occorrenza della chiave specificata.
     *
     * <p>Su una chiave nuova si aggiunge una foglia BST e poi si risale verso
     * la radice ripristinando altezze e fattori di bilanciamento. Su una
     * chiave già presente si incrementa soltanto il contatore.
     *
     * @param el chiave da inserire, non nulla
     * @return numero di confronti mediante compareTo nella discesa;
     *         zero se l'albero era vuoto
     * @throws NullPointerException se el è null
     */
    public int insert(E el) {
        if (el == null) throw new NullPointerException("Chiave null");
        if (root == null) {
            root = new AVLTreeNode(el, null);
            size = 1;
            numberOfNodes = 1;
            return 0;
        }
        int comparisons = 0;
        AVLTreeNode current = root;
        while (true) {
            comparisons++;
            int cmp = el.compareTo(current.el);
            if (cmp == 0) {
                current.count++;
                size++;
                return comparisons; // Nessuna modifica strutturale: niente rotazioni.
            }
            if (cmp < 0) {
                if (current.left == null) {
                    current.left = new AVLTreeNode(el, current);
                    size++;
                    numberOfNodes++;
                    rebalanceFrom(current); // Partiamo dal padre della nuova foglia.
                    return comparisons;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new AVLTreeNode(el, current);
                    size++;
                    numberOfNodes++;
                    rebalanceFrom(current);
                    return comparisons;
                }
                current = current.right;
            }
        }
    }

    /**
     * Controlla ricorsivamente ordinamento, padri, altezze memorizzate,
     * molteplicità positive e vincolo di bilanciamento AVL.
     * @return true se tutte le invarianti strutturali sono rispettate
     */
    public boolean isBalanced() {
        return root == null || (root.parent == null && root.checkAVL(null, null).ok);
    }

    /**
     * TODO AVL 1 - Risalire e ribilanciare dopo un inserimento.
     *
     * <p>Per ogni nodo del percorso: aggiornare l'altezza,
     * leggere il fattore di bilanciamento e ripristinare,
     * se necessario, l'invariante AVL.
     *
     * <p>Convenzione:
     * {@code bf = height(left) - height(right)}.
     *
     * <p>Le configurazioni seguono la nomenclatura delle
     * slide teoriche di ASDL:
     * <ul>
     *   <li>SS (LL): sbilanciamento a sinistra, con figlio
     *       sinistro non sbilanciato a destra;</li>
     *   <li>DS (LR): sbilanciamento a sinistra, con figlio
     *       sinistro sbilanciato a destra;</li>
     *   <li>DD (RR): sbilanciamento a destra, con figlio
     *       destro non sbilanciato a sinistra;</li>
     *   <li>SD (RL): sbilanciamento a destra, con figlio
     *       destro sbilanciato a sinistra.</li>
     * </ul>
     *
     * <p>Le configurazioni SS e DD richiedono una rotazione
     * semplice; DS e SD una composizione di due rotazioni.
     * La risalita prosegue dal padre della nuova radice del
     * sottoalbero ruotato.
     *
     * <p>Le rotazioni devono preservare l'ordinamento BST,
     * aggiornare i collegamenti padre-figlio e mantenere
     * coerenti le altezze memorizzate.
     *
     * <p>Dopo un inserimento, il primo ribilanciamento ripristina
     * l'altezza che il sottoalbero aveva prima dell'inserimento: da quel
     * punto non sono necessarie ulteriori rotazioni. In questa
     * esercitazione, per semplicità, si può comunque proseguire la
     * risalita fino alla radice, aggiornando e verificando le altezze.
     *
     * @param start padre della foglia appena inserita
     */
    private void rebalanceFrom(AVLTreeNode start) {
        // TODO: implementare il metodo rispettando il contratto
        // e le invarianti strutturali descritti nella Javadoc.
            throw new UnsupportedOperationException("TODO rebalanceFrom");
        }

    /**
     * TODO AVL 2 - Rotazione a sinistra intorno a x, con y = x.right.
     *
     * <pre>
     *       x               y
     *        \             / \
     *         y     ==>   x   C
     *        / \           \
     *       B   C           B
     * </pre>
     *
     * <p>Il sottoalbero B cambia padre; anche il precedente padre di x
     * deve collegarsi a y. Se x era radice, aggiornare root. Ricalcolare
     * prima l'altezza di x, poi quella di y.
     * @param x radice del sottoalbero da ruotare
     * @return nuova radice del sottoalbero (y)
     */
    private AVLTreeNode rotateLeft(AVLTreeNode x) {
            // TODO implementare: seguire la ricorrenza e le invarianti nella Javadoc.
            throw new UnsupportedOperationException("TODO rotateLeft");
        }

    /**
     * TODO AVL 3 - Rotazione a destra intorno a x, con y = x.left.
     *
     * <p>Operazione simmetrica a rotateLeft. Preservare il sottoalbero
     * intermedio y.right, aggiornare parent e l'eventuale radice esterna,
     * quindi le altezze dal basso verso l'alto.
     * @param x radice del sottoalbero da ruotare
     * @return nuova radice del sottoalbero (y)
     */
    private AVLTreeNode rotateRight(AVLTreeNode x) {
            // TODO implementare: seguire la ricorrenza e le invarianti nella Javadoc.
            throw new UnsupportedOperationException("TODO rotateRight");
        }

    /**
     * Nodo AVL con chiave, molteplicità, figli, padre e altezza memorizzata.
     * Classe interna non statica: appartiene a un preciso AVLTree esterno.
     */
    public class AVLTreeNode {
        private E el;
        private int count;
        private AVLTreeNode left, right, parent;
        private int height;

        private AVLTreeNode(E el, AVLTreeNode parent) {
            this.el = el;
            this.parent = parent;
            this.count = 1;
            this.height = 0;
        }

    /**
         * Legge la chiave conservata nel nodo.
         * @return chiave del nodo
         */
        public E getEl() { return el; }

    /**
         * Legge la molteplicità associata alla chiave.
         * @return numero di occorrenze di questa chiave
         */
        public int getCount() { return count; }

    /**
         * Accede al sottoalbero sinistro.
         * @return figlio sinistro, eventualmente null
         */
        public AVLTreeNode getLeft() { return left; }

    /**
         * Accede al sottoalbero destro.
         * @return figlio destro, eventualmente null
         */
        public AVLTreeNode getRight() { return right; }

    /**
         * Accede al riferimento verso il padre.
         * @return padre, eventualmente null soltanto per la radice
         */
        public AVLTreeNode getParent() { return parent; }

    /**
         * Restituisce l'altezza della struttura.
         * @return altezza del sottoalbero con questa radice
         */
        public int getHeight() { return height; }

        /** Visita simmetrica; inserisce il valore tante volte quanto indicato da count. */
        private void inOrderVisit(List<E> result) {
            if (left != null) left.inOrderVisit(result);
            for (int i = 0; i < count; i++) result.add(el);
            if (right != null) right.inOrderVisit(result);
        }

        /**
         * TODO AVL 4 - Calcolare il fattore di bilanciamento.
         * @return h(left)-h(right), con h(null)=-1
         */
        private int getBalanceFactor() {
            // TODO implementare: seguire la ricorrenza e le invarianti nella Javadoc.
            throw new UnsupportedOperationException("TODO getBalanceFactor");
        }

        /**
         * TODO AVL 5 - Aggiornare l'altezza memorizzata del nodo.
         * <p>Con h(null)=-1, una foglia ha altezza 0. Non attraversare
         * ricorsivamente l'intero sottoalbero: usare le altezze memorizzate
         * nei due figli, mantenute dalle rotazioni e dalla risalita.
         */
        private void updateHeight() {
            // TODO implementare: seguire la ricorrenza e le invarianti nella Javadoc.
            throw new UnsupportedOperationException("TODO updateHeight");
        }

    /**
         * Descrive il valore o il riferimento associato al nodo.
         * @return altezza del nodo, oppure -1 se il riferimento è null
         */
        private int h(AVLTreeNode node) { return node == null ? -1 : node.height; }

        /**
         * Verifica ricorsivamente che il sottoalbero radicato in questo nodo
         * rispetti tutti gli invarianti di un albero AVL.
         *
         * <p><b>Verifica dell'ordinamento BST.</b>
         * I parametri {@code lowerBound} e {@code upperBound} rappresentano
         * i limiti esclusivi entro cui deve trovarsi la chiave del nodo corrente.
         * Non sono necessariamente chiavi presenti nel sottoalbero, ma vincoli
         * derivanti dagli antenati attraversati durante la ricorsione.
         *
         * <p>Un limite {@code null} indica l'assenza del relativo vincolo:
         * <ul>
         *   <li>{@code lowerBound == null}: nessun limite inferiore;</li>
         *   <li>{@code upperBound == null}: nessun limite superiore.</li>
         * </ul>
         *
         * <p>La verifica dell'intero albero inizia dalla radice con
         * {@code root.checkAVL(null, null)}, perché la radice non ha
         * antenati che impongano limiti alla sua chiave.
         *
         * <p>Durante la discesa ricorsiva:
         * <ul>
         *   <li>nel sottoalbero sinistro, la chiave del nodo corrente diventa
         *       il nuovo limite superiore:
         *       {@code left.checkAVL(lowerBound, el)};</li>
         *   <li>nel sottoalbero destro, la chiave del nodo corrente diventa
         *       il nuovo limite inferiore:
         *       {@code right.checkAVL(el, upperBound)}.</li>
         * </ul>
         *
         * <p>In questo modo si verifica l'ordinamento rispetto a tutti
         * gli antenati, non soltanto rispetto al padre diretto.
         *
         * <p><b>Verifica bottom-up.</b>
         * Ogni chiamata ricorsiva restituisce un oggetto {@link Check}
         * contenente:
         * <ul>
         *   <li>{@code ok}: indica se il sottoalbero rispetta tutti
         *       gli invarianti;</li>
         *   <li>{@code height}: altezza effettiva del sottoalbero,
         *       ricostruita ricorsivamente.</li>
         * </ul>
         *
         * <p>Le altezze effettive dei figli sono utilizzate per verificare
         * il bilanciamento AVL e la correttezza del campo {@code height}
         * memorizzato nel nodo corrente. Non ci si affida quindi alle
         * altezze memorizzate nei figli, perché anch'esse devono essere
         * verificate.
         *
         * <p><b>Invarianti controllati:</b>
         * <ol>
         *   <li>ordinamento BST rispetto ai limiti ereditati dagli antenati;</li>
         *   <li>contatore delle occorrenze {@code count} strettamente positivo;</li>
         *   <li>coerenza dei riferimenti {@code parent} dei figli;</li>
         *   <li>differenza tra le altezze dei figli non superiore a 1
         *       in valore assoluto;</li>
         *   <li>coerenza dell'altezza memorizzata nel nodo con quella
         *       effettivamente calcolata.</li>
         * </ol>
         *
         * <p>La verifica termina anticipatamente quando viene individuata
         * una violazione di un invariante.
         *
         * <p>La complessità temporale è {@code O(n)} nel caso peggiore,
         * perché ogni nodo viene visitato al massimo una volta.
         * Lo spazio ausiliario è {@code O(h)} per lo stack ricorsivo.
         * Il metodo è destinato alla verifica e ai test, non viene
         * utilizzato nelle normali operazioni di inserimento.
         *
         * @param lowerBound limite inferiore esclusivo della chiave,
         *                   oppure {@code null} se assente
         * @param upperBound limite superiore esclusivo della chiave,
         *                   oppure {@code null} se assente
         * @return un oggetto {@link Check} contenente la validità
         *         del sottoalbero e la sua altezza effettiva
         */
        private Check checkAVL(E lowerBound, E upperBound) {

            // La chiave deve appartenere all'intervallo aperto
            // (lowerBound, upperBound), quando i limiti sono presenti.
            // Ogni nodo deve rappresentare almeno un'occorrenza.
            if ((lowerBound != null && el.compareTo(lowerBound) <= 0)
                    || (upperBound != null && el.compareTo(upperBound) >= 0)
                    || count <= 0) {
                return new Check(false, -1);
            }

            // Convenzione: l'albero vuoto ha altezza -1.
            // Se un figlio non esiste, la sua altezza rimane -1.
            int hl = -1;
            int hr = -1;

            // Verifica ricorsiva del sottoalbero sinistro.
            // La chiave corrente diventa il nuovo limite superiore.
            if (left != null) {
                if (left.parent != this) {
                    return new Check(false, -1);
                }

                Check c = left.checkAVL(lowerBound, el);

                // Se il sottoalbero sinistro non è valido,
                // l'intero sottoalbero corrente non può esserlo.
                if (!c.ok) {
                    return c;
                }

                hl = c.height;
            }

            // Verifica ricorsiva del sottoalbero destro.
            // La chiave corrente diventa il nuovo limite inferiore.
            if (right != null) {
                if (right.parent != this) {
                    return new Check(false, -1);
                }

                Check c = right.checkAVL(el, upperBound);

                if (!c.ok) {
                    return c;
                }

                hr = c.height;
            }

            // Ricostruzione dell'altezza effettiva del sottoalbero
            // usando le altezze verificate dei due figli.
            int expected = 1 + Math.max(hl, hr);

            // Controlliamo sia il bilanciamento AVL sia la
            // correttezza dell'altezza memorizzata nel nodo.
            boolean balanced = Math.abs(hl - hr) <= 1;
            boolean correctHeight = height == expected;

            return new Check(balanced && correctHeight, expected);
        }
    }

    /**
     * Risultato della verifica ricorsiva di un sottoalbero AVL.
     *
     * <p>Permette di restituire contemporaneamente due informazioni:
     * la validità del sottoalbero e la sua altezza effettiva.
     *
     * <p>Il campo {@code height} non è letto dal nodo verificato,
     * ma è ricostruito a partire dalle altezze dei suoi figli.
     * Questo consente al nodo padre di controllare il proprio
     * bilanciamento senza visitare nuovamente i sottoalberi.
     *
     * <p>Quando {@code ok} è {@code false}, il valore di
     * {@code height} non deve essere utilizzato: può essere
     * un valore convenzionale, come {@code -1}.
     */
    private static class Check {

        /** Indica se tutti gli invarianti verificati sono soddisfatti. */
        final boolean ok;

        /** Altezza effettiva del sottoalbero, significativa se ok è true. */
        final int height;

        Check(boolean ok, int height) {
            this.ok = ok;
            this.height = height;
        }
    }
}
