package com.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class Graph {
    private final Set<String> nodes;
    private final List<Edge> edges;
    private final Map<String, List<Edge>> adjacencyList;

    public Graph(List<String> nodes, List<Edge> edges) {
        this.nodes = new HashSet<>(nodes);
        this.edges = new ArrayList<>(edges);
        this.adjacencyList = buildAdjacencyList();
    }

    private Map<String, List<Edge>> buildAdjacencyList() {
        Map<String, List<Edge>> adj = new HashMap<>();
        for (String n : nodes) {
            adj.put(n, new ArrayList<>());
        }
        for (Edge e : edges) {
            adj.get(e.getFrom()).add(e);
            adj.get(e.getTo()).add(new Edge(e.getTo(), e.getFrom(), e.getWeight()));
        }
        return adj;
    }

    public static Graph fromJson(JsonObject graphJson) {
        JsonArray nodesArray = graphJson.getAsJsonArray("nodes");
        List<String> nodeList = new ArrayList<>();
        for (JsonElement el : nodesArray) {
            nodeList.add(el.getAsString());
        }

        JsonArray edgesArray = graphJson.getAsJsonArray("edges");
        List<Edge> edgeList = new ArrayList<>();
        for (JsonElement el : edgesArray) {
            JsonObject obj = el.getAsJsonObject();
            edgeList.add(new Edge(
                    obj.get("from").getAsString(),
                    obj.get("to").getAsString(),
                    obj.get("weight").getAsInt()
            ));
        }

        return new Graph(nodeList, edgeList);
    }

    public Set<String> getNodes() { return nodes; }
    public List<Edge> getEdges() { return edges; }
    public Map<String, List<Edge>> getAdjacencyList() { return adjacencyList; }
    public int getVertexCount() { return nodes.size(); }
    public int getEdgeCount() { return edges.size(); }

    public boolean isConnected() {
        if (nodes.isEmpty()) return true;
        Set<String> visited = new HashSet<>();
        dfs(nodes.iterator().next(), visited);
        return visited.size() == nodes.size();
    }

    private void dfs(String node, Set<String> visited) {
        visited.add(node);
        for (Edge e : adjacencyList.getOrDefault(node, List.of())) {
            String neigh = e.getTo();
            if (!visited.contains(neigh)) dfs(neigh, visited);
        }
    }

    public void exportToDot(String filename) throws IOException {
        try (PrintWriter w = new PrintWriter(filename)) {
            w.println("graph G {");
            w.println("  node [shape=circle];");
            for (Edge e : edges) {
                w.printf("  \"%s\" -- \"%s\" [label=%d];%n",
                        e.getFrom(), e.getTo(), e.getWeight());
            }
            w.println("}");
            System.out.println("Created: " + filename);
        }
    }

    public static void exportMSTToDot(List<Edge> mstEdges, String filename) throws IOException {
        try (PrintWriter w = new PrintWriter(filename)) {
            w.println("graph MST {");
            w.println("  node [shape=circle, style=filled, fillcolor=lightblue];");
            for (Edge e : mstEdges) {
                w.printf("  \"%s\" -- \"%s\" [label=%d, color=red, penwidth=2];%n",
                        e.getFrom(), e.getTo(), e.getWeight());
            }
            w.println("}");
            System.out.println("Created: " + filename);
        }
    }
}