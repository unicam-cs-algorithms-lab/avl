package it.unicam.cs.asdl.esavl;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * Test approfonditi per gli invarianti AVL dopo inserimenti e rotazioni.
 * Non si verifica soltanto che la radice abbia una forma attesa, ma anche
 * altezza memorizzata, padri, molteplicit&agrave; e contenuto ordinato.
 */
class AVLTreeInvariantiTest {

    /**
     * I quattro casi sono i quattro percorsi critici descritti a teoria;
     * ogni rotazione deve ripristinare sia l'altezza sia i riferimenti parent.
     */
    @Test
    void quattroRotazioniFondamentali() {
        verifyRotation(new int[] {30, 20, 10}); // SS (LL): destra
        verifyRotation(new int[] {10, 20, 30}); // DD (RR): sinistra
        verifyRotation(new int[] {30, 10, 20}); // DS (LR): sinistra poi destra
        verifyRotation(new int[] {10, 30, 20}); // SD (RL): destra poi sinistra
    }

    private void verifyRotation(int[] keys) {
        AVLTree<Integer> t = new AVLTree<>();
        for (int key : keys) t.insert(key);
        assertTrue(t.isBalanced());
        assertEquals(Integer.valueOf(20), t.getRoot().getEl());
        assertEquals(1, t.getHeight());
        assertEquals(Arrays.asList(10, 20, 30), t.inOrderVisit());
        assertNull(t.getRoot().getParent());
        assertEquals(t.getRoot(), t.getRoot().getLeft().getParent());
        assertEquals(t.getRoot(), t.getRoot().getRight().getParent());
    }

    /**
     * Le rotazioni possono avvenire in un sottoalbero interno. Se la nuova
     * radice è collegata solo a this.root, si perde parte dell'albero.
     */
    @Test void rotazioniDentroSottoalberi() {
        AVLTree<Integer> t = new AVLTree<>();
        for (int x : new int[]{100, 50, 150, 25, 75, 125, 175, 10, 5, 65, 68}) {
            t.insert(x);
            assertTrue(t.isBalanced());
        }
        assertEquals(Arrays.asList(5, 10, 25, 50, 65, 68, 75, 100, 125, 150, 175), t.inOrderVisit());
        assertEquals(11, t.getNumberOfNodes());
    }

    /**
     * Un duplicato non aggiunge una foglia e non deve innescare rotazioni:
     * incrementa soltanto size e il count del nodo esistente.
     */
    @Test void duplicatiNonAlteranoStrutturaEAltezza() {
        AVLTree<Integer> t = new AVLTree<>();
        for (int x : new int[]{20, 10, 30}) t.insert(x);
        AVLTree<Integer>.AVLTreeNode before = t.getRoot();
        for (int i = 0; i < 50; i++) t.insert(10);
        assertEquals(before, t.getRoot());
        assertEquals(53, t.getSize());
        assertEquals(3, t.getNumberOfNodes());
        assertEquals(51, t.getCount(10));
        assertEquals(1, t.getHeight());
        assertTrue(t.isBalanced());
    }

    /**
     * Una chiave viene confrontata con compareTo, non con equals: BigDecimal
     * 1.0 e 1.00 sono una sola chiave con due occorrenze.
     */
    @Test void duplicatiSecondoCompareTo() {
        AVLTree<BigDecimal> t = new AVLTree<>();
        t.insert(new BigDecimal("1.0"));
        t.insert(new BigDecimal("1.00"));
        assertEquals(2, t.getSize());
        assertEquals(1, t.getNumberOfNodes());
        assertEquals(2, t.getCount(new BigDecimal("1")));
        assertTrue(t.isBalanced());
    }

    /**
     * Con una catena di inserimenti in ordine crescente, un BST non bilanciato
     * degenererebbe. AVL mantiene altezza logaritmica e ordinamento corretto.
     */
    @Test void tremilaInserimentiOrdinatiConAltezzaLogaritmica() {
        AVLTree<Integer> t = new AVLTree<>();
        for (int i = 0; i < 3000; i++) t.insert(i);
        assertEquals(3000, t.getSize());
        assertEquals(3000, t.getNumberOfNodes());
        assertTrue(t.isBalanced());
        assertTrue(t.getHeight() < 22, "Altezza troppo grande");
        List<Integer> values = t.inOrderVisit();
        assertEquals(Integer.valueOf(0), values.get(0));
        assertEquals(Integer.valueOf(2999), values.get(2999));
    }

    /**
     * Il ribilanciamento deve poter risalire e applicare rotazioni molteplici
     * su successioni arbitrarie. TreeMap tiene traccia delle molteplicit&agrave;.
     */
    @Test void inserimentiCasualiControMultinsiemeOracolo() {
        AVLTree<Integer> t = new AVLTree<>();
        TreeMap<Integer, Integer> oracle = new TreeMap<>();
        Random random = new Random(721807L);
        for (int i = 0; i < 1000; i++) {
            int x = random.nextInt(140) - 70;
            t.insert(x);
            oracle.put(x, oracle.containsKey(x) ? oracle.get(x) + 1 : 1);
            assertTrue(t.isBalanced(), "Invariante AVL perso al passo " + i);
            assertEquals(i + 1, t.getSize());
            assertEquals(oracle.size(), t.getNumberOfNodes());
            assertEquals(oracle.get(x).intValue(), t.getCount(x));
        }
        List<Integer> expected = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : oracle.entrySet())
            for (int c = 0; c < e.getValue(); c++) expected.add(e.getKey());
        assertEquals(expected, t.inOrderVisit());
    }

    /**
     * I casi null devono fallire in modo esplicito, anziché produrre
     * NullPointerException indirette da compareTo.
     */
    @Test void rifiutaNullENonTrovaChiaviAssenti() {
        AVLTree<String> t = new AVLTree<>();
        assertThrows(NullPointerException.class, () -> t.insert(null));
        assertThrows(NullPointerException.class, () -> t.contains(null));
        assertThrows(NullPointerException.class, () -> t.getCount(null));
        assertNull(t.getNodeOf("assente"));
        assertEquals(0, t.getCount("assente"));
    }

    /**
     * L'albero vuoto ha altezza -1, il singleton altezza 0;
     * clear azzera entrambi i contatori e consente di ripartire.
     */
    @Test void clearEReinserimento() {
        AVLTree<Integer> t = new AVLTree<>(42);
        t.insert(10);
        t.clear();
        assertTrue(t.isEmpty());
        assertEquals(-1, t.getHeight());
        assertEquals(0, t.getSize());
        assertEquals(0, t.getNumberOfNodes());
        assertTrue(t.isBalanced());
        t.insert(50);
        assertEquals(Integer.valueOf(50), t.getRoot().getEl());
        assertNull(t.getRoot().getParent());
    }

    /**
     * L'API inserimento ritorna il numero di confronti nella ricerca del
     * punto di inserimento (non include le operazioni di bilanciamento).
     */
    @Test void conteggioConfrontiInserimento() {
        AVLTree<Integer> t = new AVLTree<>();
        assertEquals(0, t.insert(20));
        assertEquals(1, t.insert(10));
        assertEquals(2, t.insert(5));
        assertTrue(t.isBalanced());
    }
}
