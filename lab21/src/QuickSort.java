public class QuickSort {

    /**
     * @param arr
     *
     * Sort the array arr using quicksort with the 3-scan partition algorithm.
     * The quicksort algorithm is as follows:
     * 1. Select a pivot, partition array in place around the pivot.
     * 2. Recursively call quicksort on each subsection of the modified array.
     */
    public static int[] sort(int[] arr) {
        quickSort(arr, 0, arr.length);
        return arr;
    }

    private static void quickSort(int[] arr, int start, int end) {
        if (end - start <= 1) {
            return;
        }
        
        int[] partitionIndices = partition(arr, start, end);
        int lessEnd = partitionIndices[0];
        int greaterStart = partitionIndices[1];
        
        quickSort(arr, start, lessEnd);
        quickSort(arr, greaterStart, end);
    }

    private static int[] partition(int[] arr, int start, int end) {
        int pivot = arr[start];
        int less = start;
        int equal = start;
        int greater = end;
        
        while (equal < greater) {
            if (arr[equal] < pivot) {
                swap(arr, less, equal);
                less++;
                equal++;
            } else if (arr[equal] == pivot) {
                equal++;
            } else {
                greater--;
                swap(arr, equal, greater);
            }
        }
        
        return new int[]{less, greater};
    }
    
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}   
