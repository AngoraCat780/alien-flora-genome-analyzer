# Alien Flora Genome Analyzer: Graph-Based Evolution and Adaptation

This project implements graph theory algorithms to analyze the evolutionary connections and adaptation factors of alien flora genomes. The system parses hierarchical XML data to construct a network of genomes and evaluates their structural relationships.

## Core Modules

### 1. Genome Clustering (Union-Find)
* **Objective:** Identify distinct clusters of genomes that share an evolutionary lineage.
* **Implementation:** Utilizes the Disjoint-Set (Union-Find) data structure to group connected genomes and determine the minimum evolution factor within each identified isolated cluster.

### 2. Adaptation Evaluation (Dijkstra's Algorithm)
* **Objective:** Calculate the optimal (shortest) adaptation path between any two genomes within the same evolutionary cluster.
* **Implementation:** Applies Dijkstra's shortest path algorithm over the constructed graph, where genomes act as nodes and adaptation factors act as weighted edges.

## Technical Specifications
* **Language:** Java (OpenJDK 11 / 17 compatible)
* **Core Paradigms:** Graph Theory, Disjoint-Set (Union-Find), Dijkstra's Algorithm, XML DOM Parsing
* **Execution Environment:** Command-Line Interface (CLI)

## Compilation and Execution

Navigate to the root directory and compile the source code:

```bash
javac src/*.java
```

Execute the system by providing the XML data file as an argument:

```bash
java -cp src Main data/AlienFlora.xml
```