package edu.upc.prop.cluster43_2.domain.controllers;

import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.DomainException;
import edu.upc.prop.cluster43_2.domain.exceptions.FileFormatException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.domain.model.Attempt;
import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Participation;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

/**
 * Gestiona los secuaces de la organización.
 * <p>
 * Los métodos que devuelven {@link Henchman} son para otros controladores, no para presentación.
 *
 * @author Marc Guardi Porras
 */
public class HenchmanController {
    // Secuaces ordenados por nombre
    private final TreeMap<String, Henchman> henchmen = new TreeMap<>();

    // Secuaces no liquidados de cada especialidad, ordenados por nombre
    private final EnumMap<Role, TreeMap<String, Henchman>> activeHenchmen = new EnumMap<>(Role.class);

    /**
     * Crea un controlador sin secuaces.
     */
    public HenchmanController() {
        for (Role role : Role.values()) {
            activeHenchmen.put(role, new TreeMap<>());
        }
    }

    /**
     * Da de alta un secuaz.
     *
     * @param name nombre
     * @param role especialidad, en inglés o en castellano
     * @param age edad, o {@code null}
     * @param phone teléfono, o {@code null}
     * @throws InvalidDataException si el nombre es nulo o está vacío, la edad es menor que 16, el teléfono está
     * vacío, o el rol es nulo, vacío o no existe
     * @throws AlreadyExistsException si ya existe un secuaz con ese nombre
     */
    public void hireHenchman(String name, String role, Integer age, String phone) {
        name = checkName(name);
        if (role == null || role.isBlank()) {
            throw new InvalidDataException("Role can't be null or empty");
        }
        if (henchmen.containsKey(name)) {
            throw new AlreadyExistsException("A henchman with this name already exists: " + name);
        }
        addHenchman(new Henchman(name, Role.parse(role), age, phone));
    }

    /**
     * Liquida un secuaz.
     *
     * @param name nombre
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     * @throws InvalidStateException si ya estaba liquidado
     */
    public void liquidateHenchman(String name) {
        Henchman henchman = getHenchman(name);
        henchman.liquidate();
        activeHenchmen.get(henchman.getSpecialty()).remove(henchman.getName());
    }

    /**
     * Da de alta los secuaces de un fichero, uno por línea.
     * <p>
     * Formato de cada línea: {@code Nombre ROL [edad] [teléfono]}. El nombre puede tener varias palabras.
     * Las líneas en blanco se ignoran. Si alguna línea es errónea, no se da de alta ningún secuaz.
     *
     * @param lines líneas del fichero
     * @return el número de secuaces dados de alta
     * @throws InvalidDataException si {@code lines} es nula
     * @throws FileFormatException si alguna línea es errónea; indica el número de línea
     */
    public int importHenchmen(List<String> lines) {
        if (lines == null) {
            throw new InvalidDataException("Lines can't be null");
        }

        Map<String, Henchman> imported = new LinkedHashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line != null && line.isBlank()) {
                continue;
            }

            try {
                if (line == null) {
                    throw new InvalidDataException("Line is null");
                }
                Henchman henchman = parseHenchman(line);
                String name = henchman.getName();
                if (henchmen.containsKey(name) || imported.containsKey(name)) {
                    throw new AlreadyExistsException("A henchman with this name already exists: " + name);
                }
                imported.put(name, henchman);
            } catch (DomainException e) {
                throw new FileFormatException(i + 1, e.getMessage(), e);
            }
        }

        for (Henchman henchman : imported.values()) {
            addHenchman(henchman);
        }
        return imported.size();
    }

    /**
     * Devuelve la hoja de servicios de un secuaz: el número de misiones distintas en las que ha participado.
     * <p>
     * Si ha participado en varios intentos de la misma misión, esa misión cuenta una sola vez. Los intentos fallidos
     * también cuentan, porque el secuaz participó en ellos.
     *
     * @param name nombre del secuaz
     * @return el número de misiones distintas
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public int serviceRecord(String name) {
        return getHenchman(name).getMissionCount();
    }

    /**
     * Devuelve un secuaz.
     *
     * @param name nombre
     * @return el secuaz
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public Henchman getHenchman(String name) {
        name = checkName(name);
        Henchman henchman = henchmen.get(name);
        if (henchman == null) {
            throw new NotFoundException("Henchman does not exist: " + name);
        }
        return henchman;
    }

    /**
     * Devuelve todos los secuaces.
     *
     * @return copia de la lista, en orden alfabético
     */
    public List<Henchman> getHenchmen() {
        return new ArrayList<>(henchmen.values());
    }

    /**
     * Devuelve los secuaces no liquidados.
     *
     * @return copia de la lista, en orden alfabético; vacía si no hay
     */
    public List<Henchman> getActiveHenchmen() {
        List<Henchman> result = new ArrayList<>();
        for (Henchman henchman : henchmen.values()) {
            if (!henchman.isLiquidated()) {
                result.add(henchman);
            }
        }
        return result;
    }

    /**
     * Devuelve los secuaces no liquidados con una especialidad.
     *
     * @param specialty especialidad
     * @return copia de la lista, en orden alfabético; vacía si no hay
     * @throws InvalidDataException si {@code specialty} es nula
     */
    public List<Henchman> getActiveHenchmen(Role specialty) {
        if (specialty == null) {
            throw new InvalidDataException("Specialty can't be null");
        }
        return new ArrayList<>(activeHenchmen.get(specialty).values());
    }

    /**
     * Devuelve los n secuaces que han participado en más misiones distintas. Incluye a los liquidados, porque las
     * misiones en las que participaron siguen en el historial.
     *
     * @param n número de secuaces a devolver
     * @return copia de la lista, de más a menos misiones y, si empatan, por orden alfabético; vacía si no hay
     * @throws InvalidDataException si {@code n} es negativo
     */
    public List<Henchman> topOperatives(int n) {
        if (n < 0) {
            throw new InvalidDataException("n must be non-negative");
        }
        // Misiones de cada secuaz, calculadas una sola vez antes de ordenar
        Map<Henchman, Integer> missionCounts = new HashMap<>();
        for (Henchman henchman : henchmen.values()) {
            missionCounts.put(henchman, henchman.getMissionCount());
        }
        List<Henchman> sortedHenchmen = new ArrayList<>(henchmen.values());
        sortedHenchmen.sort(Comparator.<Henchman>comparingInt(missionCounts::get).reversed()
                .thenComparing(Henchman::getName));
        return new ArrayList<>(sortedHenchmen.subList(0, Math.min(n, sortedHenchmen.size())));
    }

    /**
     * Devuelve los compañeros de un secuaz: los secuaces con los que ha coincidido en algún intento ya resuelto.
     * El primero de la lista es el cómplice habitual.
     *
     * @param name nombre del secuaz
     * @return por cada compañero, su nombre y el número de misiones distintas compartidas, de más a menos misiones
     * y, en caso de empate, por orden alfabético; vacía si no ha coincidido con nadie
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public List<Map.Entry<String, Integer>> accomplices(String name) {
        List<Map.Entry<String, Integer>> accomplices = new ArrayList<>();
        for (Map.Entry<String, Set<String>> accomplice : sharedMissions(getHenchman(name)).entrySet()) {
            accomplices.add(Map.entry(accomplice.getKey(), accomplice.getValue().size()));
        }
        // La ordenación es estable: en caso de empate se mantiene el orden alfabético del TreeMap
        accomplices.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        return accomplices;
    }

    // Devuelve, por cada compañero del secuaz, ordenados por nombre, las misiones que han compartido
    private static TreeMap<String, Set<String>> sharedMissions(Henchman henchman) {
        TreeMap<String, Set<String>> missionsByAccomplice = new TreeMap<>();
        for (Participation participation : henchman.getParticipations()) {
            Attempt attempt = participation.getAttempt();
            for (Participation accompliceParticipation : attempt.getParticipation()) {
                Henchman accomplice = accompliceParticipation.getHenchman();
                // Se compara por identidad porque se busca al propio secuaz dentro de su intento
                if (accomplice != henchman) {
                    missionsByAccomplice.computeIfAbsent(accomplice.getName(), key -> new HashSet<>())
                            .add(attempt.getMission().getName());
                }
            }
        }
        return missionsByAccomplice;
    }

    // Valida que el nombre no sea nulo ni vacío, y devuelve el nombre sin espacios al principio y al final
    private static String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidDataException("Name can't be null or empty");
        }
        return name.strip();
    }

    // Convierte una línea en un secuaz; el rol es el último token que sea un rol
    private static Henchman parseHenchman(String line) {
        String[] tokens = line.strip().split("\\s+");
        int roleIndex = tokens.length - 1;
        while (roleIndex >= 0 && !isRole(tokens[roleIndex])) {
            roleIndex--;
        }
        if (roleIndex < 0) {
            throw new InvalidDataException("Missing role");
        }
        if (roleIndex == 0) {
            throw new InvalidDataException("Missing name");
        }
        if (tokens.length > roleIndex + 3) {
            throw new InvalidDataException("Too many values after the role");
        }
        String name = String.join(" ", Arrays.copyOfRange(tokens, 0, roleIndex));
        Role role = Role.parse(tokens[roleIndex]);
        Integer age = tokens.length > roleIndex + 1 ? parseAge(tokens[roleIndex + 1]) : null;
        String phone = tokens.length > roleIndex + 2 ? tokens[roleIndex + 2] : null;
        return new Henchman(name, role, age, phone);
    }

    // Indica si el texto corresponde a algún rol
    private static boolean isRole(String text) {
        try {
            Role.parse(text);
            return true;
        } catch (InvalidDataException e) {
            return false;
        }
    }

    // Convierte el texto en una edad, o lanza una excepción si no es un número entero
    private static Integer parseAge(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Age must be an integer: " + text);
        }
    }

    // Da de alta un secuaz en el mapa general y en el de su especialidad
    private void addHenchman(Henchman henchman) {
        henchmen.put(henchman.getName(), henchman);
        activeHenchmen.get(henchman.getSpecialty()).put(henchman.getName(), henchman);
    }
}
