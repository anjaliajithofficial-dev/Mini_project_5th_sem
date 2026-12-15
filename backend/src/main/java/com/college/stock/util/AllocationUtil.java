package com.college.stock.util;

import java.util.Arrays;

public final class AllocationUtil {
    public static int[] distributeIntegers(int[] requested, int total) {
        int n = requested.length;
        int[] alloc = new int[n];
        if (n == 0 || total <= 0)
            return alloc;
        int sum = Arrays.stream(requested).sum();
        if (sum == 0)
            return alloc;
        double[] frac = new double[n];
        int floorSum = 0;
        for (int i = 0; i < n; i++) {
            double exact = ((double) requested[i] / sum) * total;
            int floor = (int) Math.floor(exact);
            alloc[i] = floor;
            floorSum += floor;
            frac[i] = exact - floor;
        }
        int rem = total - floorSum;
        if (rem > 0) {
            Integer[] order = new Integer[n];
            for (int i = 0; i < n; i++)
                order[i] = i;
            Arrays.sort(order, (a, b) -> Double.compare(frac[b], frac[a]));
            for (int i = 0; i < rem; i++)
                alloc[order[i]]++;
        }
        return alloc;
    }
}