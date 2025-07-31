public class UnionFind {
    private int[] representative;

    public UnionFind(int size) {
        representative = new int[size];
        for (int i = 0; i < size; i++) {
            representative[i] = i;
        }
    }

    public int find(int element) {
        int root = element;
        while (representative[root] != root) {
            root = representative[root];
        }
        
        // Path compression
        while (element != root) {
            int next = representative[element];
            representative[element] = root;
            element = next;
        }
        
        return root;
    }

    public void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        
        if (rootA != rootB) {
            representative[rootA] = rootB;
        }
    }
} 