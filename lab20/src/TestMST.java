import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.TreeSet;

public class TestMST {
    public static void main(String[] args) {
        // Test case 1: Connected graph
        System.out.println("Test Case 1: Connected Graph");
        Graph connectedGraph = loadGraphFromFile("test/inputs/graphTestNormal.in");
        runTests(connectedGraph, 0);
        
        // Test case 2: Single vertex graph
        System.out.println("\nTest Case 2: Single Vertex Graph");
        Graph singleVertexGraph = new Graph();
        singleVertexGraph.addVertex(0);
        runTests(singleVertexGraph, 0);
        
        // Test case 3: Disconnected graph
        System.out.println("\nTest Case 3: Disconnected Graph");
        Graph disconnectedGraph = new Graph();
        disconnectedGraph.addVertex(0);
        disconnectedGraph.addVertex(1);
        disconnectedGraph.addEdge(0, 1, 1);
        disconnectedGraph.addVertex(2);
        disconnectedGraph.addVertex(3);
        runTests(disconnectedGraph, 0);
    }
    
    private static void runTests(Graph graph, int source) {
        System.out.println("Original Graph Structure:");
        displayGraph(graph);
        
        System.out.println("MST using Prim's Algorithm:");
        Graph primResult = graph.prims(source);
        displayGraph(primResult);
        
        System.out.println("MST using Kruskal's Algorithm:");
        Graph kruskalResult = graph.kruskals();
        displayGraph(kruskalResult);
        
        boolean areEqual = (primResult == null && kruskalResult == null) || 
                           (primResult != null && kruskalResult != null && primResult.equals(kruskalResult));
        System.out.println("Are MSTs identical: " + areEqual);
    }
    
    private static void displayGraph(Graph graph) {
        if (graph == null) {
            System.out.println("Graph is disconnected, no MST exists");
            return;
        }
        
        System.out.println("Number of vertices: " + graph.getAllVertices().size());
        System.out.println("Number of edges: " + graph.getAllEdges().size());
        System.out.println("Edge list:");
        for (Edge edge : graph.getAllEdges()) {
            System.out.println(edge);
        }
    }
    
    public static Graph loadGraphFromFile(String filePath) {
        Charset charset = Charset.forName("US-ASCII");
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), charset)) {
            Graph graph = new Graph();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(", ");
                if (parts.length == 3) {
                    int src = Integer.parseInt(parts[0]);
                    int dst = Integer.parseInt(parts[1]);
                    int weight = Integer.parseInt(parts[2]);
                    graph.addEdge(src, dst, weight);
                } else if (parts.length == 1) {
                    graph.addVertex(Integer.parseInt(parts[0]));
                } else {
                    throw new IllegalArgumentException("Invalid input file format!");
                }
            }
            return graph;
        } catch (IOException e) {
            System.err.println("IO Exception: " + e.getMessage());
            System.exit(1);
            return null;
        }
    }
} 