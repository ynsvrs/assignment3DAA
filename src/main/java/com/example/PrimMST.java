package com.example;

import java.util.*;

public class PrimMST {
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

        Set<String> visited = new HashSet<>();
        List<Edge> mst = new ArrayList<>();
        PriorityQueue<Edge> pq = new PriorityQueue<>();
        int cost = 0;

        String start = graph.getNodes().iterator().next();
        visited.add(start);
        operations += graph.getAdjacencyList().get(start).size();
        pq.addAll(graph.getAdjacencyList().get(start));

        while (!pq.isEmpty() && visited.size() < graph.getVertexCount()) {
            Edge e = pq.poll();
            operations++;
            String v = visited.contains(e.getFrom()) ? e.getTo() : e.getFrom();
            if (visited.contains(v)) continue;

            visited.add(v);
            mst.add(e);
            cost += e.getWeight();
            operations += graph.getAdjacencyList().get(v).size();
            for (Edge next : graph.getAdjacencyList().get(v)) {
                if (!visited.contains(next.getTo())) {
                    pq.add(next);
                }
            }
        }

        if (visited.size() < graph.getVertexCount()) {
            throw new IllegalArgumentException("Graph is disconnected; no MST exists.");
        }

        double timeMs = (System.nanoTime() - startTime) / 1_000_000.0;
        return new Result(mst, cost, operations, timeMs);
    }
}