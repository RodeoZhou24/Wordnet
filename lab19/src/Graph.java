import java.util.*;

public class Graph {

    private LinkedList<Edge>[] adjLists;
    private int vertexCount;

    /* Initializes a graph with NUMVERTICES vertices and no Edges. */
    public Graph(int numVertices) {
        adjLists = (LinkedList<Edge>[]) new LinkedList[numVertices];
        for (int k = 0; k < numVertices; k++) {
            adjLists[k] = new LinkedList<Edge>();
        }
        vertexCount = numVertices;
    }

    /* Adds a directed Edge (V1, V2) to the graph. That is, adds an edge
       in ONE directions, from v1 to v2. */
    public void addEdge(int v1, int v2) {
        addEdge(v1, v2, 0);
    }

    /* Adds an undirected Edge (V1, V2) to the graph. That is, adds an edge
       in BOTH directions, from v1 to v2 and from v2 to v1. */
    public void addUndirectedEdge(int v1, int v2) {
        addUndirectedEdge(v1, v2, 0);
    }

    /* Adds a directed Edge (V1, V2) to the graph with weight WEIGHT. If the
       Edge already exists, replaces the current Edge with a new Edge with
       weight WEIGHT. */
    public void addEdge(int v1, int v2, int weight) {
        Edge edge = getEdge(v1, v2);
        if (edge != null) {
            adjLists[v1].remove(edge);
        }
        adjLists[v1].add(new Edge(v1, v2, weight));
    }

    /* Adds an undirected Edge (V1, V2) to the graph with weight WEIGHT. If the
       Edge already exists, replaces the current Edge with a new Edge with
       weight WEIGHT. */
    public void addUndirectedEdge(int v1, int v2, int weight) {
        addEdge(v1, v2, weight);
        addEdge(v2, v1, weight);
    }

    /* Returns true if there exists an Edge from vertex FROM to vertex TO.
       Returns false otherwise. */
    public boolean isAdjacent(int from, int to) {
        return getEdge(from, to) != null;
    }

    /* Returns a list of all the vertices u such that the Edge (V, u)
       exists in the graph. */
    public List<Integer> neighbors(int v) {
        List<Integer> neighborsList = new ArrayList<>();
        for (Edge edge : adjLists[v]) {
            neighborsList.add(edge.to());
        }
        return neighborsList;
    }
    /* Returns the number of incoming Edges for vertex V. */
    public int inDegree(int v) {
        int count = 0;
        for (int i = 0; i < vertexCount; i++) {
            if (isAdjacent(i, v)) {
                count++;
            }
        }
        return count;
    }

    /* Returns a list of the vertices that lie on the shortest path from start to stop. 
    If no such path exists, you should return an empty list. If START == STOP, returns a List with START. */
    public ArrayList<Integer> shortestPath(int start, int stop) {
        if (start == stop) {
            ArrayList<Integer> path = new ArrayList<>();
            path.add(start);
            return path;
        }

        int[] distances = new int[vertexCount];
        Arrays.fill(distances, Integer.MAX_VALUE);
        distances[start] = 0;

        int[] predecessors = new int[vertexCount];
        Arrays.fill(predecessors, -1);

        boolean[] visited = new boolean[vertexCount];

        PriorityQueue<Integer> fringe = new PriorityQueue<>(
            (v1, v2) -> Integer.compare(distances[v1], distances[v2])
        );
        
        fringe.add(start);

        while (!fringe.isEmpty()) {
            int current = fringe.poll();
            if (current == stop) {
                break;
            }
            if (visited[current]) {
                continue;
            }
            visited[current] = true;      
            for (Edge edge : adjLists[current]) {
                int neighbor = edge.to();
                int weight = edge.weight;
                
                if (!visited[neighbor] && distances[current] + weight < distances[neighbor]) {
                    distances[neighbor] = distances[current] + weight;
                    predecessors[neighbor] = current;
                    fringe.add(neighbor);
                }
            }
        }
        
        if (predecessors[stop] == -1) {
            return new ArrayList<>();
        }
        
        ArrayList<Integer> path = new ArrayList<>();
        for (int at = stop; at != -1; at = predecessors[at]) {
            path.add(0, at);
        }
        
        return path;
    }

    private Edge getEdge(int v1, int v2) {
        for (Edge edge : adjLists[v1]) {
            if (edge.to() == v2) {
                return edge;
            }
        }
        return null;
    }

    private class Edge {

        private int from;
        private int to;
        private int weight;

        Edge(int from, int to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        public String toString() {
            return "(" + from + ", " + to + ", weight = " + weight + ")";
        }

        public int to() {
            return this.to;
        }
    }
}