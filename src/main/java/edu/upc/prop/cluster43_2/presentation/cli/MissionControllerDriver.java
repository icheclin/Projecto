//package edu.upc.prop.cluster43_2.presentation.cli;
//
//import edu.upc.prop.cluster43_2.domain.model.Graph;
//import edu.upc.prop.cluster43_2.domain.model.Mission;
//import edu.upc.prop.cluster43_2.domain.controllers.MissionController;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.*;
//
///**
// * Driver interactivo para probar las operaciones de {@link MissionController} por consola.
// *
// * @author Patricio André Rojas Condori
// */
//public class MissionControllerDriver {
//    private final MissionController missionController;
//    private final Scanner scanner;
//
//    public MissionControllerDriver(
//            MissionController missionController,
//            Scanner scanner
//    ) {
//        this.missionController = missionController;
//        this.scanner = scanner;
//    }
//
//    public static void main(String[] args) {
//        MissionControllerDriver driver = new MissionControllerDriver(new MissionController(), new Scanner(System.in));
//        driver.run();
//    }
//
//    public void run() {
//        while (true) {
//            System.out.println("""
//
//                ===== DRIVER DE MISIONES =====
//                1. Crear una mision manualmente
//                2. Importar misiones desde archivo
//                3. Listar misiones y sus datos
//                4. Listar misiones por estado
//                5. Cadena de prerrequisitos de una mision
//                6. Mostrar Grafo de dependencias
//                7. Listar misiones lanzables
//                0. Salir
//                """);
//
//            try {
//                switch (readInput("Opcion: ")) {
//                    case "1" -> createMission();
//                    case "2" -> importMissions();
//                    case "3" -> getAllMissionsByStatus();
//                    case "4" -> getAllMissionsByStatus();
//                    case "5" -> prerequisiteChain();
//                    case "6" -> showGraph();
//                    case "7" -> listLaunchable();
//                    case "0" -> {
//                        return;
//                    }
//                    default -> System.out.println("Opcion no valida");
//                }
//            } catch (NumberFormatException e) {
//                System.out.println("Has de introducir un numero");
//            } catch (IllegalArgumentException | IllegalStateException e) {
//                System.out.println("Error: " + e.getMessage());
//            } catch (IOException e) {
//                System.out.println("Error con el archivo: " + e.getMessage());
//            } catch (NoSuchElementException e) {
//                System.out.println("Scanner no pudo leer nuevo input");
//                return;
//            }
//        }
//    }
//
//    private void createMission() {
//        String name = readInput("Nombre nueva mision: ");
//
//        double loot = readDouble("Botin: ");
//        double percentage = readDouble("Probabilidad de fracaso [0-100]: ");
//
//        System.out.println("Introduce la cantidad de cada rol, 0 si no se necesita.");
//
//        Map<String, Integer> roles = new LinkedHashMap<>();
//        roles.put("DRIVER", readInteger("Conductores: "));
//        roles.put("GUNNER", readInteger("Asaltantes: "));
//        roles.put("HACKER", readInteger("Hackers: "));
//        roles.put("LOCKPICKER", readInteger("Cerrajeros: "));
//        roles.put("NEGOTIATOR", readInteger("Negociadores: "));
//
//        int count = readInteger("Número de prerrequisitos: ");
//        List<String> prerequisites = new ArrayList<>();
//
//        for (int i = 0; i < count; i++) {
//            prerequisites.add(readInput("Nombre del prerrequisito existente #" + (i + 1) + ": "));
//        }
//
//        missionController.createMission(name, loot, percentage / 100.0, roles, prerequisites);
//        System.out.println("Mision creada");
//    }
//
//    private void importMissions() throws IOException {
//        String filePath = readInput("Nombre del archivo: ");
//        if (filePath.isEmpty()) return;
//
//        List<String> lines = Files.readAllLines(Path.of("data",filePath));
//
//        missionController.importMissions(lines);
//        System.out.println("Importación completada.");
//    }
//
//    private void getAllMissionsByStatus() {
//        List<String> names = missionController.getAllMissionNames();
//
//        if (names.isEmpty()) {
//            System.out.println("No hay misiones");
//            return;
//        }
//
//        for (String name : names) {
//            Map<String, String> info = missionController.getMissionInfo(name);
//            String data= "";
//            for (Map.Entry<String,String> entry : info.entrySet()) {
//                data = data.concat(entry.getKey()).concat(" : ").concat(entry.getValue()).concat("\n");
//            }
//            System.out.println(data);
//        }
//    }
//
//    private void getAllMissionsByStatus() {
//        String status = readInput("Estado (BLOCKED, AVAILABLE, COMPLETED, FAILED): ");
//        printNames("Misiones en estado " + status.toUpperCase(), missionController.getAllMissionsByStatus(status));
//    }
//
//    private void prerequisiteChain() {
//        String name = readInput("Nombre de la mision: ");
//        printNames("Prerrequisitos (directos e indirectos) de " + name, missionController.prerequisiteChain(name));
//    }
//
//    private void showGraph() {
//        Graph<String, Mission> graph = missionController.getGraph();
//        List<String> keys = graph.getKeys();
//
//        if (keys.isEmpty()) {
//            System.out.println("No hay misiones");
//            return;
//        }
//
//        System.out.println("Grafo de dependencias (mision [estado] -> misiones que dependen de ella):");
//        for (String key : keys) {
//            System.out.println("  " + key + " [" + graph.get(key).getStatus() + "] -> "
//                    + missionNames(graph.successors(key)));
//        }
//    }
//
//    private void listLaunchable() {
//        boolean includeFailed = readInput("Incluir misiones fallidas? (s/n): ").equalsIgnoreCase("s");
//        List<Mission> launchable = missionController.getLaunchable(includeFailed);
//
//        if (launchable.isEmpty()) {
//            System.out.println("No hay misiones lanzables");
//            return;
//        }
//
//        System.out.println("Misiones lanzables (" + launchable.size() + "):");
//        for (Mission m : launchable) {
//            System.out.println("  " + m.getName() + " [" + m.getStatus() + "] botin=" + m.getLoot());
//        }
//    }
//
//    private void printNames(String title, List<String> names) {
//        System.out.println(title + " (" + names.size() + "):");
//        if (names.isEmpty()) System.out.println("  (ninguna)");
//        for (String n : names) System.out.println("  " + n);
//    }
//
//    private List<String> missionNames(List<Mission> missions) {
//        List<String> names = new ArrayList<>();
//        for (Mission m : missions) names.add(m.getName());
//        return names;
//    }
//
//    private String readInput(String prompt) {
//        System.out.print(prompt);
//        return scanner.nextLine().strip();
//    }
//
//    private double readDouble(String prompt) {
//        return Double.parseDouble(readInput(prompt));
//    }
//
//    private int readInteger(String prompt) {
//        return Integer.parseInt(readInput(prompt));
//    }
//}
