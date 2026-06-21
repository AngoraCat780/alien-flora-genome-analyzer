import java.util.*;

public class GenomeCluster {
    public Map<String, Genome> genomeMap = new HashMap<>();
    private Map<String, String> parent = new HashMap<>();  // Union-Find parent map

    public void addGenome(Genome genome) {
        genomeMap.put(genome.id, genome);
        parent.putIfAbsent(genome.id, genome.id);
    }

    public String find(String id) {
        String parentGenome = parent.get(id);
        if (parentGenome == null) {
            parent.put(id, id);
            return id;
        }
        if (!parentGenome.equals(id)) {
            parent.put(id, find(parentGenome));
        }
        return parent.get(id);
    }

    public void union(String id1, String id2) {
        String root1 = find(id1);
        String root2 = find(id2);
        if (!root1.equals(root2)) {
            parent.put(root1, root2);
        }
    }

    public boolean inSameCluster(String id1, String id2) {
        return find(id1).equals(find(id2));
    }

    // 🔥 FIXED: Returns the genome with the minimum evolution factor for a specific cluster
    public Genome getMinEvolutionGenome(String idInCluster) {
        String root = find(idInCluster);
        Genome minGenome = null;
        int minEvolutionFactor = Integer.MAX_VALUE;

        for (Genome genome : genomeMap.values()) {
            if (find(genome.id).equals(root)) {  // Only check genomes in the same cluster
                if (genome.evolutionFactor < minEvolutionFactor) {
                    minEvolutionFactor = genome.evolutionFactor;
                    minGenome = genome;
                }
            }
        }
        return minGenome;
    }

    // 🔥 FIXED: Implements Dijkstra's algorithm using adaptationFactor
    public int dijkstra(String startId, String endId) {
        PriorityQueue<Pair> pq = new PriorityQueue<>(Comparator.comparingInt(p -> p.distance));
        Map<String, Integer> distances = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String genomeId : genomeMap.keySet()) {
            distances.put(genomeId, Integer.MAX_VALUE);
        }
        distances.put(startId, 0);
        pq.add(new Pair(startId, 0));

        while (!pq.isEmpty()) {
            Pair current = pq.poll();
            String currentId = current.id;

            if (visited.contains(currentId)) continue;
            visited.add(currentId);

            if (currentId.equals(endId)) {
                return distances.get(endId);
            }

            Genome currentGenome = genomeMap.get(currentId);
            for (Genome.Link link : currentGenome.links) {
                String neighborId = link.target;
                int newDist = distances.get(currentId) + link.adaptationFactor;
                if (newDist < distances.get(neighborId)) {
                    distances.put(neighborId, newDist);
                    pq.add(new Pair(neighborId, newDist));
                }
            }
        }
        return -1; // No path found
    }

    // Helper class for Dijkstra
    private static class Pair {
        String id;
        int distance;

        Pair(String id, int distance) {
            this.id = id;
            this.distance = distance;
        }
    }
}
