//package edu.upc.prop.cluster43_2.presentation.cli;
//
//import java.io.File;
//import java.io.FileNotFoundException;
//import java.util.*;
//
//public class Driver {
//    // TODO: AQUI IRIA EL DOMAINCONTROLLER QUE AUN NO EXISTE
//    private final Scanner scanner = new Scanner(System.in);
//
//    // BUCLES DE MENUS
//    public void start() {
//        mainMenu();
//        scanner.close();
//    }
//
//
//    public static void clearScreen() {
//        for (int i = 0; i < 30; i++) {
//            System.out.println();
//        }
//    }
//
//
//
//    private void mainMenu() {
//        while (true) {
//            clearScreen();
//            System.out.println("""
//                    ========= MENU PRINCIPAL =========
//                    1. Importar datos
//                    2. Añadir datos
//                    3. Planificador
//
//                    0. Salir
//                    """);
//
//            switch (readInteger(0, 3)) {
//                case 1 -> importDataMenu();
//                case 2 -> plannerMenu();
//                case 0 -> {return;}
//            }
//        }
//    }
//
//    // Importaciones:
//
//    private void importDataMenu() {
//        while (true) {
//            clearScreen();
//            System.out.println("""
//                    ========= MENU DE IMPORTAR =========
//                    1. Importar misiones
//                    2. Importar secuaces
//
//                    0. Inicio
//                    """);
//            switch (readInteger(0, 2)) {
//                case 1 -> importMissionMenu();
//                case 2 -> importHenchmanMenu();
//                case 0 -> {
//                    return;
//                }
//            }
//        }
//    }
//
//    private void importMissionMenu() {
//        clearScreen();
//        System.out.println("""
//                    ========= IMPORTAR MISIONES =========
//                    Inserte la dirección del archivo de misiones a importar.
//                    Ejemplo: /home/user/Descargas/importarMision.txt
//
//                    Inserte "exit" para volver al inicio.
//                    """);
//
//        while (true) {
//            System.out.print("Introduce Dirección: ");
//            String input = scanner.next();
//
//            if (input.toUpperCase(Locale.ROOT).equals("EXIT")) return;
//
//            try {
//                // readFile puede lanzar una excepción.
//                List<String> missions = readFile(input);
//                // TODO: llamar
//            }
//            catch (FileNotFoundException e) {
//                System.out.println("Archivo no encontrado, inserte otra dirección.");
//                continue;
//            }
//        }
//    }
//
//    private void importHenchmanMenu() {
//        clearScreen();
//        System.out.println("""
//                    ========= IMPORTAR SECUAZ =========
//                    Inserte la dirección del archivo de secuaces a importar.
//                    Ejemplo: /home/user/Descargas/importarMision.txt
//
//                    Inserte "exit" para volver al inicio.
//                    """);
//        while (true) {
//            System.out.print("Introduce Dirección: ");
//            String input = scanner.next();
//
//            if (input.toUpperCase(Locale.ROOT).equals("EXIT")) return;
//
//            try {
//                // readFile puede lanzar una excepción.
//                List<String> henchman = readFile(input);
//                for (String h : henchman) {
//                }
//            }
//            catch (FileNotFoundException e) {
//                System.out.println("Archivo no encontrado o con errores, inserte otra dirección.");
//                continue;
//            }
//        }
//    }
//
//    private void plannerMenu() {
//
//    }
//
//    // LECTURAS
//
//    private List<String> readFile(String file) throws FileNotFoundException {
//        List<String> result = new ArrayList<>();
//        try (Scanner fileScanner = new Scanner(new File(file))) {
//            while (fileScanner.hasNextLine()) {
//                result.add(fileScanner.nextLine());
//            }
//        }
//        return result;
//    }
//
//    /**
//     * Función auxiliar para leer int entre min y max incluidos.
//     * @param min valor mínimo del rango.
//     * @param max valor máximo del rango.
//     * @return devuelve el valor del número entero leído.
//     */
//    private int readInteger(int min, int max) {
//        while (true) {
//            System.out.print("Introduce opcion: ");
//
//            if (!scanner.hasNextInt()) {
//                System.out.println("Introduce valor entre " + String.valueOf(min) + " y " + String.valueOf(max));
//                scanner.next();
//                continue;
//            }
//            int val = scanner.nextInt();
//            if (val < min || val > max) {
//                System.out.println("Valor sale de los limites");
//                continue;
//            }
//            return val;
//        }
//    }
//}