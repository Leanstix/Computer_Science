import java.util.ArrayList;
import java.util.List;

public class BTree {

    private class Node {
        int[] keys;
        Node[] children;
        int keyCount;
        boolean leaf;

        Node(boolean leaf) {
            this.leaf = leaf;
            this.keys = new int[2 * minDegree - 1];
            this.children = new Node[2 * minDegree];
            this.keyCount = 0;
        }

        int findKey(int key) {
            int index = 0;

            while (index < keyCount && keys[index] < key) {
                index++;
            }

            return index;
        }

        boolean search(int key) {
            int index = 0;

            while (index < keyCount && key > keys[index]) {
                index++;
            }

            if (index < keyCount && keys[index] == key) {
                return true;
            }

            if (leaf) {
                return false;
            }

            return children[index].search(key);
        }

        void traverse(List<Integer> result) {
            int i;

            for (i = 0; i < keyCount; i++) {
                if (!leaf) {
                    children[i].traverse(result);
                }

                result.add(keys[i]);
            }

            if (!leaf) {
                children[i].traverse(result);
            }
        }

        void insertNonFull(int key) {
            int i = keyCount - 1;

            if (leaf) {
                while (i >= 0 && keys[i] > key) {
                    keys[i + 1] = keys[i];
                    i--;
                }

                keys[i + 1] = key;
                keyCount++;
            } else {
                while (i >= 0 && keys[i] > key) {
                    i--;
                }

                i++;

                if (children[i].keyCount == 2 * minDegree - 1) {
                    splitChild(i, children[i]);

                    if (keys[i] < key) {
                        i++;
                    }
                }

                children[i].insertNonFull(key);
            }
        }

        void splitChild(int index, Node fullChild) {
            Node newChild = new Node(fullChild.leaf);
            newChild.keyCount = minDegree - 1;

            for (int j = 0; j < minDegree - 1; j++) {
                newChild.keys[j] = fullChild.keys[j + minDegree];
            }

            if (!fullChild.leaf) {
                for (int j = 0; j < minDegree; j++) {
                    newChild.children[j] = fullChild.children[j + minDegree];
                }
            }

            fullChild.keyCount = minDegree - 1;

            for (int j = keyCount; j >= index + 1; j--) {
                children[j + 1] = children[j];
            }

            children[index + 1] = newChild;

            for (int j = keyCount - 1; j >= index; j--) {
                keys[j + 1] = keys[j];
            }

            keys[index] = fullChild.keys[minDegree - 1];
            keyCount++;
        }

        void remove(int key) {
            int index = findKey(key);

            if (index < keyCount && keys[index] == key) {
                if (leaf) {
                    removeFromLeaf(index);
                } else {
                    removeFromNonLeaf(index);
                }
            } else {
                if (leaf) {
                    return;
                }

                boolean isLastChild = index == keyCount;

                if (children[index].keyCount < minDegree) {
                    fill(index);
                }

                if (isLastChild && index > keyCount) {
                    children[index - 1].remove(key);
                } else {
                    children[index].remove(key);
                }
            }
        }

        void removeFromLeaf(int index) {
            for (int i = index + 1; i < keyCount; i++) {
                keys[i - 1] = keys[i];
            }

            keyCount--;
        }

        void removeFromNonLeaf(int index) {
            int key = keys[index];

            if (children[index].keyCount >= minDegree) {
                int predecessor = getPredecessor(index);
                keys[index] = predecessor;
                children[index].remove(predecessor);
            } else if (children[index + 1].keyCount >= minDegree) {
                int successor = getSuccessor(index);
                keys[index] = successor;
                children[index + 1].remove(successor);
            } else {
                merge(index);
                children[index].remove(key);
            }
        }

        int getPredecessor(int index) {
            Node current = children[index];

            while (!current.leaf) {
                current = current.children[current.keyCount];
            }

            return current.keys[current.keyCount - 1];
        }

        int getSuccessor(int index) {
            Node current = children[index + 1];

            while (!current.leaf) {
                current = current.children[0];
            }

            return current.keys[0];
        }

        void fill(int index) {
            if (index != 0 && children[index - 1].keyCount >= minDegree) {
                borrowFromPrevious(index);
            } else if (index != keyCount && children[index + 1].keyCount >= minDegree) {
                borrowFromNext(index);
            } else {
                if (index != keyCount) {
                    merge(index);
                } else {
                    merge(index - 1);
                }
            }
        }

        void borrowFromPrevious(int index) {
            Node child = children[index];
            Node sibling = children[index - 1];

            for (int i = child.keyCount - 1; i >= 0; i--) {
                child.keys[i + 1] = child.keys[i];
            }

            if (!child.leaf) {
                for (int i = child.keyCount; i >= 0; i--) {
                    child.children[i + 1] = child.children[i];
                }
            }

            child.keys[0] = keys[index - 1];

            if (!child.leaf) {
                child.children[0] = sibling.children[sibling.keyCount];
            }

            keys[index - 1] = sibling.keys[sibling.keyCount - 1];

            child.keyCount++;
            sibling.keyCount--;
        }

        void borrowFromNext(int index) {
            Node child = children[index];
            Node sibling = children[index + 1];

            child.keys[child.keyCount] = keys[index];

            if (!child.leaf) {
                child.children[child.keyCount + 1] = sibling.children[0];
            }

            keys[index] = sibling.keys[0];

            for (int i = 1; i < sibling.keyCount; i++) {
                sibling.keys[i - 1] = sibling.keys[i];
            }

            if (!sibling.leaf) {
                for (int i = 1; i <= sibling.keyCount; i++) {
                    sibling.children[i - 1] = sibling.children[i];
                }
            }

            child.keyCount++;
            sibling.keyCount--;
        }

        void merge(int index) {
            Node child = children[index];
            Node sibling = children[index + 1];

            child.keys[minDegree - 1] = keys[index];

            for (int i = 0; i < sibling.keyCount; i++) {
                child.keys[i + minDegree] = sibling.keys[i];
            }

            if (!child.leaf) {
                for (int i = 0; i <= sibling.keyCount; i++) {
                    child.children[i + minDegree] = sibling.children[i];
                }
            }

            for (int i = index + 1; i < keyCount; i++) {
                keys[i - 1] = keys[i];
            }

            for (int i = index + 2; i <= keyCount; i++) {
                children[i - 1] = children[i];
            }

            child.keyCount += sibling.keyCount + 1;
            keyCount--;
        }
    }

    private Node root;
    private final int minDegree;

    public BTree(int minDegree) {
        if (minDegree < 2) {
            throw new IllegalArgumentException("Minimum degree must be at least 2.");
        }

        this.minDegree = minDegree;
        this.root = null;
    }

    public void insert(int key) {
        if (root == null) {
            root = new Node(true);
            root.keys[0] = key;
            root.keyCount = 1;
            return;
        }

        if (root.keyCount == 2 * minDegree - 1) {
            Node newRoot = new Node(false);
            newRoot.children[0] = root;
            newRoot.splitChild(0, root);

            int index = 0;

            if (newRoot.keys[0] < key) {
                index++;
            }

            newRoot.children[index].insertNonFull(key);
            root = newRoot;
        } else {
            root.insertNonFull(key);
        }
    }

    public boolean search(int key) {
        return root != null && root.search(key);
    }

    public void remove(int key) {
        if (root == null) {
            return;
        }

        root.remove(key);

        if (root.keyCount == 0) {
            if (root.leaf) {
                root = null;
            } else {
                root = root.children[0];
            }
        }
    }

    public List<Integer> traverse() {
        List<Integer> result = new ArrayList<>();

        if (root != null) {
            root.traverse(result);
        }

        return result;
    }

    public static void main(String[] args) {
        BTree bTree = new BTree(3);

        int[] values = {10, 20, 5, 6, 12, 30, 7, 17};

        for (int value : values) {
            bTree.insert(value);
        }

        System.out.println("Traversal: " + bTree.traverse());
        System.out.println("Search 6: " + bTree.search(6));

        bTree.remove(6);

        System.out.println("After removing 6: " + bTree.traverse());
    }
}
