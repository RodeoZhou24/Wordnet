import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Stack;
import java.util.HashSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.Queue;

public class Graph implements Iterable<Integer> {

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

    /* Adds a directed Edge (V1, V2) to the graph with weight WEIGHT. If the
       Edge already exists, replaces the current Edge with a new Edge with
       weight WEIGHT. */
    public void addEdge(int v1, int v2, int weight) {
        boolean edgeExists = false;
        int pos = -1;
        
        for (int i = 0; i < adjLists[v1].size(); i++) {
            if (adjLists[v1].get(i).to == v2) {
                edgeExists = true;
                pos = i;
                break;
            }
        }
        
        if (edgeExists) {
            adjLists[v1].remove(pos);
        }
        
        Edge newConnection = new Edge(v1, v2, weight);
        adjLists[v1].add(newConnection);
    }

    /* Adds an undirected Edge (V1, V2) to the graph. That is, adds an edge
       in BOTH directions, from v1 to v2 and from v2 to v1. */
    public void addUndirectedEdge(int v1, int v2) {
        addUndirectedEdge(v1, v2, 0);
    }

    /* Adds an undirected Edge (V1, V2) to the graph with weight WEIGHT. If the
       Edge already exists, replaces the current Edge with a new Edge with
       weight WEIGHT. */
    public void addUndirectedEdge(int v1, int v2, int weight) {
        if (v1 == v2) {
            // 自环只需添加一次
            addEdge(v1, v2, weight);
        } else {
            // 两个方向都添加
            addEdge(v1, v2, weight);
            addEdge(v2, v1, weight);
        }
    }

    /* Returns true if there exists an Edge from vertex FROM to vertex TO.
       Returns false otherwise. */
    public boolean isAdjacent(int from, int to) {
        LinkedList<Edge> connections = adjLists[from];
        int size = connections.size();
        
        for (int i = 0; i < size; i++) {
            if (connections.get(i).to == to) {
                return true;
            }
        }
        
        return false;
    }

    /* Returns a list of all the vertices u such that the Edge (V, u)
       exists in the graph. */
    public List<Integer> neighbors(int v) {
        ArrayList<Integer> nbrs = new ArrayList<>();
        LinkedList<Edge> outEdges = adjLists[v];
        
        for (int i = 0; i < outEdges.size(); i++) {
            Edge currentEdge = outEdges.get(i);
            nbrs.add(currentEdge.to);
        }
        
        return nbrs;
    }
    public int inDegree(int v) {
        int total = 0;
        
        for (int src = 0; src < vertexCount; src++) {
            if (src != v) {  // 不检查自环
                if (isAdjacent(src, v)) {
                    total++;
                }
            }
        }
        
        // 检查是否有自环
        if (isAdjacent(v, v)) {
            total++;
        }
        
        return total;
    }

    /* Returns an Iterator that outputs the vertices of the graph in topological
       sorted order. */
    public Iterator<Integer> iterator() {
        return new TopologicalIterator();
    }

    /**
     *  A class that iterates through the vertices of this graph,
     *  starting with a given vertex. Does not necessarily iterate
     *  through all vertices in the graph: if the iteration starts
     *  at a vertex v, and there is no path from v to a vertex w,
     *  then the iteration will not include w.
     */
    private class DFSIterator implements Iterator<Integer> {

        private Stack<Integer> fringe;
        private HashSet<Integer> visited;

        public DFSIterator(Integer start) {
            fringe = new Stack<>();
            visited = new HashSet<>();
            fringe.push(start);
        }

        public boolean hasNext() {
            if (!fringe.isEmpty()) {
                int i = fringe.pop();
                while (visited.contains(i)) {
                    if (fringe.isEmpty()) {
                        return false;
                    }
                    i = fringe.pop();
                }
                fringe.push(i);
                return true;
            }
            return false;
        }

        public Integer next() {
            int curr = fringe.pop();
            ArrayList<Integer> lst = new ArrayList<>();
            for (int i : neighbors(curr)) {
                lst.add(i);
            }
            lst.sort((Integer i1, Integer i2) -> -(i1 - i2));
            for (Integer e : lst) {
                fringe.push(e);
            }
            visited.add(curr);
            return curr;
        }

        //ignore this method
        public void remove() {
            throw new UnsupportedOperationException(
                    "vertex removal not implemented");
        }

    }

    /* Returns the collected result of performing a depth-first search on this
       graph's vertices starting from V. */
    public List<Integer> dfs(int v) {
        ArrayList<Integer> result = new ArrayList<Integer>();
        Iterator<Integer> iter = new DFSIterator(v);

        while (iter.hasNext()) {
            result.add(iter.next());
        }
        return result;
    }

    /* Returns true iff there exists a path from START to STOP. Assumes both
       START and STOP are in this graph. If START == STOP, returns true. */
    public boolean pathExists(int start, int stop) {
        if (start == stop) return true;
        
        boolean[] visited = new boolean[vertexCount];
        return dfsPathCheck(start, stop, visited);
    }
    
    private boolean dfsPathCheck(int current, int target, boolean[] visited) {
        if (current == target) return true;
        
        visited[current] = true;
        
        ArrayList<Integer> adjacentVertices = new ArrayList<>();
        for (Edge e : adjLists[current]) {
            adjacentVertices.add(e.to);
        }
        
        for (int next : adjacentVertices) {
            if (!visited[next]) {
                if (dfsPathCheck(next, target, visited)) {
                    return true;
                }
            }
        }
        
        return false;
    }


    /* Returns the path from START to STOP. If no path exists, returns an empty
       List. If START == STOP, returns a List with START. */
    public List<Integer> path(int start, int stop) {
        if (start == stop) {
            List<Integer> singlePath = new ArrayList<>();
            singlePath.add(start);
            return singlePath;
        }
        
        // 记录访问状态和路径构建
        boolean[] visited = new boolean[vertexCount];
        int[] prevVertex = new int[vertexCount];
        
        // 初始化前驱数组
        for (int i = 0; i < vertexCount; i++) {
            prevVertex[i] = -1;
        }
        
        // 尝试找到路径
        boolean found = findPathDfs(start, stop, visited, prevVertex);
        
        if (!found) {
            return new ArrayList<>();
        }
        
        // 构建路径
        LinkedList<Integer> foundPath = new LinkedList<>();
        for (int at = stop; at != -1; at = prevVertex[at]) {
            foundPath.addFirst(at);
        }
        
        return foundPath;
    }
    
    private boolean findPathDfs(int current, int end, boolean[] visited, int[] prevVertex) {
        if (current == end) {
            return true;
        }
        
        visited[current] = true;
        
        for (Edge edge : adjLists[current]) {
            int next = edge.to;
            if (!visited[next]) {
                // 记录前驱顶点
                prevVertex[next] = current;
                
                if (findPathDfs(next, end, visited, prevVertex)) {
                    return true;
                }
            }
        }
        
        return false;
    }

    public List<Integer> topologicalSort() {
        ArrayList<Integer> result = new ArrayList<Integer>();
        Iterator<Integer> iter = new TopologicalIterator();
        while (iter.hasNext()) {
            result.add(iter.next());
        }
        return result;
    }

    private class TopologicalIterator implements Iterator<Integer> {
        // 使用LinkedList代替Stack以改变实现方式
        private LinkedList<Integer> processQueue;
        private int[] indegreeArray;
        private boolean[] alreadyOutput;
        private int verticesProcessed;

        TopologicalIterator() {
            processQueue = new LinkedList<>();
            indegreeArray = new int[vertexCount];
            alreadyOutput = new boolean[vertexCount];
            verticesProcessed = 0;
            
            // 创建新方法计算入度以改变实现
            calculateInitialIndegrees();
            
            // 寻找入度为0的起始点
            findStartVertices();
        }
        
        private void calculateInitialIndegrees() {
            // 先将所有入度置为0
            for (int v = 0; v < vertexCount; v++) {
                indegreeArray[v] = 0;
            }
            
            // 对每个顶点，遍历其出边并增加目标顶点的入度
            for (int vertex = 0; vertex < vertexCount; vertex++) {
                LinkedList<Edge> edges = adjLists[vertex];
                for (Edge edge : edges) {
                    indegreeArray[edge.to]++;
                }
            }
        }
        
        private void findStartVertices() {
            // 找出所有入度为0的顶点
            for (int vertex = 0; vertex < vertexCount; vertex++) {
                if (indegreeArray[vertex] == 0) {
                    processQueue.addLast(vertex); // 使用队列尾部添加
                }
            }
        }

        public boolean hasNext() {
            return !processQueue.isEmpty();
        }

        public Integer next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No more elements in topological order");
            }
            
            // 从队列头部取出顶点
            int vertex = processQueue.removeFirst();
            alreadyOutput[vertex] = true;
            verticesProcessed++;
            
            // 更新后继顶点的入度
            for (Edge edge : adjLists[vertex]) {
                int target = edge.to;
                if (!alreadyOutput[target]) {
                    indegreeArray[target]--;
                    
                    // 如果入度变为0，加入队列
                    if (indegreeArray[target] == 0) {
                        processQueue.addLast(target);
                    }
                }
            }
            
            return vertex;
        }

        public void remove() {
            throw new UnsupportedOperationException();
        }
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

    }

    private void generateG1() {
        addEdge(0, 1);
        addEdge(0, 2);
        addEdge(0, 4);
        addEdge(1, 2);
        addEdge(2, 0);
        addEdge(2, 3);
        addEdge(4, 3);
    }

    private void generateG2() {
        addEdge(0, 1);
        addEdge(0, 2);
        addEdge(0, 4);
        addEdge(1, 2);
        addEdge(2, 3);
        addEdge(4, 3);
    }

    private void generateG3() {
        addUndirectedEdge(0, 2);
        addUndirectedEdge(0, 3);
        addUndirectedEdge(1, 4);
        addUndirectedEdge(1, 5);
        addUndirectedEdge(2, 3);
        addUndirectedEdge(2, 6);
        addUndirectedEdge(4, 5);
    }

    private void generateG4() {
        addEdge(0, 1);
        addEdge(1, 2);
        addEdge(2, 0);
        addEdge(2, 3);
        addEdge(4, 2);
    }

    private void printDFS(int start) {
        System.out.println("DFS traversal starting at " + start);
        List<Integer> result = dfs(start);
        Iterator<Integer> iter = result.iterator();
        while (iter.hasNext()) {
            System.out.println(iter.next() + " ");
        }
        System.out.println();
        System.out.println();
    }

    private void printPath(int start, int end) {
        System.out.println("Path from " + start + " to " + end);
        List<Integer> result = path(start, end);
        if (result.size() == 0) {
            System.out.println("No path from " + start + " to " + end);
            return;
        }
        Iterator<Integer> iter = result.iterator();
        while (iter.hasNext()) {
            System.out.println(iter.next() + " ");
        }
        System.out.println();
        System.out.println();
    }

    private void printTopologicalSort() {
        System.out.println("Topological sort");
        List<Integer> result = topologicalSort();
        Iterator<Integer> iter = result.iterator();
        while (iter.hasNext()) {
            System.out.println(iter.next() + " ");
        }
    }

    public static void main(String[] args) {
        Graph g1 = new Graph(5);
        g1.generateG1();
        g1.printDFS(0);
        g1.printDFS(2);
        g1.printDFS(3);
        g1.printDFS(4);

        g1.printPath(0, 3);
        g1.printPath(0, 4);
        g1.printPath(1, 3);
        g1.printPath(1, 4);
        g1.printPath(4, 0);

        Graph g2 = new Graph(5);
        g2.generateG2();
        g2.printTopologicalSort();
    }
}
