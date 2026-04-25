package datastructures;

import java.util.*;

/**
 * Binary Search Tree with insert, search, delete, and all traversals.
 * Demonstrates: recursion, tree traversal strategies, BST properties.
 */
public class BinarySearchTree<T extends Comparable<T>> {

    private Node<T> root;

    private static class Node<T> {
        T value;
        Node<T> left, right;
        Node(T value) { this.value = value; }
    }

    public void insert(T value) {
        root = insertRec(root, value);
    }

    private Node<T> insertRec(Node<T> node, T value) {
        if (node == null) return new Node<>(value);
        int cmp = value.compareTo(node.value);
        if (cmp < 0) node.left  = insertRec(node.left,  value);
        else if (cmp > 0) node.right = insertRec(node.right, value);
        return node;
    }

    public boolean contains(T value) {
        Node<T> curr = root;
        while (curr != null) {
            int cmp = value.compareTo(curr.value);
            if (cmp == 0) return true;
            curr = cmp < 0 ? curr.left : curr.right;
        }
        return false;
    }

    public void delete(T value) {
        root = deleteRec(root, value);
    }

    private Node<T> deleteRec(Node<T> node, T value) {
        if (node == null) return null;
        int cmp = value.compareTo(node.value);
        if (cmp < 0) {
            node.left = deleteRec(node.left, value);
        } else if (cmp > 0) {
            node.right = deleteRec(node.right, value);
        } else {
            if (node.left == null)  return node.right;
            if (node.right == null) return node.left;
            Node<T> successor = findMin(node.right);
            node.value = successor.value;
            node.right = deleteRec(node.right, successor.value);
        }
        return node;
    }

    private Node<T> findMin(Node<T> node) {
        while (node.left != null) node = node.left;
        return node;
    }

    public List<T> inOrder() {
        List<T> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }
    private void inOrderRec(Node<T> node, List<T> result) {
        if (node == null) return;
        inOrderRec(node.left, result);
        result.add(node.value);
        inOrderRec(node.right, result);
    }

    public List<T> levelOrder() {
        List<T> result = new ArrayList<>();
        if (root == null) return result;
        Queue<Node<T>> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            Node<T> node = queue.poll();
            result.add(node.value);
            if (node.left  != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        return result;
    }

    public int height() {
        return heightRec(root);
    }
    private int heightRec(Node<T> node) {
        if (node == null) return 0;
        return 1 + Math.max(heightRec(node.left), heightRec(node.right));
    }

    public boolean isBalanced() {
        return checkBalance(root) != -1;
    }
    private int checkBalance(Node<T> node) {
        if (node == null) return 0;
        int left  = checkBalance(node.left);
        int right = checkBalance(node.right);
        if (left == -1 || right == -1 || Math.abs(left - right) > 1) return -1;
        return 1 + Math.max(left, right);
    }

    public static void main(String[] args) {
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        int[] values = {5, 3, 7, 1, 4, 6, 8};
        for (int v : values) bst.insert(v);

        System.out.println("In-order:    " + bst.inOrder());
        System.out.println("Level-order: " + bst.levelOrder());
        System.out.println("Height:      " + bst.height());
        System.out.println("Balanced:    " + bst.isBalanced());
        System.out.println("Contains 4:  " + bst.contains(4));
        bst.delete(3);
        System.out.println("After deleting 3: " + bst.inOrder());
    }
}
