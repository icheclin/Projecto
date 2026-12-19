package edu.upc.prop.cluster43_2.domain.controllers;

import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.DomainException;
import edu.upc.prop.cluster43_2.domain.exceptions.FileFormatException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.domain.model.*;

import java.util.*;

/**
 * Controlador de Misiones, todas las misiones y sus relaciones se acceden desde un grafo
 * DAG.
 *
 * @author Patricio André Rojas Condori
 */
public class MissionController {
    /**
     * Grafo con todas las misiones, la clave es el nombre y las aristas van de prerrequisito a mision.
     */
    private final Graph<String,Mission> graph = new Graph<>();

    /**
     * Metodo para crear una mision e introducirla dentro del sistema y con sus relaciones.
     * La mision queda AVAILABLE si todos sus prerrequisitos estan COMPLETED, y BLOCKED en caso contrario.
     *
     * @param name nombre de la mision
     * @param loot botin asociado a la mision
     * @param failureProb probabilidad de fallo de la mision, dentro del rango [0.0, 1.0]
     * @param requiredRoles equipo necesario para ejecutar el golpe: nombre del rol (en ingles o castellano)
     *                      y cantidad, como minimo se necesita un conductor
     * @param prereqs nombres de las misiones que seran prerequisitos de la nueva
     *
     * @throws AlreadyExistsException si ya existe una mision con ese nombre
     * @throws InvalidDataException si algun dato de la mision o de sus prerrequisitos no es valido,
     * si algun rol esta repetido o tiene cantidad null, o si name, requiredRoles o prereqs son null
     * @throws NotFoundException si algun prerrequisito no existe
     */
    public void createMission(
            String name,
            double loot,
            double failureProb,
            Map<String, Integer> requiredRoles,
            List<String> prereqs
    ) {
        insertMission(name, loot, failureProb, requiredRoles, prereqs);
        this.updateImpact(name);
    }

    /**
     * Restaura una mision guardada (ya deberia tener impacto materializado).

     * @param name nombre de la mision
     * @param loot botin asociado a la mision
     * @param failureProb probabilidad de fallo de la mision, dentro del rango [0.0, 1.0]
     * @param requiredRoles equipo necesario
     * @param prereqs nombres de las misiones que seran prerequisitos de la nueva
     * @param impact impacto guardado
     *
     * @throws AlreadyExistsException si ya existe una mision con ese nombre
     * @throws InvalidDataException si algun dato de la mision o de sus prerrequisitos no es valido
     * @throws NotFoundException si algun prerrequisito no existe
     */
    public void restoreMission(
            String name,
            double loot,
            double failureProb,
            Map<String, Integer> requiredRoles,
            List<String> prereqs,
            double impact
    ) {
        Mission mission = this.insertMission(name, loot, failureProb, requiredRoles, prereqs);
        mission.setImpact(impact);
    }

    // Valida los datos e inserta la mision en el grafo con sus prerrequisitos, sin calcular el impacto
    private Mission insertMission(
            String name,
            double loot,
            double failureProb,
            Map<String, Integer> requiredRoles,
            List<String> prereqs
    ) {
        if (name == null) throw new InvalidDataException("Mission name can't be null");
        if (requiredRoles == null) throw new InvalidDataException("requiredRoles can't be null");
        if (prereqs == null) throw new InvalidDataException("prereqs can't be null");

        if (graph.contains(name)) {
            throw new AlreadyExistsException("A mission with this name already exists: " + name);
        }

        EnumMap<Role, Integer> roles = new EnumMap<>(Role.class);

        for (Map.Entry<String, Integer> entry : requiredRoles.entrySet()) {
            String roleName = entry.getKey();
            Integer count = entry.getValue();
            if (roleName == null) throw new InvalidDataException("Role name can't be null");
            if (count == null) throw new InvalidDataException("Amount for role " + roleName + " can't be null");

            Role role = Role.parse(roleName);
            if (roles.putIfAbsent(role, count) != null) {
                throw new InvalidDataException("Repeated role: " + roleName);
            }

        }

        // revisamos que todos los prereqs sean validos, tambien guardamos si todos estan completados
        Set<String> seenPrereqs = new HashSet<>();
        ArrayList<Mission> prerequisites = new ArrayList<>();
        boolean allCompleted = true;

        for (String prereqName : prereqs) {
            if (prereqName == null || prereqName.isBlank()) {
                throw new InvalidDataException("Prerequisite name can't be empty");
            }

            if (!seenPrereqs.add(prereqName)) {
                throw new InvalidDataException("Repeated prerequisite: " + prereqName);
            }

            if (prereqName.equals(name)) {
                throw new InvalidDataException("A mission cannot require itself");
            }

            if (!graph.contains(prereqName)) {
                throw new NotFoundException("Prerequisite does not exist: " + prereqName);
            }
            Mission prerequisite = graph.get(prereqName);

            prerequisites.add(prerequisite);
            if (prerequisite.getStatus() != MissionStatus.COMPLETED) {
                allCompleted = false;
            }
        }

        MissionStatus initialStatus = allCompleted ? MissionStatus.AVAILABLE : MissionStatus.BLOCKED;

        Mission mission = new Mission(
                name,
                loot,
                failureProb,
                roles,
                initialStatus
        );

        graph.addNode(mission.getName(),mission);
        for (Mission prerequisite : prerequisites) graph.addEdge(prerequisite.getName(), mission.getName());
        return mission;
    }


    /**
     * Funcion para dada unas misiones representados por String las importa en cualquiera orden siguiendo
     * formato de primera entrega.
     * Las misiones importadas se tratan como un bloque independiente: todas las dependencias deben
     * pertenecer al mismo archivo y depender de una mision que ya estaba en el sistema se considera un error.
     * Si se implementa el opcional de dependencias con misiones ya existentes, esta operacion tendra una
     * segunda version que las permita.
     * Cualquier informacion extra despues de las dependencias de una linea valida es ignorada.
     * Las lineas en blanco se ignoran. Si algo falla no se inserta ninguna mision.
     *
     * @param lines lista de lineas con misiones. Formato ejemplo : Robo_Licoreria 20000 [Conductor 1 Asalto 2] 10 []
     * @throws FileFormatException si alguna linea es erronea, incluido un nombre repetido o que ya existe
     * en el sistema, el mensaje indica el numero de linea
     * @throws NotFoundException si una mision depende de otra que no esta en el fichero
     * @throws InvalidStateException si las dependencias forman un ciclo
     * @throws InvalidDataException si lines es null
     *
     * @throws DomainException si falla la insercion en el grafo no se inserta ninguna mision
     */
    public void importMissions(List<String> lines) {
        if (lines == null) throw new InvalidDataException("Import lines can't be null");

        Map<String, Mission> missions = new HashMap<>();
        Map<String, List<String>> prerequisites = new HashMap<>();

        // Leer y validar los datos antes de intentar modificar el grafo
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line != null && line.isBlank()) continue;

            try {
                if (line == null) throw new InvalidDataException("Line is null");
                // quitamos elementos vacios
                List<String> values = Arrays.stream(line.replace("[", " [ ").replace("]", " ] ").split(" "))
                        .filter(value -> !value.isBlank()).toList();

                String name = values.get(0);
                double loot = Double.parseDouble(values.get(1));

                if (missions.containsKey(name) || graph.contains(name)) {
                    throw new AlreadyExistsException("Repeated mission name: " + name);
                }
                if (!values.get(2).equals("[")) {
                    throw new InvalidDataException("Missing '[' while reading team");
                }

                int index = 3;
                Map<Role, Integer> roles = new HashMap<>();
                while (!values.get(index).equals("]")) {
                    // hay que hacer esta traduccion para pasar valores del input a nuestros enums
                    String roleText = values.get(index).toUpperCase(Locale.ROOT);
                    Role role = Role.parse(roleText);

                    int count = Integer.parseInt(values.get(index + 1));

                    if (roles.putIfAbsent(role, count) != null) {
                        throw new InvalidDataException("Role appears twice: " + roleText);
                    }

                    // esperamos leer  Role Amount Role Amount.. -> saltar de dos en dos index
                    index += 2;
                }

                index++;
                double percentage = Double.parseDouble(values.get(index));

                if (percentage < 0 || percentage > 100) {
                    throw new InvalidDataException("k% must be between 0 and 100, it is: "+percentage);
                }

                index++;
                if (!values.get(index).equals("[")) {
                    throw new InvalidDataException("Missing '[' while reading current mission dependencies");
                }

                index++;

                List<String> dependencies = new ArrayList<>();
                Set<String> seen = new HashSet<>();
                while (!values.get(index).equals("]")) {
                    String prerequisite = values.get(index);

                    if (prerequisite.equals(name)) {
                        throw new InvalidDataException("Mission has itself as a dependency");
                    }
                    if (!seen.add(prerequisite)) {
                        throw new InvalidDataException("Repeated dependency inside " + name + ": " + prerequisite);
                    }

                    dependencies.add(prerequisite);
                    index++;
                }

                // !!! si viene mas basura en la linea despues de las dependencias la estamos ignorando

                // las misiones al ser nuevas pueden estar blocked o available
                // empezamos blocked por default y si eso mas tarde se desbloquearan
                missions.put(name, new Mission(name, loot, percentage / 100.0, roles, MissionStatus.BLOCKED));

                prerequisites.put(name, dependencies);

            } catch (IndexOutOfBoundsException e) {
                throw new FileFormatException(i + 1, "Index error", e);
            } catch (NumberFormatException | DomainException e) {
                throw new FileFormatException(i + 1, e.getMessage(), e);
            }
        }

        // por cada mission cuantos prereq quedan por insertar
        Map<String, Integer> remaining = new HashMap<>();
        // por cada mission con cuales actua como prereq
        Map<String, List<String>> dependents = new HashMap<>();
        // missions que ya puedo empezar a insertar
        ArrayDeque<String> ready = new ArrayDeque<>();
        for (String name : missions.keySet()) {
            List<String> dependencies = prerequisites.get(name);
            remaining.put(name, dependencies.size());

            for (String prerequisite : dependencies) {
                if (!missions.containsKey(prerequisite)) {
                    throw new NotFoundException("Mission " + name + " depends on " + prerequisite + " which should be declared on the input file.");
                }

                // guardamos esto para saber que al insertar una mision cuales
                // dependian de esta para ser las siguientes en ser insertadas
                if (!dependents.containsKey(prerequisite)) dependents.put(prerequisite, new ArrayList<>());
                dependents.get(prerequisite).add(name);
            }

            // estas nos tienen dependencias por lo que se pueden empezar a poner en order
            if (dependencies.isEmpty()) ready.addLast(name);
        }

        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String name = ready.removeFirst();
            order.add(name);
            // despues de marcar una mission como ready vemos si ahora dejaria otra mision ready para crear
            for (String dependent : dependents.getOrDefault(name, List.of())) {
                int count = remaining.get(dependent) - 1;
                remaining.put(dependent, count);
                if (count == 0) ready.addLast(dependent);
            }
        }

        if (order.size() != missions.size()) throw new InvalidStateException("There are cyclic mission dependencies");

        // misiones ya listas para insertar, mantener track por si hay que hacer rollback
        List<String> inserted = new ArrayList<>();
        try {
            for (String name : order) {
                Mission mission = missions.get(name);
                graph.addNode(name, mission);
                inserted.add(name);
                for (String prerequisite : prerequisites.get(name)) graph.addEdge(prerequisite, name);
                mission.setAvailable(graph.predecessors(name));
            }

        } catch (DomainException e) {
            // rollback si falla algo para dejar el grafo tal cual estaba al principio
            for (String id : inserted) graph.removeNode(id);
            throw e;
        } catch (RuntimeException e) {
            for (String id : inserted) graph.removeNode(id);
            throw new DomainException("Error during mission insertion: " + e.getMessage(), e);
        }

        // calculamos y ponemos impacto materializado
        for (String name : inserted) this.getMission(name).setImpact(computeImpact(name));
    }

    /**
     * Archivar mission (un tipo de soft delete)
     * Sin uso: archivar misiones (opcional) no esta conectado a la interfaz.
     *
     * @param name nombre de la mision a archivar
     *
     * @throws InvalidStateException si se intenta archivar una mision completada
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public void archiveMission(String name) {
        this.getMission(name).archive();
        this.updateImpact(name);
    }

    /**
     * Archiva una mision guardada sin recalcular impactos.
     * Pensado para la carga de datos guardados.
     * @param name nombre de la mision a archivar
     *
     * @throws InvalidStateException si se intenta archivar una mision completada
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public void restoreArchived(String name) {
        this.getMission(name).archive();
    }

    /**
     * Devuelve los datos de una misión como texto
     *
     * @param name nombre de la mision
     * @return mapa de campos y valores: name, loot, failureProb (en %), status, archived, attempts,
     * requiredRoles y prerequisites (solo los directos)
     *
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public Map<String, String> getMissionInfo(String name) {
        Mission mission = this.getMission(name);
        List<Mission> prerequisitesM = graph.predecessors(mission.getName());

        List<String> prerequisites = new ArrayList<>();
        for (Mission m : prerequisitesM) prerequisites.add(m.getName());

        return mission.getInfo(prerequisites);
    }

    /**
     * Devuelve todas las misiones del sistema
     *
     * @return todas las misiones, ordenadas por nombre
     */
    public List<Mission> getAllMissions() {
        return new ArrayList<>(graph.getAll());
    }

    /**
     * Listar de misiones pero con filtro de MissionStatus
     *
     * @param status estado por el que filtrar, acepta el nombre en ingles o castellano,sin distinguir mayusculas
     * @return misiones que tienen MissionStatus igual a status
     * @throws InvalidDataException si status es null o no es un MissionStatus valido
     */
    public List<Mission> getAllMissionsByStatus(String status) {
        if (status == null) throw new InvalidDataException("MissionStatus can't be null");
        MissionStatus ms = MissionStatus.parse(status);
        List<Mission> list = new ArrayList<>();
        for (Mission mission : graph.getAll()) if (mission.getStatus() == ms) list.add(mission);
        return list;
    }


    /**
     * Metodo para obtener un intento específico de la misión missionName.
     * @param missionName nombre de la misión.
     * @param number número del intento a escoger de la misión.
     * @return Devuelve la instancia de Attempt numero number de la misión missionName.
     *
     * @throws InvalidDataException si name es null o el number no es valido
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public Attempt getAttempt(String missionName, int number) {
        Mission m = this.getMission(missionName);
        try {
            // los intentos se numeran desde 1
            return m.getAttempts().get(number - 1);
        } catch (IndexOutOfBoundsException e) {
            throw new InvalidDataException("Provided number "+number+" , accesed index "+ (number - 1) +
                    " - Index out of bounds for attempts in mission " + missionName);
        }

    }

    /**
     * Método para obtener todos los intentos realizados hasta el momento.
     * @return Devuelve todos los attempt de las misiones del sistema
     */
    public List<Attempt> getAllAttempts() {
        List<Attempt> result = new ArrayList<>();
        for (Mission m : graph.getAll()) {
            result.addAll(m.getAttempts());
        }
        return result;
    }

    /**
     * Lista de attempts pero con el filtro de status.
     * Sin uso actualmente.
     *
     * @param status valor por el que filtrar los attempts.
     * @return Lista con todos los attempts con estado status.
     *
     * @throws InvalidDataException si status es null o status no existe
     */
    public List<Attempt> getAllAttemptsByStatus(String status) {
        if (status == null) throw new InvalidDataException("AttemptStatus can't be null");

        AttemptStatus attemptStatus = AttemptStatus.parse(status);
        List<Attempt> result = new ArrayList<>();
        for (Mission m : graph.getAll())
            for (Attempt a : m.getAttempts())
                if (a.getStatus() == attemptStatus) result.add(a);
        return result;
    }


    /**
     * Devuelve todos los prerequisitos asociados a una mision, incluidos los no directos
     *
     * @param name nombre de la mision de la que sacar su cadena de prerequisitos
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     * @return misiones que son prerequisitos, directos o indirectos, de la mision dada
     */
    public List<Mission> prerequisiteChain(String name) {
        if (name == null) throw new InvalidDataException("Mission name can't be null");

        try {
            return graph.ancestors(name);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("There is no mission with name " + name);
        }
    }

    /**
     * Devuelve los prerrequisitos directos de una mision.
     *
     * @param name nombre de la mision
     * @return misiones que son prerrequisito directo, vacia si no tiene
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public List<Mission> directPrerequisites(String name) {
        return graph.predecessors(this.getMission(name).getName());
    }

    /**
     * Devuelve las misiones que pasarian a estar inmediatamente disponibles
     * si la mision identificada por name se completa con exito.
     * Una mision sucesora se desbloquea si esta BLOCKED, no esta archivada
     * y todos sus prerrequisitos directos, excepto name, ya estan COMPLETED.
     *
     * @param name nombre de la mision que se supone completada
     * @return sucesores directos que se desbloquearian; vacia si no hay ninguno
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public List<Mission> potentialUnlocks(String name) {
        if (name == null) throw new InvalidDataException("Mission name can't be null");
        List<Mission> result = new ArrayList<>();

        List<Mission> successorList;
        try {
            successorList = graph.successors(name);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Could not identify mission named " + name);
        }

        for (Mission successor : successorList) {
            // Solo cuentan las que todavia no estan disponibles
            if (successor.isArchived() || successor.getStatus() != MissionStatus.BLOCKED) continue;

            // Todos sus otros prerrequisitos directos tienen que estar completados
            boolean otherPrereqsCompleted = true;
            for (Mission prerequisite : graph.predecessors(successor.getName())) {
                // suponemos la mision 'name' como completada
                if (prerequisite.getName().equals(name)) continue;
                if (prerequisite.getStatus() != MissionStatus.COMPLETED) {
                    otherPrereqsCompleted = false;
                    break;
                }
            }

            if (otherPrereqsCompleted) result.add(successor);
        }

        return result;
    }

    /**
     * Devuelve una lista con los Top Puntos calientes aka misiones que acumulan mayor número de fracasos
     *
     * Todos los attempts de las misiones no completadas son fallos,
     * si la mision esta completada su ultimo attempt NO es un fallo.
     * Se devuelven como maximo num misiones, las misiones sin fracasos no aparecen.
     * @param num numero maximo de elementos a devolver, si es menor al tamano total de la lista se elimina el sobrante
     * @return lista ordenada por misiones con mayor numero de fallos; en caso de empate, por nombre
     *
     * @throws InvalidDataException si num es negativo
     */
    public List<Mission> getTopHotspots(int num) {
        if (num < 0) throw new InvalidDataException("List limit amount has to be greater or equal than 0: " + num);
        record MissionFailures(Mission mission, int failures){}

        // calculamos failures
        List<MissionFailures> result = new ArrayList<>();
        for (Mission m : graph.getAll()) {
            int failures = m.getFailureCount();
            if (failures > 0) result.add(new MissionFailures(m, failures));
        }

        // ordenamos record temportal y al final lo devolvemos al objeto mission acotando segun num
        List<Mission> resultList = result.stream().sorted(
                Comparator.comparingInt(MissionFailures::failures).reversed().thenComparing(e -> e.mission().getName())
        ).map(MissionFailures::mission).toList();
        return resultList.subList(0, Math.min(num, resultList.size()));
    }

    /**
     * Devuelve las misiones planificadas o ejecutadas, todas menos las archivadas que nunca se han intentado.
     * @param num numero maximo de elementos a devolver, si es menor al tamano total de la lista se elimina el sobrante.
     * @return misiones ordenadas por botin descendente; en caso de empate, por nombre
     *
     * @throws InvalidDataException si num es negativo
     */
    public List<Mission> getHistoricHits(int num) {
        if (num < 0) throw new InvalidDataException("List limit amount has to be greater or equal than 0: " + num);

        List<Mission> resultList =  graph.getAll().stream().filter(m ->
                        !m.isArchived() || m.getNumAttempts() > 0)
                .sorted(
                        Comparator.comparingDouble(Mission::getLoot).reversed().thenComparing(Mission::getName)
                ).toList();

        return resultList.subList(0, Math.min(num, resultList.size()));
    }

    /**
     * Metodo que se encarga de actualizar las dependientes
     * de una mision completada: intenta desbloquear sus sucesores directos
     *
     * @param name nombre de la mision completada
     * @throws InvalidStateException si la mision no esta completada
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public void updateDependents(String name) {
        Mission m = this.getMission(name);

        if (m.getStatus() != MissionStatus.COMPLETED) {
            throw new InvalidStateException("Dependents can only be updated after mission completed");
        }

        for (Mission dependent : graph.successors(name)) {
            dependent.setAvailable(graph.predecessors(dependent.getName()));
        }
    }

    /**
     * Devuelve objeto de la Mission segun su nombre
     *
     * @param name nombre de la mision a buscar
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     * @return Mission object
     */
    public Mission getMission(String name) {
        if (name == null) throw new InvalidDataException("Mission name can't be null");
        try {
            return graph.get(name);
        } catch (IllegalArgumentException ex) {
            throw new NotFoundException("Mission with name " + name + " doesnt exist");
        }
    }

    /**
     * Devuelve los nombres de todas las misiones del sistema.
     *
     * @return nombres de las misiones, ordenados
     */
    public List<String> getAllMissionNames() {
        return graph.getKeys();
    }


    /**
     * Devuelve las misiones que se pueden lanzar: no archivadas y en estado AVAILABLE,
     * o tambien FAILED si includeFailed es true.
     *
     * @param includeFailed si se incluyen las misiones FAILED
     * @return misiones lanzables, ordenadas por nombre
     */
    public List<Mission> getLaunchable(boolean includeFailed) {
        List<Mission> result = new ArrayList<>();

        for (Mission mission : graph.getAll()) {
            if (mission.isLaunchable(includeFailed)) result.add(mission);
        }

        return result;
    }


    /**
     * Calcula el impacto de una mision: su botin mas el botin de todas las misiones
     * que desbloquea, directa o indirectamente. Cada mision sola se cuenta una vez.
     * Sin uso actualmente.
     *
     * @param name nombre de la mision de la que se quiere calcular el impacto
     * @return impacto de la mision
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    public double getMissionImpact(String name) {
        return this.getMission(name).getImpact();
    }

    /**
     * Funcion para materializar el impacto de una mision.
     *
     * @param name nombre la mision
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe ninguna mision con ese nombre
     */
    private void updateImpact(String name) {
        this.getMission(name).setImpact(computeImpact(name));
        for (Mission ancestor : graph.ancestors(name)) {
            ancestor.setImpact(computeImpact(ancestor.getName()));
        }
    }

    /**
     * Recorre las misiones que desbloquea name (DFS con stack) y suma su loot sin contar las archivadas.
     */
    private double computeImpact(String name) {
        Set<String> visited = new HashSet<>();
        Deque<Mission> St = new ArrayDeque<>();
        St.push(this.getMission(name));
        double impact = 0.0;

        while (!St.isEmpty()) {
            Mission m = St.pop();
            // si ya visitamos esta mision no contar x2 su impacto
            // tampoco tener en cuenta si esta archivada
            if (!visited.add(m.getName()) || m.isArchived()) continue;
            impact += m.getLoot();
            for (Mission s : graph.successors(m.getName())) St.push(s);
        }
        return impact;
    }

    /**
     * Devuelve una copia del grafo de misiones. Pero las Mission son las mismas instancias.
     *
     * @return copia del grafo
     */
    public Graph<String,Mission> getGraph() {
        return graph.copy();
    }


}
