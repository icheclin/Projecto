package edu.upc.prop.cluster43_2.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/*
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
            throw new IllegalArgumentException("La lista de intentos pasada es null");
        }
        int i;
        for (i = 0;i<attempts.size();i++){
            if(attempts.get(i)==null){
                throw new IllegalArgumentException("La lista contiene un intento null");
            }
        }
        if (i == 0){
            throw new IllegalArgumentException("La lista de intentos no contiene intentos");
        }
        this.attempts = new ArrayList<>(attempts);
        this.timeStamp = LocalDateTime.now();
    }
    public Round(Round r){
        this.number = r.number;
        this.timeStamp = r.timeStamp;
        int size = r.attempts.size();
        this.attempts = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
        //    this.attempts.add(i,new Attempt(r.attempts.get(i)));
        }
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
