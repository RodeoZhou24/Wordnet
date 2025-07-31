import java.util.*;

/* A mutable and finite Graph object. Edge labels are stored via a HashMap
   where labels are mapped to a key calculated by the following. The graph is
   undirected (whenever an Edge is added, the dual Edge is also added). Vertices
   are numbered starting from 0. */
public class Graph {

    /* Maps vertices to a list of its neighboring vertices. */
    private HashMap<Integer, Set<Integer>> neighbors = new HashMap<>();
    /* Maps vertices to a list of its connected edges. */
    private HashMap<Integer, Set<Edge>> edges = new HashMap<>();
    /* A sorted set of all edges. */
    private TreeSet<Edge> allEdges = new TreeSet<>();

    /* Returns the vertices that neighbor V. */
    public TreeSet<Integer> getNeighbors(int v) {
        return new TreeSet<Integer>(neighbors.get(v));
    }

    /* Returns all edges adjacent to V. */
    public TreeSet<Edge> getEdges(int v) {
        return new TreeSet<Edge>(edges.get(v));
    }

    /* Returns a sorted list of all vertices. */
    public TreeSet<Integer> getAllVertices() {
        return new TreeSet<Integer>(neighbors.keySet());
    }

    /* Returns a sorted list of all edges. */
    public TreeSet<Edge> getAllEdges() {
        return new TreeSet<Edge>(allEdges);
    }

    /* Adds vertex V to the graph. */
    public void addVertex(Integer v) {
        if (neighbors.get(v) == null) {
            neighbors.put(v, new HashSet<Integer>());
            edges.put(v, new HashSet<Edge>());
        }
    }

    /* Adds Edge E to the graph. */
    public void addEdge(Edge e) {
        addEdgeHelper(e.getSource(), e.getDest(), e.getWeight());
    }

    /* Creates an Edge between V1 and V2 with no weight. */
    public void addEdge(int v1, int v2) {
        addEdgeHelper(v1, v2, 0);
    }

    /* Creates an Edge between V1 and V2 with weight WEIGHT. */
    public void addEdge(int v1, int v2, int weight) {
        addEdgeHelper(v1, v2, weight);
    }

    /* Returns true if V1 and V2 are connected by an edge. */
    public boolean isNeighbor(int v1, int v2) {
        return neighbors.get(v1).contains(v2) && neighbors.get(v2).contains(v1);
    }

    /* Returns true if the graph contains V as a vertex. */
    public boolean containsVertex(int v) {
        return neighbors.get(v) != null;
    }

    /* Returns true if the graph contains the edge E. */
    public boolean containsEdge(Edge e) {
        return allEdges.contains(e);
    }

    /* Returns if this graph spans G. */
    public boolean spans(Graph g) {
        TreeSet<Integer> all = getAllVertices();
        if (all.size() != g.getAllVertices().size()) {
            return false;
        }
        Set<Integer> visited = new HashSet<>();
        Queue<Integer> vertices = new ArrayDeque<>();
        Integer curr;

        vertices.add(all.first());
        while ((curr = vertices.poll()) != null) {
            if (!visited.contains(curr)) {
                visited.add(curr);
                for (int n : getNeighbors(curr)) {
                    vertices.add(n);
                }
            }
        }
        return visited.size() == g.getAllVertices().size();
    }

    /* Overrides objects equals method. */
    public boolean equals(Object o) {
        if (!(o instanceof Graph)) {
            return false;
        }
        Graph other = (Graph) o;
        return neighbors.equals(other.neighbors) && edges.equals(other.edges);
    }

    /* A helper function that adds a new edge from V1 to V2 with WEIGHT as the
       label. */
    private void addEdgeHelper(int v1, int v2, int weight) {
        addVertex(v1);
        addVertex(v2);

        neighbors.get(v1).add(v2);
        neighbors.get(v2).add(v1);

        Edge e1 = new Edge(v1, v2, weight);
        Edge e2 = new Edge(v2, v1, weight);
        edges.get(v1).add(e1);
        edges.get(v2).add(e2);
        allEdges.add(e1);
    }

    public Graph prims(int start) {
        Graph result = new Graph();
        TreeSet<Integer> vertices = getAllVertices();
        
        if (!containsVertex(start)) {
            return null;
        }
        
        if (vertices.size() == 1) {
            result.addVertex(start);
            return result;
        }
        
        HashMap<Integer, Edge> edgeToMST = new HashMap<>();
        
        for (int v : vertices) {
            edgeToMST.put(v, null);
        }
        
        result.addVertex(start);
        
        for (Edge e : getEdges(start)) {
            edgeToMST.put(e.getDest(), e);
        }
        
        PriorityQueue<Integer> frontier = new PriorityQueue<>(new VertexComparator(edgeToMST));
        
        for (int v : vertices) {
            if (v != start) {
                frontier.add(v);
            }
        }
        
        while (!frontier.isEmpty()) {
            int current = frontier.poll();
            
            if (edgeToMST.get(current) == null) {
                return null;
            }
            
            Edge minEdge = edgeToMST.get(current);
            result.addEdge(minEdge);
            
            for (Edge e : getEdges(current)) {
                int adjacent = e.getDest();
                
                if (!result.containsVertex(adjacent) && 
                    (edgeToMST.get(adjacent) == null || 
                     e.getWeight() < edgeToMST.get(adjacent).getWeight())) {
                    edgeToMST.put(adjacent, e);
                    frontier.remove(adjacent);
                    frontier.add(adjacent);
                }
            }
        }
        
        if (result.getAllVertices().size() != vertices.size()) {
            return null;
        }
        
        return result;
    }

    public Graph kruskals() {
        Graph result = new Graph();
        TreeSet<Integer> vertices = getAllVertices();
        
        if (vertices.isEmpty()) {
            return result;
        }
        
        for (int v : vertices) {
            result.addVertex(v);
        }
        
        UnionFind ds = new UnionFind(vertices.size());
        
        HashMap<Integer, Integer> vertexMap = new HashMap<>();
        int idx = 0;
        for (int v : vertices) {
            vertexMap.put(v, idx++);
        }
        
        TreeSet<Edge> sortedEdges = getAllEdges();
        int edgeCount = 0;
        
        for (Edge e : sortedEdges) {
            int v1 = e.getSource();
            int v2 = e.getDest();
            
            int idx1 = vertexMap.get(v1);
            int idx2 = vertexMap.get(v2);
            
            if (ds.find(idx1) != ds.find(idx2)) {
                result.addEdge(e);
                ds.union(idx1, idx2);
                edgeCount++;
            }
            
            if (edgeCount == vertices.size() - 1) {
                break;
            }
        }
        
        if (edgeCount < vertices.size() - 1) {
            return null;
        }
        
        return result;
    }

    private class VertexComparator implements Comparator<Integer> {
        private HashMap<Integer, Edge> edgeToMST;

        public VertexComparator(HashMap<Integer, Edge> edgeToMST) {
            this.edgeToMST = edgeToMST;
        }

        @Override
        public int compare(Integer v1, Integer v2) {
            if (edgeToMST.get(v1) == null && edgeToMST.get(v2) == null) {
                return v1 - v2;
            }
            if (edgeToMST.get(v1) == null) {
                return 1;
            }
            if (edgeToMST.get(v2) == null) {
                return -1;
            }
            
            int weightDiff = edgeToMST.get(v1).compareTo(edgeToMST.get(v2));
            if (weightDiff == 0) {
                return v1 - v2;
            }
            return weightDiff;
        }
    }
}
