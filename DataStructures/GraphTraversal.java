import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.Stack;

public class GraphTraversal {

    private final Map<Integer, List<Integer>> adjacencyList = new HashMap<>();

    public void addVertex(int vertex) {
        adjacencyList.putIfAbsent(vertex, new ArrayList<>());
    }

    public void addEdge(int source, int destination, boolean undirected) {
        addVertex(source);
        addVertex(destination);

        adjacencyList.get(source).add(destination);

        if (undirected) {
            adjacencyList.get(destination).add(source);
        }
    }

    public List<Integer> bfs(int start) {
        List<Integer> result = new ArrayList<>();

        if (!adjacencyList.containsKey(start)) {
            return result;
        }

        Set<Integer> visited = new LinkedHashSet<>();
        Queue<Integer> queue = new ArrayDeque<>();

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            result.add(current);

            for (int neighbor : adjacencyList.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        return result;
    }

    public List<Integer> dfsRecursive(int start) {
        List<Integer> result = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();

        if (!adjacencyList.containsKey(start)) {
            return result;
        }

        dfsRecursive(start, visited, result);
        return result;
    }

    private void dfsRecursive(int current, Set<Integer> visited, List<Integer> result) {
        visited.add(current);
        result.add(current);

        for (int neighbor : adjacencyList.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsRecursive(neighbor, visited, result);
            }
        }
    }

    public List<Integer> dfsIterative(int start) {
        List<Integer> result = new ArrayList<>();

        if (!adjacencyList.containsKey(start)) {
            return result;
        }

        Set<Integer> visited = new HashSet<>();
        Stack<Integer> stack = new Stack<>();

        stack.push(start);

        while (!stack.isEmpty()) {
            int current = stack.pop();

            if (!visited.contains(current)) {
                visited.add(current);
                result.add(current);

                List<Integer> neighbors = adjacencyList.get(current);

                for (int i = neighbors.size() - 1; i >= 0; i--) {
                    int neighbor = neighbors.get(i);

                    if (!visited.contains(neighbor)) {
                        stack.push(neighbor);
                    }
                }
            }
        }

        return result;
    }

    public void printGraph() {
        for (int vertex : adjacencyList.keySet()) {
            System.out.println(vertex + " -> " + adjacencyList.get(vertex));
        }
    }

    public static void main(String[] args) {
        GraphTraversal graph = new GraphTraversal();

        graph.addEdge(1, 2, true);
        graph.addEdge(1, 3, true);
        graph.addEdge(2, 4, true);
        graph.addEdge(2, 5, true);
        graph.addEdge(3, 6, true);
        graph.addEdge(3, 7, true);

        graph.printGraph();

        System.out.println("BFS from 1: " + graph.bfs(1));
        System.out.println("DFS Recursive from 1: " + graph.dfsRecursive(1));
        System.out.println("DFS Iterative from 1: " + graph.dfsIterative(1));
    }
}
