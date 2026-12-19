package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 * Ronda de golpes: los intentos que se han lanzado a la vez, con su numero y fecha
 * @author Ángel Espinosa Corrales
 *
 * */
public class Round {
    private final int number;
    private final LocalDateTime timeStamp;
    private final List<Attempt> attempts;

    /**
     * Crea una ronda a partir de un numero y una lista de intentos, le asigna el tiempo de creacion a timeStamp
     * @param number Numero de ronda
     * @param attempts Lista de intentos
     */
    public Round(int number, List<Attempt> attempts) {
        this.number = number;
        if(attempts==null){
            throw new InvalidDataException("La lista de intentos pasada es null");
        }
        if (attempts.isEmpty()) throw new InvalidDataException("La lista de intentos no contiene intentos");
        int i;
        for (i = 0;i<attempts.size();i++){
            if(attempts.get(i)==null){
                throw new InvalidDataException("La lista contiene un intento null");
            }
        }
        if (i == 0){
            throw new InvalidDataException("La lista de intentos no contiene intentos");
        }
        this.attempts = new ArrayList<>(attempts);
        this.timeStamp = LocalDateTime.now();
    }
    /**
     * Crea una ronda con una fecha concreta, se usa al lanzar y al cargar los datos guardados
     * @param number Numero de ronda
     * @param attempts Lista de intentos
     * @param timeStamp Fecha y hora de la ronda
     * @throws InvalidDataException Si la lista es null, esta vacia o tiene algun intento null, o si timeStamp es null
     */
    public Round(int number, List<Attempt> attempts, LocalDateTime timeStamp) {
        if (attempts == null) throw new InvalidDataException("La lista de intentos pasada es null");
        if (attempts.isEmpty()) throw new InvalidDataException("La lista de intentos no contiene intentos");
        for (Attempt a : attempts) {
            if (a == null) throw new InvalidDataException("La lista contiene un intento null");
        }
        if (timeStamp == null) throw new InvalidDataException("El timeStamp es null");
        this.number = number;
        this.attempts = new ArrayList<>(attempts);
        this.timeStamp = timeStamp;
    }
    /**
     * Crea una copia de la ronda con su propia lista de intentos
     * Sin uso actualmente
     * @param r Ronda a copiar
     */
    public Round(Round r) {
        this.number = r.number;
        this.timeStamp = r.timeStamp;
        this.attempts = new ArrayList<>(r.attempts);
    }
    /**
     * @return Devuelve el numero de ronda
     */
    public int getNumber() {
        return number;
    }

    /**
     * @return Devuelve la hora y fecha de creacion
     */
    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    /**
     * @return Devuelve la lista de intentos
     */
    public List<Attempt> getAttempts() { return attempts; }

    /**
     * @return Devuelve un string con la informacion de la ronda
     */
    @Override
    public String toString() {
        StringBuilder s= new StringBuilder();
        s.append("Round: Number = ").append(number).append(", TimeStamp = ").append(timeStamp).append(", Attempt = {");
        for (Attempt a: attempts){
            s.append("\r\n").append(a.toString());
        }
        s.append("\r\n}");
        return s.toString();
    }
}
