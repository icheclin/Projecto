package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;

import java.util.*;

/**
 * Secuaz de la organización.
 * <p>
 * El nombre es único. La edad y el teléfono son opcionales ({@code null} si no se conocen).
 *
 * @author Marc Guardi Porras
 */
public class Henchman {
    // Edad mínima que puede tener un secuaz
    private static final int MIN_AGE = 16;

    // Nombre, especialidad, edad, teléfono, saldo, estado y participaciones del secuaz
    private final String name;
    private Role specialty;
    private Integer age;
    private String phone;
    private double balance;
    private boolean liquidated;
    private final List<Participation> participations = new ArrayList<>();

    /**
     * Crea un secuaz con saldo 0.
     *
     * @param name nombre
     * @param specialty especialidad
     * @param age edad, o {@code null}
     * @param phone teléfono, o {@code null}
     * @throws InvalidDataException si el nombre es nulo o está vacío, la especialidad es nula, la edad es menor
     * de 16 años o el teléfono está vacío
     */
    public Henchman(String name, Role specialty, Integer age, String phone) {
        if (name == null || name.isBlank()) {
            throw new InvalidDataException("Name can't be null or empty");
        }
        checkSpecialty(specialty);
        checkAge(age);
        checkPhone(phone);
        this.name = name;
        this.specialty = specialty;
        this.age = age;
        this.phone = phone;
    }

    /**
     * Crea un secuaz sin edad ni teléfono.
     *
     * @param name nombre
     * @param specialty especialidad
     * @throws InvalidDataException si el nombre es nulo o está vacío o la especialidad es nula
     */
    public Henchman(String name, Role specialty) {
        this(name, specialty, null, null);
    }

    /**
     * Devuelve el nombre.
     *
     * @return el nombre
     */
    public String getName() {
        return name;
    }

    /**
     * Devuelve la especialidad.
     *
     * @return la especialidad
     */
    public Role getSpecialty() {
        return specialty;
    }

    /**
     * Cambia la especialidad.
     *
     * @param specialty nueva especialidad
     * @throws InvalidDataException si es nula
     */
    public void setSpecialty(Role specialty) {
        checkSpecialty(specialty);
        this.specialty = specialty;
    }

    /**
     * Devuelve la edad.
     *
     * @return la edad, o {@code null} si no se conoce
     */
    public Integer getAge() {
        return age;
    }

    /**
     * Cambia la edad.
     *
     * @param age nueva edad, o {@code null}
     * @throws InvalidDataException si es menor de 16
     */
    public void setAge(Integer age) {
        checkAge(age);
        this.age = age;
    }

    /**
     * Devuelve el teléfono.
     *
     * @return el teléfono, o {@code null} si no se conoce
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Cambia el teléfono.
     *
     * @param phone nuevo teléfono, o {@code null}
     * @throws InvalidDataException si está vacío
     */
    public void setPhone(String phone) {
        checkPhone(phone);
        this.phone = phone;
    }

    /**
     * Devuelve el saldo acumulado.
     *
     * @return el saldo
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Indica si está liquidado.
     *
     * @return {@code true} si está liquidado
     */
    public boolean isLiquidated() {
        return liquidated;
    }

    /**
     * Devuelve sus participaciones.
     *
     * @return copia de la lista, en orden de inserción
     */
    public List<Participation> getParticipations() {
        return new ArrayList<>(participations);
    }

    /**
     * Devuelve el número de participaciones.
     *
     * @return el número de participaciones
     */
    public int getParticipationCount() {
        return participations.size();
    }

    /**
     * Liquida al secuaz.
     *
     * @throws InvalidStateException si ya estaba liquidado
     */
    public void liquidate() {
        if (liquidated) {
            throw new InvalidStateException("Henchman is already liquidated");
        }
        liquidated = true;
    }

    /**
     * Suma una cantidad al saldo.
     *
     * @param amount cantidad cobrada
     * @throws InvalidDataException si es negativa, NaN o infinita
     */
    public void addEarnings(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new InvalidDataException("Amount must be a non-negative number");
        }
        balance += amount;
    }

    /**
     * Resta una cantidad al saldo.
     *
     * @param amount cantidad restada
     * @throws InvalidDataException si es negativa, NaN o infinita, o mayor que el saldo
     */
    public void subtractEarnings(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new InvalidDataException("Amount must be a non-negative number");
        }
        if (amount > balance) {
            throw new InvalidDataException("Amount can't be greater than balance");
        }
        balance -= amount;
    }

    /**
     * Añade una participación del secuaz.
     *
     * @param participation participación
     * @throws InvalidDataException si es nula o es de otro secuaz
     * @throws AlreadyExistsException si ya estaba
     */
    public void addParticipation(Participation participation) {
        if (participation == null) {
            throw new InvalidDataException("Participation can't be null");
        }
        if (participation.getHenchman() != this) {
            throw new InvalidDataException("Participation belongs to another henchman");
        }
        if (participations.contains(participation)) {
            throw new AlreadyExistsException("Participation already added");
        }
        participations.add(participation);
    }

    /**
     * Elimina una participación del secuaz.
     *
     * @param participation participación
     * @throws InvalidDataException si es nula
     * @throws NotFoundException si no estaba
     */
    public void removeParticipation(Participation participation) {
        if (participation == null) {
            throw new InvalidDataException("Participation can't be null");
        }
        if (!participations.contains(participation)) {
            throw new NotFoundException("Participation not found");
        }
        participations.remove(participation);
    }

    /**
     * Indica si el rol es su especialidad.
     *
     * @param role rol
     * @return {@code true} si coincide con su especialidad
     */
    public boolean isSpecialistIn(Role role) {
        return specialty == role;
    }

    // Valida que la especialidad no sea nula
    private void checkSpecialty(Role specialty) {
        if (specialty == null) {
            throw new InvalidDataException("Specialty can't be null");
        }
    }

    // Valida que la edad no sea menor que la mínima
    private void checkAge(Integer age) {
        if (age != null && age < MIN_AGE) {
            throw new InvalidDataException("Minimum age is " + MIN_AGE);
        }
    }

    // Valida que el teléfono no sea vacío
    private void checkPhone(String phone) {
        if (phone != null && phone.isBlank()) {
            throw new InvalidDataException("Phone can't be empty");
        }
    }
}