package it.unicam.cs.asdl.esavl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Test di base per gli AVL: i quattro tipi di rotazione e la politica
 * dei duplicati. I test approfonditi sono in AVLTreeInvariantiTest.
 */
class AVLTreeTest {

    /** L'AVL vuoto ha due contatori a zero ed altezza -1. */
    @Test
    public void testEmptyTree() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        assertTrue(t.isEmpty());
        assertEquals(0, t.getSize());
        assertEquals(0, t.getNumberOfNodes());
        assertEquals(-1, t.getHeight());
        assertTrue(t.isBalanced());
    }

    /** Il contatore count conserva più occorrenze senza nuovi nodi. */
    @Test
    public void testInsertDuplicates() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        t.insert(10);
        t.insert(10);
        t.insert(10);
        assertEquals(3, t.getSize());
        assertEquals(1, t.getNumberOfNodes());
        assertEquals(3, t.getCount(10));
        assertTrue(t.isBalanced());
        assertEquals(0, t.getHeight());
    }

    /** Il caso LL (SS) richiede una rotazione singola a destra. */
    @Test
    public void testLLRotation() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        t.insert(30);
        t.insert(20);
        t.insert(10); // LL -> root 20
        assertTrue(t.isBalanced());
        assertEquals(Integer.valueOf(20), t.getRoot().getEl());
        assertEquals(Integer.valueOf(10), t.getRoot().getLeft().getEl());
        assertEquals(Integer.valueOf(30), t.getRoot().getRight().getEl());
    }

    /** Il caso RR (DD) richiede una rotazione singola a sinistra. */
    @Test
    public void testRRRotation() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        t.insert(10);
        t.insert(20);
        t.insert(30); // RR -> root 20
        assertTrue(t.isBalanced());
        assertEquals(Integer.valueOf(20), t.getRoot().getEl());
        assertEquals(Integer.valueOf(10), t.getRoot().getLeft().getEl());
        assertEquals(Integer.valueOf(30), t.getRoot().getRight().getEl());
    }

    /** Il caso LR (SD) richiede due rotazioni: sinistra poi destra. */
    @Test
    public void testLRRotation() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        t.insert(30);
        t.insert(10);
        t.insert(20); // LR -> root 20
        assertTrue(t.isBalanced());
        assertEquals(Integer.valueOf(20), t.getRoot().getEl());
        assertEquals(Integer.valueOf(10), t.getRoot().getLeft().getEl());
        assertEquals(Integer.valueOf(30), t.getRoot().getRight().getEl());
    }

    /** Il caso RL (DS) richiede due rotazioni: destra poi sinistra. */
    @Test
    public void testRLRotation() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        t.insert(10);
        t.insert(30);
        t.insert(20); // RL -> root 20
        assertTrue(t.isBalanced());
        assertEquals(Integer.valueOf(20), t.getRoot().getEl());
        assertEquals(Integer.valueOf(10), t.getRoot().getLeft().getEl());
        assertEquals(Integer.valueOf(30), t.getRoot().getRight().getEl());
    }

    /** La visita in-order ripete ogni chiave secondo la molteplicità. */
    @Test
    public void testInOrderVisit() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        t.insert(40);
        t.insert(20);
        t.insert(60);
        t.insert(10);
        t.insert(30);
        t.insert(50);
        t.insert(60); // duplicato

        List<Integer> expected = new ArrayList<Integer>();
        expected.add(10);
        expected.add(20);
        expected.add(30);
        expected.add(40);
        expected.add(50);
        expected.add(60);
        expected.add(60);

        assertEquals(expected, t.inOrderVisit());
        assertTrue(t.isBalanced());
    }

    /** Le rotazioni devono aggiornare i padri dei nodi mossi. */
    @Test
    public void testParentPointersBasic() {
        AVLTree<Integer> t = new AVLTree<Integer>();
        t.insert(10);
        t.insert(20);
        t.insert(30); // RR -> root 20
        AVLTree<Integer>.AVLTreeNode r = t.getRoot();
        assertNull(r.getParent());
        assertEquals(r, r.getLeft().getParent());
        assertEquals(r, r.getRight().getParent());
    }
}
