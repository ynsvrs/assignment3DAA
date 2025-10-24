package com.example;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MSTTests {
    private Graph testGraph;

    @BeforeEach
    void setUp() {
        String json = """
            {
              "nodes": ["A", "B", "C", "D", "E"],
              "edges": [
                {"from": "A", "to": "B", "weight": 4},
                {"from": "A", "to": "C", "weight": 3},
                {"from": "B", "to": "C", "weight": 2},
                {"from": "B", "to": "D", "weight": 5},
                {"from": "C", "to": "D", "weight": 7},
                {"from": "C", "to": "E", "weight": 8},
                {"from": "D", "to": "E", "weight": 6}
              ]
            }
            """;
        JsonObject graphJson = JsonParser.parseString(json).getAsJsonObject();
        testGraph = Graph.fromJson(graphJson);
    }

    @Test
    void testPrimCorrectness() {
        PrimMST.Result res = PrimMST.findMST(testGraph);
        assertEquals(16, res.totalCost, "Prim MST cost should be 16");
        assertEquals(4, res.mstEdges.size(), "Prim MST should have V-1 edges");
        assertTrue(res.executionTimeMs >= 0, "Execution time should be non-negative");
        assertTrue(res.operations > 0, "Operation count should be positive");
        assertFalse(hasCycle(res.mstEdges, testGraph.getNodes()), "Prim MST should be acyclic");
        assertTrue(isConnected(res.mstEdges, testGraph.getNodes()), "Prim MST should be connected");
    }

    @Test
    void testKruskalCorrectness() {
        KruskalMST.Result res = KruskalMST.findMST(testGraph);
        assertEquals(16, res.totalCost, "Kruskal MST cost should be 16");
        assertEquals(4, res.mstEdges.size(), "Kruskal MST should have V-1 edges");
        assertTrue(res.executionTimeMs >= 0, "Execution time should be non-negative");
        assertTrue(res.operations > 0, "Operation count should be positive");
        assertFalse(hasCycle(res.mstEdges, testGraph.getNodes()), "Kruskal MST should be acyclic");
        assertTrue(isConnected(res.mstEdges, testGraph.getNodes()), "Kruskal MST should be connected");
    }

    @Test
    void testPrimKruskalSameCost() {
        PrimMST.Result primRes = PrimMST.findMST(testGraph);
        KruskalMST.Result krusRes = KruskalMST.findMST(testGraph);
        assertEquals(primRes.totalCost, krusRes.totalCost, "Prim and Kruskal should have same MST cost");
    }

    @Test
    void testPerformanceConsistency() {
        PrimMST.Result res1 = PrimMST.findMST(testGraph);
        PrimMST.Result res2 = PrimMST.findMST(testGraph);
        assertEquals(res1.totalCost, res2.totalCost, "Prim should be consistent in cost");
        assertEquals(res1.mstEdges.size(), res2.mstEdges.size(), "Prim should be consistent in edge count");

        KruskalMST.Result res3 = KruskalMST.findMST(testGraph);
        KruskalMST.Result res4 = KruskalMST.findMST(testGraph);
        assertEquals(res3.totalCost, res4.totalCost, "Kruskal should be consistent in cost");
        assertEquals(res3.mstEdges.size(), res4.mstEdges.size(), "Kruskal should be consistent in edge count");
    }
    @Test
    void testDisconnectedGraph() {
        String disconnectedJson = """
        {
          "nodes": ["A", "B", "C"],
          "edges": [
            {"from": "A", "to": "B", "weight": 1}
          ]
        }
        """;
        JsonObject json = JsonParser.parseString(disconnectedJson).getAsJsonObject();
        Graph disconnectedGraph = Graph.fromJson(json);

        assertThrows(IllegalArgumentException.class, () -> PrimMST.findMST(disconnectedGraph),
                "Prim should throw on disconnected graph");
        assertThrows(IllegalArgumentException.class, () -> KruskalMST.findMST(disconnectedGraph),
                "Kruskal should throw on disconnected graph");
    }

    private boolean hasCycle(List<Edge> edges, Set<String> nodes) {
        UnionFind uf = new UnionFind(nodes);
        for (Edge e : edges) {
            if (!uf.union(e.getFrom(), e.getTo())) {
                return true;
            }
        }
        return false;
    }

    private boolean isConnected(List<Edge> edges, Set<String> nodes) {
        Map<String, List<String>> adj = new HashMap<>();
        for (String node : nodes) adj.put(node, new ArrayList<>());
        for (Edge e : edges) {
            adj.get(e.getFrom()).add(e.getTo());
            adj.get(e.getTo()).add(e.getFrom());
        }
        Set<String> visited = new HashSet<>();
        dfs(nodes.iterator().next(), adj, visited);
        return visited.size() == nodes.size();
    }

    private void dfs(String node, Map<String, List<String>> adj, Set<String> visited) {
        visited.add(node);
        for (String neighbor : adj.getOrDefault(node, List.of())) {
            if (!visited.contains(neighbor)) {
                dfs(neighbor, adj, visited);
            }
        }
    }
}
