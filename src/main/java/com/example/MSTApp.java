package com.example;

import com.google.gson.*;
import java.io.*;
import java.util.*;

public class MSTApp {
    private static int vizCount = 0;
    private static final int MAX_VIZ = 5;

    public static void main(String[] args) throws IOException {
        String[] sizes = {"assign_3_small", "assign_3_medium", "assign_3_large", "assign_3_xlarge"};
        List<Map<String, Object>> allResults = new ArrayList<>();

        for (String size : sizes) {
            String inputFile = size + ".json";
            String outputFile = "data/output/" + size + "_output.json";
            JsonObject json = readJson(inputFile);
            List<Map<String, Object>> results = processGraphs(json, size);
            allResults.addAll(results);
            writeJson(outputFile, Map.of("results", results));
            System.out.println("Processed " + inputFile + " -> " + outputFile);
        }

        writeJson("data/output/combined_output.json", Map.of("results", allResults));
        writeCsv(allResults);
    }

    private static JsonObject readJson(String file) throws IOException {
        try (InputStream is = MSTApp.class.getClassLoader().getResourceAsStream(file)) {
            if (is == null) throw new IOException("Resource not found: " + file);
            try (Reader reader = new InputStreamReader(is)) {
                return new Gson().fromJson(reader, JsonObject.class);
            }
        }
    }

    private static void writeJson(String file, Map<String, Object> data) throws IOException {
        new File("data/output").mkdirs();
        try (Writer writer = new FileWriter(file)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(data, writer);
        }
    }

    private static void writeCsv(List<Map<String, Object>> results) throws IOException {
        new File("report").mkdirs();
        try (PrintWriter w = new PrintWriter("report/results.csv")) {
            w.println("Graph_ID,Vertices,Edges,Prim_Cost,Prim_Time_ms,Prim_Ops,Kruskal_Cost,Kruskal_Time_ms,Kruskal_Ops");
            for (Map<String, Object> res : results) {
                Map<String, Object> stats = (Map<String, Object>) res.get("input_stats");
                Map<String, Object> prim = (Map<String, Object>) res.get("prim");
                Map<String, Object> kruskal = (Map<String, Object>) res.get("kruskal");
                w.printf("%s,%d,%d,%s,%.2f,%d,%s,%.2f,%d%n",
                        res.get("graph_id"), stats.get("vertices"), stats.get("edges"),
                        prim.get("total_cost") != null ? prim.get("total_cost") : "N/A",
                        prim.get("execution_time_ms") != null ? (Double) prim.get("execution_time_ms") : 0.0,
                        prim.get("operations_count") != null ? ((Number) prim.get("operations_count")).longValue() : 0,
                        kruskal.get("total_cost") != null ? kruskal.get("total_cost") : "N/A",
                        kruskal.get("execution_time_ms") != null ? (Double) kruskal.get("execution_time_ms") : 0.0,
                        kruskal.get("operations_count") != null ? ((Number) kruskal.get("operations_count")).longValue() : 0);
            }
        }
    }

    private static List<Map<String, Object>> processGraphs(JsonObject json, String size) {
        List<Map<String, Object>> results = new ArrayList<>();
        JsonArray graphs = json.getAsJsonArray("graphs");

        for (int i = 0; i < graphs.size(); i++) {
            JsonObject g = graphs.get(i).getAsJsonObject();
            int id = g.get("id").getAsInt();
            Graph graph = Graph.fromJson(g);

            if (!graph.isConnected()) {
                System.out.println("Warning: Graph " + id + " in " + size + " is disconnected");
                continue;
            }

            Map<String, Object> result = new HashMap<>();
            result.put("graph_id", id);
            result.put("input_stats", Map.of("vertices", graph.getVertexCount(), "edges", graph.getEdgeCount()));

            if (vizCount < MAX_VIZ) {
                GraphVisualizer.show("Original – " + size + " – ID " + id, graph.getNodes(), graph.getEdges(), false);
                vizCount++;
            }

            try {
                var prim = PrimMST.findMST(graph);
                if (vizCount <= MAX_VIZ) {
                    GraphVisualizer.show("Prim MST – " + size + " – ID " + id, graph.getNodes(), prim.mstEdges, true);
                    vizCount++;
                }
                result.put("prim", Map.of(
                        "mst_edges", prim.mstEdges.stream().map(Edge::toJsonMap).toList(),
                        "total_cost", prim.totalCost,
                        "operations_count", prim.operations,
                        "execution_time_ms", prim.executionTimeMs
                ));
            } catch (Exception e) {
                result.put("prim", Map.of("error", e.getMessage()));
            }

            try {
                var kruskal = KruskalMST.findMST(graph);
                if (vizCount <= MAX_VIZ) {
                    GraphVisualizer.show("Kruskal MST – " + size + " – ID " + id, graph.getNodes(), kruskal.mstEdges, true);
                    vizCount++;
                }
                result.put("kruskal", Map.of(
                        "mst_edges", kruskal.mstEdges.stream().map(Edge::toJsonMap).toList(),
                        "total_cost", kruskal.totalCost,
                        "operations_count", kruskal.operations,
                        "execution_time_ms", kruskal.executionTimeMs
                ));
            } catch (Exception e) {
                result.put("kruskal", Map.of("error", e.getMessage()));
            }

            results.add(result);
        }
        return results;
    }
}