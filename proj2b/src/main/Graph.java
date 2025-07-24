package main;

import java.util.*;

/**
 * A directed graph implementation for WordNet hyponym relationships.
 * Each node represents a synset ID, and edges represent hyponym relationships.
 */
public class Graph {
    private HashMap<Integer, List<Integer>> adjList;
    private HashSet<Integer> nodes;

    /**
     * Creates an empty directed graph.
     */
    public Graph() {
        adjList = new HashMap<>();
        nodes = new HashSet<>();
    }

    /**
     * Adds a node to the graph.
     */
    public void addNode(int nodeId) {
        nodes.add(nodeId);
        if (!adjList.containsKey(nodeId)) {
            adjList.put(nodeId, new ArrayList<>());
        }
    }

    /**
     * Adds a directed edge from 'from' to 'to'.
     * Automatically adds nodes if they don't exist.
     */
    public void addEdge(int from, int to) {
        addNode(from);
        addNode(to);
        adjList.get(from).add(to);
    }

    /**
     * Returns all nodes in the graph.
     */
    public Set<Integer> getNodes() {
        return new HashSet<>(nodes);
    }

    /**
     * Returns the direct neighbors (children) of a node.
     */
    public List<Integer> neighbors(int nodeId) {
        if (!adjList.containsKey(nodeId)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(adjList.get(nodeId));
    }

    public List<Integer> getAllReachable(int start) {
        ArrayList<Integer> res = new ArrayList<>();
        HashSet<Integer> visited = new HashSet<>();
        LinkedList<Integer> queue = new LinkedList<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            int curr = queue.poll();
            res.add(curr);

            List<Integer> neighs = neighbors(curr);
            for (int n : neighs) {
                if (!visited.contains(n)) {
                    visited.add(n);
                    queue.add(n);
                }
            }
        }

        return res;
    }

    /**
     * Returns the number of nodes in the graph.
     */
    public int size() {
        return nodes.size();
    }

    /**
     * Returns true if the graph contains the given node.
     */
    public boolean containsNode(int nodeId) {
        return nodes.contains(nodeId);
    }
}
