package com.example;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class UnionFind {
    private final Map<String, String> parent;
    private final Map<String, Integer> rank;
    private long operations = 0;

    public UnionFind(Set<String> nodes) {
        parent = new HashMap<>();
        rank = new HashMap<>();
        for (String n : nodes) {
            parent.put(n, n);
            rank.put(n, 0);
            operations++;
        }
    }

    public String find(String x) {
        operations++;
        if (!parent.get(x).equals(x)) {
            parent.put(x, find(parent.get(x)));
            operations++;
        }
        return parent.get(x);
    }

    public boolean union(String x, String y) {
        operations++;
        String rx = find(x);
        String ry = find(y);
        if (rx.equals(ry)) return false;

        int rankX = rank.get(rx);
        int rankY = rank.get(ry);
        if (rankX > rankY) {
            parent.put(ry, rx);
        } else if (rankX < rankY) {
            parent.put(rx, ry);
        } else {
            parent.put(ry, rx);
            rank.put(rx, rankX + 1);
        }
        operations++;
        return true;
    }

    public long getOperations() {
        return operations;
    }
}