public class HeapSort {


    public static void sort(int[] arr) {
        if (arr.length <= 1) {
            return;
        }
        
        heapify(arr);
        
        for (int i = arr.length - 1; i > 0; i--) {
            swap(arr, 0, i);
            bubbleDown(arr, 0, i);
        }
    }

    private static void heapify(int[] arr) {
        for (int i = arr.length / 2 - 1; i >= 0; i--) {
            bubbleDown(arr, i, arr.length);
        }
    }


    /**
     * @param arr
     * @param i
     * @param limit
     *
     * Bubble down the element at index i in the array arr, stopping at index limit.
     * This allows you to bubble down only in the unsorted part of the array.
     * Any elements at indices >= limit will remain untouched.
     */
    private static void bubbleDown(int[] arr, int i, int limit) {
        int left = getLeftChild(i);
        int right = getRightChild(i);
        int maxChild = max(arr, left, right, limit);
        if (left >= limit) {
            return;
        }
        if (arr[i] < arr[maxChild]) {
            swap(arr, i, maxChild);
            bubbleDown(arr, maxChild, limit);
        }
    }

    /**
     * @param arr
     * @param i
     * @param j
     *
     * Swap the elements at indices i and j in the array arr.
     */
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    /**
     * @param arr
     * @param i
     * @param j
     * @param limit
     * @return the index of the maximum element between the elements at
     *         indices i and j in the array arr, stopping at index limit.
     *
     */
    private static int max(int[] arr, int i, int j, int limit) {
        if (j >= limit || arr[i] > arr[j]) {
            return i;
        }
        return j;
    }


    /**
     * @param i
     * @return the index of the left child of the node at index i
     *
     * Note that this is different from what we covered in the Heaps lab, as the root
     * of the heap is at index 0, not 1.
     */
    private static int getLeftChild(int i) {
        return 2 * i + 1;
    }

    /**
     * @param i
     * @return the index of the right child of the node at index i
     *
     * Note that this is different from what we covered in the Heaps lab, as the root
     * of the heap is at index 0, not 1.
     */
    private static int getRightChild(int i) {
        return 2 * i + 2;
    }


}

