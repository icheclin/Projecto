//package edu.upc.prop.cluster43_2.presentation.cli;
//
//import edu.upc.prop.cluster43_2.domain.model.Henchman;
//import edu.upc.prop.cluster43_2.domain.model.Role;
//import edu.upc.prop.cluster43_2.domain.controllers.HenchmanController;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.List;
//import java.util.Scanner;
//
///**
// * Driver interactivo para probar las operaciones de {@link HenchmanController} por consola.
// *
// * @author Marc Guardi Porras
// */
//public class HenchmanControllerDriver {
//    // Roles válidos en castellano, para mostrarlos al pedir un rol
//    private static final String ROLES = "(CONDUCTOR, ASALTO, HACKER, CERRAJERO, NEGOCIADOR)";
//
//    // Controlador que se prueba
//    private final HenchmanController henchmanController;
//
//    // Lector de la entrada estándar, compartido con quien crea el driver
//    private final Scanner scanner;
//
//    // Indica si se ha llegado al final de la entrada
//    private boolean endOfInput = false;
//
//    /**
//     * Crea un driver sobre un controlador y un lector de entrada.
//     *
//     * @param henchmanController controlador de secuaces que se prueba
//     * @param scanner lector de la entrada; el driver no lo cierra
//     */
//    public HenchmanControllerDriver(HenchmanController henchmanController, Scanner scanner) {
//        this.henchmanController = henchmanController;
//        this.scanner = scanner;
//    }
//
//    /**
//     * Ejecuta el driver de forma independiente.
//     *
//     * @param args no se usan
//     */
//    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        HenchmanControllerDriver driver = new HenchmanControllerDriver(new HenchmanController(), scanner);
//        driver.run();
//        scanner.close();
//    }
//
//    /**
//     * Muestra el menú y ejecuta las opciones elegidas hasta que se sale o se acaba la entrada.
//     */
//    public void run() {
//        while (!endOfInput) {
//            System.out.println("""
//
//                    DRIVER DEL CONTROLADOR DE SECUACES
//
//                    1. Contratar secuaz
//                    2. Liquidar secuaz
//                    3. Importar secuaces
//
//                    4. Listar secuaces
//                    5. Mostrar datos de secuaces
//                    6. Mostrar datos de secuaces activos
//                    7. Mostrar datos de secuaces activos por rol
//
//                    8. Mostrar datos de un secuaz
//                    9. Mostrar saldo de un secuaz
//
//                    0. Salir
//                    """);
//
//            String option = readInput("Selecciona una opcion: ");
//            if (option == null) {
//                continue;
//            }
//            switch (option) {
//                case "1" -> hireHenchman();
//                case "2" -> liquidateHenchman();
//                case "3" -> importHenchmen();
//                case "4" -> listHenchmen();
//                case "5" -> showHenchmenData();
//                case "6" -> showActiveHenchmenData();
//                case "7" -> showActiveHenchmenDataByRole();
//                case "8" -> showHenchmanData();
//                case "9" -> showHenchmanBalance();
//                case "0" -> {
//                    return;
//                }
//                default -> System.out.println("Opcion no valida.");
//            }
//        }
//    }
//
//    // Pide los datos de un secuaz y lo contrata
//    private void hireHenchman() {
//        String name = readInput("Nombre del secuaz (vacio para volver): ");
//        if (name == null) {
//            return;
//        }
//        String role = readInput("Rol " + ROLES + ": ");
//        String age = readInput("Edad (opcional): ");
//        String phone = readInput("Telefono (opcional): ");
//        try {
//            henchmanController.hireHenchman(name, role, age == null ? null : Integer.valueOf(age), phone);
//            System.out.println("Secuaz contratado.");
//        }
//        catch (NumberFormatException e) {
//            System.out.println("Error: La edad debe ser un numero entero.");
//        }
//        catch (IllegalArgumentException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//
//    // Pide un nombre y liquida a ese secuaz
//    private void liquidateHenchman() {
//        String name = readInput("Nombre del secuaz (vacio para volver): ");
//        if (name == null) {
//            return;
//        }
//        try {
//            henchmanController.liquidateHenchman(name);
//            System.out.println("Secuaz liquidado.");
//        }
//        catch (IllegalArgumentException | IllegalStateException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//
//    // Pide la ruta de un fichero e importa los secuaces que contiene
//    private void importHenchmen() {
//        String filePath = readInput("Ruta del fichero (vacio para volver): ");
//        if (filePath == null) {
//            return;
//        }
//        try {
//            List<String> lines = Files.readAllLines(Path.of("data", filePath));
//            henchmanController.importHenchmen(lines);
//            System.out.println("Secuaces importados.");
//        }
//        catch (IOException e) {
//            System.out.println("Error: No se ha podido leer el fichero " + filePath + ".");
//        }
//        catch (IllegalArgumentException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//
//    // Muestra los nombres de todos los secuaces
//    private void listHenchmen() {
//        List<Henchman> henchmen = henchmanController.getHenchmen();
//        if (henchmen.isEmpty()) {
//            System.out.println("No hay secuaces.");
//            return;
//        }
//        for (Henchman henchman : henchmen) {
//            System.out.println(henchman.getName());
//        }
//    }
//
//    // Muestra los datos de todos los secuaces, liquidados incluidos
//    private void showHenchmenData() {
//        printHenchmenData(henchmanController.getHenchmen());
//    }
//
//    // Muestra los datos de los secuaces activos
//    private void showActiveHenchmenData() {
//        printHenchmenData(henchmanController.getActiveHenchmen());
//    }
//
//    // Pide un rol y muestra los datos de los secuaces activos con ese rol
//    private void showActiveHenchmenDataByRole() {
//        String role = readInput("Rol " + ROLES + " (vacio para volver): ");
//        if (role == null) {
//            return;
//        }
//        try {
//            printHenchmenData(henchmanController.getActiveHenchmen(Role.parse(role)));
//        }
//        catch (IllegalArgumentException e) {
//            System.out.println("Error: El rol " + role + " no existe.");
//        }
//    }
//
//    // Pide un nombre y muestra los datos de ese secuaz
//    private void showHenchmanData() {
//        String name = readInput("Nombre del secuaz (vacio para volver): ");
//        if (name == null) {
//            return;
//        }
//        try {
//            printHenchmanData(henchmanController.getHenchman(name));
//        }
//        catch (IllegalArgumentException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//
//    // Pide un nombre y muestra el saldo de ese secuaz
//    private void showHenchmanBalance() {
//        String name = readInput("Nombre del secuaz (vacio para volver): ");
//        if (name == null) {
//            return;
//        }
//        try {
//            double balance = henchmanController.accountBalance(name);
//            System.out.println("Saldo de " + name + ": " + String.format("%.2f", balance));
//        }
//        catch (IllegalArgumentException e) {
//            System.out.println("Error: " + e.getMessage());
//        }
//    }
//
//    // Muestra el mensaje y lee una línea; devuelve null si está vacía o no queda entrada
//    private String readInput(String prompt) {
//        System.out.print(prompt);
//        if (!scanner.hasNextLine()) {
//            System.out.println();
//            endOfInput = true;
//            return null;
//        }
//        String input = scanner.nextLine().strip();
//        return input.isEmpty() ? null : input;
//    }
//
//    // Muestra los datos de un secuaz en una línea
//    private void printHenchmanData(Henchman henchman) {
//        String data = henchman.getName()
//                + " | " + roleName(henchman.getSpecialty())
//                + " | edad: " + valueOrDash(henchman.getAge())
//                + " | telf: " + valueOrDash(henchman.getPhone())
//                + " | saldo: " + String.format("%.2f", henchman.getBalance());
//        if (henchman.isLiquidated()) {
//            data += " | LIQUIDADO";
//        }
//        System.out.println(data);
//    }
//
//    // Muestra los datos de cada secuaz de la lista, o un aviso si está vacía
//    private void printHenchmenData(List<Henchman> henchmen) {
//        if (henchmen.isEmpty()) {
//            System.out.println("No hay secuaces.");
//            return;
//        }
//        for (Henchman henchman : henchmen) {
//            printHenchmanData(henchman);
//        }
//    }
//
//    // Devuelve el nombre en castellano de un rol
//    private static String roleName(Role role) {
//        return switch (role) {
//            case DRIVER -> "CONDUCTOR";
//            case GUNNER -> "ASALTO";
//            case HACKER -> "HACKER";
//            case LOCKPICKER -> "CERRAJERO";
//            case NEGOTIATOR -> "NEGOCIADOR";
//        };
//    }
//
//    // Devuelve el valor como texto, o "-" si es null
//    private static String valueOrDash(Object value) {
//        return value == null ? "-" : value.toString();
//    }
//}