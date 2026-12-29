package ds;

import java.util.Comparator;

public class MySort {
    /**
     * 对数组进行降序排序（快速排序，原地排序）
     * @param arr 待排序数组
     * @param size 有效元素个数
     */
    public static void sort(int[] arr, int size) {
        if (arr == null || size <= 1) {
            return;
        }
        int n = Math.min(size, arr.length);
        quickSort(arr, 0, n - 1);
    }

    private static void quickSort(int[] arr, int left, int right) {
        if (left >= right) {
            return;
        }
        int i = left;
        int j = right;
        int pivot = arr[(left + right) >>> 1];
        while (i <= j) {
            while (arr[i] > pivot) {
                i++;
            }
            while (arr[j] < pivot) {
                j--;
            }
            if (i <= j) {
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                i++;
                j--;
            }
        }
        if (left < j) {
            quickSort(arr, left, j);
        }
        if (i < right) {
            quickSort(arr, i, right);
        }
    }

    /**
     * 使用比较器对任意对象数组进行稳定的插入排序。
     * @param arr 待排序数组
     * @param size 有效元素个数
     * @param comparator 标准比较器：compare(a,b) < 0 表示 a 排在 b 前
     * @param <T> 元素类型
     */
    public static <T> void sort(T[] arr, int size, Comparator<? super T> comparator) {
        if (arr == null || comparator == null || size <= 1) {
            return;
        }
        int n = Math.min(size, arr.length);
        for (int i = 1; i < n; i++) {
            T key = arr[i];
            int j = i - 1;
            while (j >= 0 && comparator.compare(arr[j], key) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }
}
