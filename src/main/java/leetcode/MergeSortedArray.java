package leetcode;

import java.util.Arrays;

/*
* Url: https://leetcode.com/problems/merge-sorted-array/description/
88. Merge Sorted Array
* */

public class MergeSortedArray {

    public static void main(String[] args) {
        int[] num1 = {1, 2, 3, 0, 0, 0};
        int[] num2 = {2, 5, 6};
        var result  =  merge(num1, 3, num2, 3);
        System.out.println(Arrays.toString(result));

        result  =  merge(new int[]{1}, 1, new int[]{}, 0);
        System.out.println(Arrays.toString(result));

        result  =  merge(new int[]{0}, 0,new int[]{1}, 1);
        System.out.println(Arrays.toString(result));

    }

    public static int[] merge(int[] nums1, int m, int[] nums2, int n) {
        for (int j = 0, i = m; j < n; j++) {
            nums1[i] = nums2[j];
            i++;
        }
        Arrays.sort(nums1);
        return nums1;
    }
}
