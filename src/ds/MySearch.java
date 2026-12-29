package ds;

public class MySearch {
    /**
     * 判断数组中是否包含指定元素（降序有序数组二分查找）
     * @param arr 数组（前 size 个元素按降序排列）
     * @param size 有效元素个数
     * @param val 要查找的值
     * @return 是否包含该值
     */
    public static boolean contains(int[] arr, int size, int val) {
        if (arr == null || size <= 0) {
            return false;
        }
        int low = 0;
        int high = Math.min(size, arr.length) - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (arr[mid] == val) {
                return true;
            }
            if (arr[mid] > val) {
                low = mid + 1;      // 降序：中间值偏大，目标只能在右半区
            } else {
                high = mid - 1;
            }
        }
        return false;
    }
}
