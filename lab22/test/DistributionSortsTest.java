import java.util.Arrays;

public class DistributionSortsTest {

    public static void testCountingSort() {
        int[] arr = {6, 7, 0, 1, 5, 7, 3, 4, 3, 8, 0, 5, 9, 3, 7, 2, 0, 5, 6, 3};
        int[] expected = {0, 0, 0, 1, 2, 3, 3, 3, 3, 4, 5, 5, 5, 6, 6, 7, 7, 7, 8, 9};
        
        DistributionSorts.countingSort(arr);
        
        if (Arrays.equals(arr, expected)) {
            System.out.println("✓ Counting sort test passed!");
        } else {
            System.out.println("✗ Counting sort test failed!");
            System.out.println("Expected: " + Arrays.toString(expected));
            System.out.println("Got: " + Arrays.toString(arr));
        }
    }
    
    public static void testLSDRadixSort() {
        int[] arr = {356, 112, 904, 294, 209, 820, 394, 810};
        int[] expected = {112, 209, 294, 356, 394, 810, 820, 904};
        
        DistributionSorts.lsdRadixSort(arr);
        
        if (Arrays.equals(arr, expected)) {
            System.out.println("✓ LSD Radix sort test passed!");
        } else {
            System.out.println("✗ LSD Radix sort test failed!");
            System.out.println("Expected: " + Arrays.toString(expected));
            System.out.println("Got: " + Arrays.toString(arr));
        }
    }
    
    public static void main(String[] args) {
        testCountingSort();
        testLSDRadixSort();
    }
}

