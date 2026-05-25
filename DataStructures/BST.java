import java.util.ArrayList;
import java.util.List;

public class BST<T extends Comparable<T>> {

    private static class Node<T> {
        T value;
        Node<T> left;
        Node<T> right;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> root;

    public void insert(T value) {
        root = insert(root, value);
    }

    private Node<T> insert(Node<T> node, T value) {
        if (node == null) {
            return new Node<>(value);
        }

        int compare = value.compareTo(node.value);

        if (compare < 0) {
            node.left = insert(node.left, value);
        } else if (compare > 0) {
            node.right = insert(node.right, value);
        }

        return node;
    }

    public boolean search(T value) {
        return search(root, value);
    }

    private boolean search(Node<T> node, T value) {
        if (node == null) {
            return false;
        }

        int compare = value.compareTo(node.value);

        if (compare == 0) {
            return true;
        } else if (compare < 0) {
            return search(node.left, value);
        } else {
            return search(node.right, value);
        }
    }

    public void delete(T value) {
        root = delete(root, value);
    }

    private Node<T> delete(Node<T> node, T value) {
        if (node == null) {
            return null;
        }

        int compare = value.compareTo(node.value);

        if (compare < 0) {
            node.left = delete(node.left, value);
        } else if (compare > 0) {
            node.right = delete(node.right, value);
        } else {
            if (node.left == null) {
                return node.right;
            }

            if (node.right == null) {
                return node.left;
            }

            Node<T> successor = findMin(node.right);
            node.value = successor.value;
            node.right = delete(node.right, successor.value);
        }

        return node;
    }

    private Node<T> findMin(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    public List<T> inOrder() {
        List<T> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node<T> node, List<T> result) {
        if (node == null) {
            return;
        }

        inOrder(node.left, result);
        result.add(node.value);
        inOrder(node.right, result);
    }

    public List<T> preOrder() {
        List<T> result = new ArrayList<>();
        preOrder(root, result);
        return result;
    }

    private void preOrder(Node<T> node, List<T> result) {
        if (node == null) {
            return;
        }

        result.add(node.value);
        preOrder(node.left, result);
        preOrder(node.right, result);
    }

    public List<T> postOrder() {
        List<T> result = new ArrayList<>();
        postOrder(root, result);
        return result;
    }

    private void postOrder(Node<T> node, List<T> result) {
        if (node == null) {
            return;
        }

        postOrder(node.left, result);
        postOrder(node.right, result);
        result.add(node.value);
    }

    public static void main(String[] args) {
        BST<Integer> bst = new BST<>();

        bst.insert(50);
        bst.insert(30);
        bst.insert(70);
        bst.insert(20);
        bst.insert(40);
        bst.insert(60);
        bst.insert(80);

        System.out.println("In-order: " + bst.inOrder());
        System.out.println("Search 40: " + bst.search(40));

        bst.delete(70);

        System.out.println("After deleting 70: " + bst.inOrder());
    }
}
