import java.util.ArrayList;
import java.util.List;

public class BPlusTree {

    private abstract class Node {
        List<Integer> keys = new ArrayList<>();
        InternalNode parent;

        abstract boolean isLeaf();
    }

    private class InternalNode extends Node {
        List<Node> children = new ArrayList<>();

        @Override
        boolean isLeaf() {
            return false;
        }
    }

    private class LeafNode extends Node {
        List<String> values = new ArrayList<>();
        LeafNode next;

        @Override
        boolean isLeaf() {
            return true;
        }
    }

    private Node root;
    private final int order;
    private final int maxKeys;

    public BPlusTree(int order) {
        if (order < 3) {
            throw new IllegalArgumentException("Order must be at least 3.");
        }

        this.order = order;
        this.maxKeys = order - 1;
        this.root = new LeafNode();
    }

    public void insert(int key, String value) {
        LeafNode leaf = findLeaf(key);

        int index = 0;

        while (index < leaf.keys.size() && leaf.keys.get(index) < key) {
            index++;
        }

        if (index < leaf.keys.size() && leaf.keys.get(index) == key) {
            leaf.values.set(index, value);
            return;
        }

        leaf.keys.add(index, key);
        leaf.values.add(index, value);

        if (leaf.keys.size() > maxKeys) {
            splitLeaf(leaf);
        }
    }

    public String search(int key) {
        LeafNode leaf = findLeaf(key);

        for (int i = 0; i < leaf.keys.size(); i++) {
            if (leaf.keys.get(i) == key) {
                return leaf.values.get(i);
            }
        }

        return null;
    }

    public List<String> rangeSearch(int startKey, int endKey) {
        List<String> result = new ArrayList<>();
        LeafNode leaf = findLeaf(startKey);

        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                int key = leaf.keys.get(i);

                if (key >= startKey && key <= endKey) {
                    result.add(leaf.values.get(i));
                }

                if (key > endKey) {
                    return result;
                }
            }

            leaf = leaf.next;
        }

        return result;
    }

    private LeafNode findLeaf(int key) {
        Node current = root;

        while (!current.isLeaf()) {
            InternalNode internal = (InternalNode) current;

            int index = 0;

            while (index < internal.keys.size() && key >= internal.keys.get(index)) {
                index++;
            }

            current = internal.children.get(index);
        }

        return (LeafNode) current;
    }

    private void splitLeaf(LeafNode leaf) {
        LeafNode newLeaf = new LeafNode();

        int splitIndex = (leaf.keys.size() + 1) / 2;

        while (leaf.keys.size() > splitIndex) {
            newLeaf.keys.add(leaf.keys.remove(splitIndex));
            newLeaf.values.add(leaf.values.remove(splitIndex));
        }

        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        newLeaf.parent = leaf.parent;

        int promotedKey = newLeaf.keys.get(0);

        insertIntoParent(leaf, promotedKey, newLeaf);
    }

    private void insertIntoParent(Node left, int key, Node right) {
        if (left == root) {
            InternalNode newRoot = new InternalNode();

            newRoot.keys.add(key);
            newRoot.children.add(left);
            newRoot.children.add(right);

            left.parent = newRoot;
            right.parent = newRoot;

            root = newRoot;
            return;
        }

        InternalNode parent = left.parent;

        int childIndex = parent.children.indexOf(left);

        parent.keys.add(childIndex, key);
        parent.children.add(childIndex + 1, right);
        right.parent = parent;

        if (parent.keys.size() > maxKeys) {
            splitInternal(parent);
        }
    }

    private void splitInternal(InternalNode internal) {
        InternalNode newInternal = new InternalNode();

        int middleIndex = internal.keys.size() / 2;
        int promotedKey = internal.keys.get(middleIndex);

        for (int i = middleIndex + 1; i < internal.keys.size(); i++) {
            newInternal.keys.add(internal.keys.get(i));
        }

        for (int i = middleIndex + 1; i < internal.children.size(); i++) {
            Node child = internal.children.get(i);
            newInternal.children.add(child);
            child.parent = newInternal;
        }

        while (internal.keys.size() > middleIndex) {
            internal.keys.remove(internal.keys.size() - 1);
        }

        while (internal.children.size() > middleIndex + 1) {
            internal.children.remove(internal.children.size() - 1);
        }

        newInternal.parent = internal.parent;

        insertIntoParent(internal, promotedKey, newInternal);
    }

    public void printLeaves() {
        Node current = root;

        while (!current.isLeaf()) {
            current = ((InternalNode) current).children.get(0);
        }

        LeafNode leaf = (LeafNode) current;

        while (leaf != null) {
            System.out.print(leaf.keys + " -> ");
            leaf = leaf.next;
        }

        System.out.println("null");
    }

    public static void main(String[] args) {
        BPlusTree tree = new BPlusTree(4);

        tree.insert(10, "Ten");
        tree.insert(20, "Twenty");
        tree.insert(5, "Five");
        tree.insert(6, "Six");
        tree.insert(12, "Twelve");
        tree.insert(30, "Thirty");
        tree.insert(7, "Seven");
        tree.insert(17, "Seventeen");

        tree.printLeaves();

        System.out.println("Search 12: " + tree.search(12));
        System.out.println("Range 6 to 20: " + tree.rangeSearch(6, 20));
    }
}
