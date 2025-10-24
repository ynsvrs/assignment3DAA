package com.example;

import java.util.*;

public class KruskalMST {
    public static class Result {
        List<Edge> mstEdges;
        int totalCost;
        long operations;
        double executionTimeMs;

        public Result(List<Edge> mstEdges, int totalCost, long operations, double executionTimeMs) {
            this.mstEdges = mstEdges;
            this.totalCost = totalCost;
            this.operations = operations;
            this.executionTimeMs = executionTimeMs;
        }
    }

    public static Result findMST(Graph graph) {
        long startTime = System.nanoTime();
        long operations = 0;

        List<Edge> edges = new ArrayList<>(graph.getEdges());
        operations += edges.size() * Math.log(edges.size());
        Collections.sort(edges);

        UnionFind uf = new UnionFind(graph.getNodes());
        List<Edge> mst = new ArrayList<>();
        int cost = 0;

        for (Edge e : edges) {
            operations += 2;
            if (uf.union(e.getFrom(), e.getTo())) {
                mst.add(e);
                cost += e.getWeight();
            }
        }

        operations += uf.getOperations();
        if (mst.size() < graph.getVertexCount() - 1) {
            throw new IllegalArgumentException("Graph is disconnected; no MST exists.");
        }

        double timeMs = (System.nanoTime() - startTime) / 1_000_000.0;
        return new Result(mst, cost, operations, timeMs);
    }
}