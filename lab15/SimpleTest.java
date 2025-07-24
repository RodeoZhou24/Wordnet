public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("Testing MinHeap and MinHeapPQ implementations...");
        
        // Test MinHeap
        testMinHeap();
        
        // Test MinHeapPQ
        testMinHeapPQ();
        
        System.out.println("All tests passed!");
    }
    
    private static void testMinHeap() {
        System.out.println("\n=== Testing MinHeap ===");
        MinHeap<Integer> heap = new MinHeap<>();
        
        // Test empty heap
        assert heap.size() == 0;
        assert heap.findMin() == null;
        assert heap.removeMin() == null;
        
        // Test insert and basic operations
        heap.insert(5);
        heap.insert(3);
        heap.insert(8);
        heap.insert(1);
        heap.insert(7);
        
        assert heap.size() == 5;
        assert heap.findMin().equals(1);
        
        // Test removeMin maintains order
        assert heap.removeMin().equals(1);
        assert heap.removeMin().equals(3);
        assert heap.removeMin().equals(5);
        assert heap.removeMin().equals(7);
        assert heap.removeMin().equals(8);
        assert heap.size() == 0;
        
        System.out.println("MinHeap tests passed!");
    }
    
    private static void testMinHeapPQ() {
        System.out.println("\n=== Testing MinHeapPQ ===");
        MinHeapPQ<String> pq = new MinHeapPQ<>();
        
        // Test empty PQ
        assert pq.size() == 0;
        assert pq.peek() == null;
        assert pq.poll() == null;
        
        // Test insert and priority ordering
        pq.insert("low", 5.0);
        pq.insert("high", 1.0);
        pq.insert("medium", 3.0);
        pq.insert("higher", 2.0);
        
        assert pq.size() == 4;
        assert pq.peek().equals("high");
        
        // Test poll maintains priority order
        assert pq.poll().equals("high");    // priority 1.0
        assert pq.poll().equals("higher");  // priority 2.0
        assert pq.poll().equals("medium");  // priority 3.0
        assert pq.poll().equals("low");     // priority 5.0
        assert pq.size() == 0;
        
        System.out.println("MinHeapPQ tests passed!");
    }
}
