//package edu.upc.prop.cluster43_2.presentation.cli;
//
//import edu.upc.prop.cluster43_2.domain.algorithms.Criterion;
//import edu.upc.prop.cluster43_2.domain.controllers.HeistController;
//import edu.upc.prop.cluster43_2.domain.controllers.HenchmanController;
//import edu.upc.prop.cluster43_2.domain.controllers.MissionController;
//import edu.upc.prop.cluster43_2.domain.model.*;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.*;
//
///**
// * @author Ángel Espinosa Corrales
// *
// * */
//public class HeistControllerDriver {
//    public static void main(String[] args) {
//        Scanner in = new Scanner(System.in);
//        MissionController mc = new MissionController();
//        HenchmanController hc = new HenchmanController();
//        boolean error = true;
//        do{
//            System.out.println("Importar misiones desde archivo");
//            try{
//                List<String> fileLines = importFile(in);
//                if(fileLines!=null){
//                    mc.importMissions(fileLines);
//                }
//                error=false;
//                } catch (Exception e) {
//                System.out.println("Error con el archivo: " + e.getMessage());
//            }
//        }while (error && in.hasNextLine());
//        error = true;
//        do{
//            System.out.println("Importar secuaces desde archivo");
//            try{
//                List<String> fileLines = importFile(in);
//                if(fileLines!=null){
//                    hc.importHenchmen(fileLines);
//                }
//                error=false;
//            } catch (Exception e) {
//                System.out.println("Error con el archivo: " + e.getMessage());
//            }
//        }while (error && in.hasNextLine());
//        HeistController ctrl = new HeistController(mc, hc, new Random(1410));
//
//        int op = -1;
//        do {
//            mostrarMenu();
//            try {
//                op = Integer.parseInt(in.nextLine().trim());
//                switch (op) {
//                    case 1 :{
//                        System.out.println("Indica si quieres incluir misiones fallidas o no: (yes/no)");
//                        System.out.println(ctrl.getLaunchableMissions(readYesNo(in)));
//                        break;
//                    }
//                    case 2 :{
//                        List<String> missions = mc.getAllMissionNames();
//                        List<Henchman> henchmen = hc.getHenchmen();
//                        Role[] roles = Role.values();
//                        System.out.println("Indica el nombre de la mision a asignar:");
//                        for (int i = 0; i < missions.size(); i++) {
//                            System.out.println(i+". "+missions.get(i));
//                        }
//                        int mision = Integer.parseInt(in.nextLine().trim());
//                        System.out.println("Indica el nombre del secuaz a asignar:");
//                        for (int i = 0; i < henchmen.size(); i++) {
//                            System.out.println(i+". "+henchmen.get(i).getName()+" Specialidad: "+henchmen.get(i).getSpecialty().toString());
//                        }
//                        int henchman = Integer.parseInt(in.nextLine().trim());
//                        System.out.println("Indica el nombre del secuaz a asignar:");
//                        for (int i = 0; i < roles.length; i++) {
//                            System.out.println(i+". "+roles[i].toString());
//                        }
//                        int role = Integer.parseInt(in.nextLine().trim());
//
//                        Double d = ctrl.assignManual(missions.get(mision),henchmen.get(henchman).getName(),roles[role].toString());
//                        System.out.println("La probabilidad de exito del intento es: "+d);
//                        break;
//                    }
//                    case 3 :{
//                        List<String> missions = mc.getAllMissionNames();
//                        List<Henchman> henchmen = hc.getHenchmen();
//                        System.out.println("Indica el nombre de la mision a asignar:");
//                        for (int i = 0; i < missions.size(); i++) {
//                            System.out.println(i+". "+missions.get(i));
//                        }
//                        int mision = Integer.parseInt(in.nextLine().trim());
//                        System.out.println("Indica el nombre del secuaz a asignar:");
//                        for (int i = 0; i < henchmen.size(); i++) {
//                            System.out.println(i+". "+henchmen.get(i).getName()+" Specialidad: "+henchmen.get(i).getSpecialty().toString());
//                        }
//                        int henchman = Integer.parseInt(in.nextLine().trim());
//                        ctrl.unassignManual(missions.get(mision),henchmen.get(henchman).getName());
//                        break;
//                    }
//                    case 4 :{
//                        System.out.println("Indica por indice el criterio que quieres elegir");
//                        Criterion[] crits = Criterion.values();
//                        for (int i = 0; i < crits.length; i++) {
//                            System.out.println(i+". "+crits[i].toString());
//                        }
//                        ctrl.setCriterion(Integer.parseInt(in.nextLine().trim()));
//                        break;
//                    }
//                    case 5 :{
//                        System.out.println("Misiones en orden recomendado según criterio");
//                        System.out.print(ctrl.planHeists());
//                        break;
//                    }
//                    case 6 :{
//                        System.out.println("Indica si quieres incluir misiones fallidas o no: (yes/no)");
//                        boolean failed = readYesNo(in);
//                        List<String> missions = new ArrayList<>();
//                        List<String> henchmen = new ArrayList<>();
//                        for (Mission m : mc.getLaunchable(failed)){
//                            missions.add(m.getName());
//                        }
//                        for (Henchman h : hc.getActiveHenchmen()){
//                            henchmen.add(h.getName());
//                        }
//                        for (Attempt a : ctrl.proposeAutomatic(missions, henchmen)) {
//                            System.out.println(a.getMission().getName() +" Prob. Éxito: "+ a.successProbability());
//                            Map<Henchman,Role> ass = a.getAssignments();
//                            for(Henchman h : ass.keySet()){
//                                System.out.println("\t"+ h.getName()+" Rol ejercido: "+ass.get(h).toString());
//                            }
//                            System.out.println();
//                        }
//                        break;
//                    }
//                    case 7 :{
//                        for (String s: ctrl.getPendingTeams()){
//                            System.out.println(s);
//                        }
//                        break;
//                    }
//                    case 8 :{
//                        ctrl.discardPending();
//                        System.out.println("Intentos pendientes y secuaces asignados descartados");
//                        break;
//                    }
//                    case 9 :{
//                        System.out.println("Intentos pendientes lanzados: ");
//                        Round r = ctrl.launchPending();
//                        if(r != null)
//                            System.out.println(r.toString());
//                        break;
//                    }
//                    case 10 :{
//                        System.out.println("Historial de rondas: ");
//                        for (Round r: ctrl.getHistory()){
//                            System.out.println(r.toString());
//                        }
//                        break;
//                    }
//                }
//            } catch (Exception e) {
//                System.out.println("ERROR: " + e.getMessage());
//                if(e instanceof NoSuchElementException){
//                    op = 0;
//                }
//            }
//        } while (op != 0);
//    }
//    private static void mostrarMenu(){
//        System.out.println();
//        System.out.println("Selecciona una opción del menu:");
//        System.out.println("1. Obtener misiones lanzables");
//        System.out.println("2. Asignar secuaz manualmente");
//        System.out.println("3. Desasignar secuaz");
//        System.out.println("4. Elegir criterio");
//        System.out.println("5. Planear golpe");
//        System.out.println("6. Asignar automaticamente");
//        System.out.println("7. Obtener equipos pendientes");
//        System.out.println("8. Descartar intentos pendientes");
//        System.out.println("9. Lanzar intentos pendientes");
//        System.out.println("10. Obtener historial de rondas");
//        System.out.println("0. Salir");
//    }
//    private static List<String> importFile(Scanner in) throws IOException {
//        System.out.println("Nombre del archivo (Dejar vacio si no quieres importar): ");
//        String filePath = in.nextLine().trim();
//        if (filePath.isEmpty()) return null;
//
//        return Files.readAllLines(Path.of("data",filePath));
//    }
//    private static boolean readYesNo(Scanner in) {
//        while (true) {
//            String answer = in.nextLine().trim().toLowerCase();
//            if (!answer.isEmpty()) {
//                char c = answer.charAt(0);
//                if (c == 'y' || c == 's') return true;
//                if (c == 'n') return false;
//            }
//            System.out.println("Responde solo si o no: (yes/no)");
//        }
//    }
//}