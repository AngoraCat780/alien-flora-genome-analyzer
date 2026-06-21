import java.io.File;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Please provide the XML file as an argument.");
            return;
        }

        // Get the file name from the first argument
        String fileName = args[0];
        File xmlFile = new File(fileName);

        if (!xmlFile.exists() || !xmlFile.isFile()) {
            System.out.println("The provided file does not exist or is not a valid file.");
            return;
        }

        // Create an instance of AlienFlora
        AlienFlora alienFlora = new AlienFlora(xmlFile);

        // Run readGenomes to parse genomes and create clusters
        alienFlora.readGenomes();

        // Run evaluateEvolutions to evaluate and print evolution factors
        alienFlora.evaluateEvolutions();

        // Run evaluateAdaptations to evaluate and print adaptation factors
        alienFlora.evaluateAdaptations();
    }
}
