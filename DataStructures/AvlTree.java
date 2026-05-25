import java.util.ArrayList;
import java.util.List;

public class AVLTree<T extends Comparable<T>> {

    private static class Node<T> {
        T value;
        int height;
        Node<T> left;
        Node<T> right;

        Node(T value) {
            this.value = value;
            this.height = 1;
        }
    }

    private Node<T> root;

    private int height(Node<T> node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(Node<T> node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private void updateHeight(Node<T> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> temp = x.right;

        x.right = y;
        y.left = temp;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        Node<T> temp = y.left;

        y.left = x;
        x.right = temp;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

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
        } else {
            return node;
        }

        updateHeight(node);

        int balance = getBalance(node);

        // Left Left
        if (balance > 1 && value.compareTo(node.left.value) < 0) {
            return rotateRight(node);
        }

        // Right Right
        if (balance < -1 && value.compareTo(node.right.value) > 0) {
            return rotateLeft(node);
        }

        // Left Right
        if (balance > 1 && value.compareTo(node.left.value) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Right Left
        if (balance < -1 && value.compareTo(node.right.value) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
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
            if (node.left == null || node.right == null) {
                Node<T> replacement = node.left != null ? node.left : node.right;

                if (replacement == null) {
                    return null;
                } else {
                    node = replacement;
                }
            } else {
                Node<T> successor = findMin(node.right);
                node.value = successor.value;
                node.right = delete(node.right, successor.value);
            }
        }

        updateHeight(node);

        int balance = getBalance(node);

        // Left Left
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rotateRight(node);
        }

        // Left Right
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Right Right
        if (balance < -1 && getBalance(node.right) <= 0) {
            return rotateLeft(node);
        }

        // Right Left
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    private Node<T> findMin(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    public boolean search(T value) {
        Node<T> current = root;

        while (current != null) {
            int compare = value.compareTo(current.value);

            if (compare == 0) {
                return true;
            } else if (compare < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return false;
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

    public static void main(String[] args) {
        AVLTree<Integer> avl = new AVLTree<>();

        avl.insert(10);
        avl.insert(20);
        avl.insert(30);
        avl.insert(40);
        avl.insert(50);
        avl.insert(25);

        System.out.println("In-order: " + avl.inOrder());
        System.out.println("Search 25: " + avl.search(25));

        avl.delete(40);

        System.out.println("After deleting 40: " + avl.inOrder());
    }
}
