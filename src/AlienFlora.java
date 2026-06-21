import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.util.*;

public class AlienFlora {
    private File xmlFile;
    private GenomeCluster cluster;  // Declare GenomeCluster instance (field)
    private Map<String, Genome> genomeMap; // Added

    // Constructor to initialize the file and cluster
    public AlienFlora(File xmlFile) {
        this.xmlFile = xmlFile;
        this.cluster = new GenomeCluster();  // Initialize GenomeCluster
        this.genomeMap = new HashMap<>(); //  Added
    }

    public void readGenomes() {
        try {
            // Parse XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFile);
            document.getDocumentElement().normalize();

            // We now use the class-level genomeMap

            NodeList genomeList = document.getElementsByTagName("genome");

            // First pass: Create all genome nodes
            for (int i = 0; i < genomeList.getLength(); i++) {
                Node genomeNode = genomeList.item(i);
                if (genomeNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element genomeElement = (Element) genomeNode;

                    String id = genomeElement.getElementsByTagName("id").item(0).getTextContent();
                    int evolutionFactor = Integer.parseInt(genomeElement.getElementsByTagName("evolutionFactor").item(0).getTextContent());

                    Genome genome = new Genome(id, evolutionFactor);
                    genomeMap.put(id, genome);
                    cluster.addGenome(genome);
                }
            }

            // Second pass: Process links (very important!)
            for (int i = 0; i < genomeList.getLength(); i++) {
                Node genomeNode = genomeList.item(i);
                if (genomeNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element genomeElement = (Element) genomeNode;

                    String id = genomeElement.getElementsByTagName("id").item(0).getTextContent();
                    Genome genome = genomeMap.get(id);

                    NodeList linkList = genomeElement.getElementsByTagName("link");
                    for (int j = 0; j < linkList.getLength(); j++) {
                        Element linkElement = (Element) linkList.item(j);

                        String targetId = linkElement.getElementsByTagName("target").item(0).getTextContent();
                        int adaptationFactor = Integer.parseInt(linkElement.getElementsByTagName("adaptationFactor").item(0).getTextContent());

                        genome.addLink(targetId, adaptationFactor);   //  Important: Add link for Dijkstra

                        // 🔥 Make the graph undirected by also adding reverse link
                        if (genomeMap.containsKey(targetId)) {
                            genome.addLink(targetId, adaptationFactor);

                            Genome targetGenome = genomeMap.get(targetId);
                            if (targetGenome != null) {
                                targetGenome.addLink(id, adaptationFactor);
                            }

                            cluster.union(id, targetId);
                        }

                    }
                }
            }

            // Group genomes by their clusters (connected components)
            System.out.println("##Start Reading Flora Genomes##");
            Map<String, List<String>> clusterMap = new LinkedHashMap<>();

            for (Genome genome : genomeMap.values()) {
                String root = cluster.find(genome.id);
                clusterMap.putIfAbsent(root, new ArrayList<>());
                clusterMap.get(root).add(genome.id);
            }

            System.out.println("Number of Genome Clusters: " + clusterMap.size());
            System.out.print("For the Genomes: [");
            int clusterCounter = 0;
            for (List<String> clusterGenomes : clusterMap.values()) {
                clusterCounter++;
                System.out.print(clusterGenomes);
                if (clusterCounter < clusterMap.size()) {
                    System.out.print(", ");
                }
            }
            System.out.println("]\n##Reading Flora Genomes Completed##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void evaluateEvolutions() {
        try {
            // Parse and process possibleEvolutionPairs
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFile);
            document.getDocumentElement().normalize();

            // 🔥 Corrected: Parse ONLY possibleEvolutionPairs
            NodeList possibleEvolutionPairsList = document.getElementsByTagName("possibleEvolutionPairs");
            List<String[]> evolutionPairs = new ArrayList<>();

            if (possibleEvolutionPairsList.getLength() > 0) {
                Node possibleEvolutionPairsNode = possibleEvolutionPairsList.item(0);
                NodeList evolutionPairsList = ((Element) possibleEvolutionPairsNode).getElementsByTagName("pair");

                for (int i = 0; i < evolutionPairsList.getLength(); i++) {
                    Node pairNode = evolutionPairsList.item(i);
                    if (pairNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element pairElement = (Element) pairNode;
                        String firstId = pairElement.getElementsByTagName("firstId").item(0).getTextContent();
                        String secondId = pairElement.getElementsByTagName("secondId").item(0).getTextContent();
                        evolutionPairs.add(new String[]{firstId, secondId});
                    }
                }
            }

            if (evolutionPairs.isEmpty()) {
                System.out.println("No evolution pairs found in the XML.");
                return;
            }

            System.out.println("##Start Evaluating Possible Evolutions##");
            List<Double> evolutionFactors = new ArrayList<>();
            int certifiedEvolutions = 0;

            for (String[] pair : evolutionPairs) {
                String firstId = pair[0];
                String secondId = pair[1];

                Genome firstGenome = getGenomeById(firstId);
                Genome secondGenome = getGenomeById(secondId);

                if (firstGenome == null || secondGenome == null) {
                    continue;
                }

                if (cluster.inSameCluster(firstId, secondId)) {
                    evolutionFactors.add(-1.0);
                } else {
                    Genome minGenomeFirst = cluster.getMinEvolutionGenome(firstId);
                    Genome minGenomeSecond = cluster.getMinEvolutionGenome(secondId);

                    if (minGenomeFirst != null && minGenomeSecond != null) {
                        double minEvolutionFactorFirst = minGenomeFirst.evolutionFactor;
                        double minEvolutionFactorSecond = minGenomeSecond.evolutionFactor;
                        double evolutionFactor = (minEvolutionFactorFirst + minEvolutionFactorSecond) / 2.0;
                        evolutionFactors.add(evolutionFactor);
                        certifiedEvolutions++;
                    }
                }
            }

            System.out.println("Number of Possible Evolutions: " + evolutionFactors.size());
            System.out.println("Number of Certified Evolution: " + certifiedEvolutions);
            System.out.print("Evolution Factor for Each Evolution Pair: ");
            System.out.println(evolutionFactors);
            System.out.println("##Evaluated Possible Evolutions##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void evaluateAdaptations() {
        try {
            // Parse XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFile);
            document.getDocumentElement().normalize();

            // 🔥 Parse ONLY possibleAdaptationPairs
            NodeList possibleAdaptationPairsList = document.getElementsByTagName("possibleAdaptationPairs");
            List<String[]> adaptationPairs = new ArrayList<>();

            if (possibleAdaptationPairsList.getLength() > 0) {
                Node possibleAdaptationPairsNode = possibleAdaptationPairsList.item(0);
                NodeList adaptationPairsList = ((Element) possibleAdaptationPairsNode).getElementsByTagName("pair");

                for (int i = 0; i < adaptationPairsList.getLength(); i++) {
                    Node pairNode = adaptationPairsList.item(i);
                    if (pairNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element pairElement = (Element) pairNode;
                        String firstId = pairElement.getElementsByTagName("firstId").item(0).getTextContent();
                        String secondId = pairElement.getElementsByTagName("secondId").item(0).getTextContent();
                        adaptationPairs.add(new String[]{firstId, secondId});
                    }
                }
            }

            if (adaptationPairs.isEmpty()) {
                System.out.println("No adaptation pairs found in the XML.");
                return;
            }

            System.out.println("##Start Evaluating Possible Adaptations##");
            List<Integer> adaptationFactors = new ArrayList<>();
            int certifiedAdaptations = 0;

            for (String[] pair : adaptationPairs) {
                String firstId = pair[0];
                String secondId = pair[1];

                Genome firstGenome = getGenomeById(firstId);
                Genome secondGenome = getGenomeById(secondId);

                if (firstGenome == null || secondGenome == null) {
                    continue;
                }

                if (!cluster.inSameCluster(firstId, secondId)) {
                    adaptationFactors.add(-1);
                } else {
                    int shortestPath = cluster.dijkstra(firstId, secondId);
                    if (shortestPath != -1) {
                        adaptationFactors.add(shortestPath);
                        certifiedAdaptations++;
                    } else {
                        adaptationFactors.add(-1);
                    }
                }
            }

            System.out.println("Number of Possible Adaptations: " + adaptationFactors.size());
            System.out.println("Number of Certified Adaptations: " + certifiedAdaptations);
            System.out.print("Adaptation Factor for Each Adaptation Pair: ");
            System.out.println(adaptationFactors);
            System.out.print("##Evaluated Possible Adaptations##");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Genome getGenomeById(String id) {
        return genomeMap.get(id);
    }

}
