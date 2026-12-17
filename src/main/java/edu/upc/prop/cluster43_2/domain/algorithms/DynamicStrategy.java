package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class DynamicStrategy implements AutoAssignerStrategy{
    //Máximo de casillas de la tabla, si se supera no se ejecuta.
    public static final long MAX_CELLS = 4_000_000L;
    @Override
    public List<Mission> select(List<Mission> missions, int henchmenLeft, Map<Role, Integer> available, PriorityCriterion c) {
        if (missions.isEmpty() || henchmenLeft <= 0) return new ArrayList<>();

        int M = missions.size();

        long totalPeople = 0;
        EnumMap<Role, Integer> demand = new EnumMap<>(Role.class);
        for (Mission m : missions) {
            totalPeople += m.getHenchmanCount();
            for (Map.Entry<Role, Integer> e : m.getRequiredRoles().entrySet())
                //TODO Cambiar el merge por algo mas entendible
                demand.merge(e.getKey(),e.getValue(),Integer::sum);
        }

        List<Role> roles = new ArrayList<>(demand.keySet());
        int R = roles.size();

        //El vector lim representa la cantidad de especialistas máximos que puedo asignar, que es el minimo entre el total que piden las misiones y los que tengo
        int[] lim = new int[R];
        for (int k = 0; k < R; k++)
            lim[k] = Math.min(available.getOrDefault(roles.get(k), 0), demand.get(roles.get(k)));

        //maxN es el maximo de secuaces que podre asignar
        int maxN = (int) Math.min(henchmenLeft, totalPeople);

        // Calculo el tamaño de la tabla y salta un error en caso de que sea muy grande
        long cells = (M + 1L) * (maxN + 1L);

        for (int k = 0; k < R && cells <= MAX_CELLS; k++) cells *= (lim[k] + 1L);
        if (cells > MAX_CELLS)
            throw new InvalidDataException("Demasiadas misiones o secuaces para el algoritmo dinámico (más de " + MAX_CELLS + " casillas). Selecciona menos misiones y/o secuaces o escoge otro algoritmo.");

        //Ordeno las misiones por valor que proporciona cada especialista
        //TODO Comprobar si necesito una nueva lista ordenada o puedo ordenar la lista misiones, ya que lo que recibo es una copia
        List<Mission> order = sortByValuePerSpecialist(missions, c);

        //Calculo y almaceno en un vector los valores que proporciona cada especialista de cada mision
        double[] w = new double[M];
        for (int i = 0; i < M; i++) w[i] = valuePerSpecialist(order.get(i), c);

        //size representa cuantos valores en cantidad puede tomar la cantidad de personas a asignar 0..maximo a asignar
        //es un vector porque la posicion 0 es para gente en general y las siguientes posiciones es lo mismo pero para los roles
        int[] size = new int[R + 1];
        size[0] = maxN + 1;
        for (int k = 0; k < R; k++) size[k + 1] = lim[k] + 1;
        //este vector representa cuanto pesa cada valor de la columna como en acceso aleatorio en matrices o cuando calculas un valor en binario
        //si la columna representa x gente y conductores z hackers (x,y,z) ir al valor (1,1,1) será 1*stride[gente]+1*stride[conductores]+1*stride[hacker]
        //es decir en vez de hacer una tabla de 7 dimensiones (misiones,gente + los 5 roles) lo reducimos a 2 dimensiones pero tratamos gente + roles como lo hariamos en AC con acceso aleatorio
        //Basicamente el tamaño del stride empezando desde el final que es 1, el anterior es igual al tamaño del anterior * su stride
        int[] stride = new int[R + 1];
        stride[R] = 1;
        for (int k = R - 1; k >= 0; k--) stride[k] = stride[k + 1] * size[k + 1];
        //como he comentado antes, la cantidad de columnas es el stride de mayor peso multiplicado por su tamaño
        int cols = stride[0] * size[0];

        //Tabla donde almacenamos los valores esperados
        double[][] value = new double[M + 1][cols];
        //Tabla para reconstruir la solucion
        //Almacena de la fila anterior que mision (columna) hemos ejecutado, es decir,
        //si el valor es = a la columna entonces se ha saltado, y tenemos que mirar la fila anterior misma columna,
        //si es diferente asumimos que la hemos decidido usar y apunta de la fila anterior cuantas personas hemos usado
        int[][] prev = new int[M + 1][cols];
        //relleno con -1 para indicar no calculado
        for (double[] row : value) Arrays.fill(row, -1);
        //Habiendo valorado 0 misiones y 0 secuaces
        value[0][0] = 0;
        //el vector s almacena cuantos especialistas hemos usado
        int[] s = new int[R];
        //Iteramos valorando cada vez una mision más desde la primera a la última 1..M
        for (int i = 1; i <= M; i++) {
            Mission m = order.get(i - 1);
            int n = m.getHenchmanCount();
            //Copio los valores de la fila anterior que es como decidir que no hago la mision
            for (int col = 0; col < cols; col++) {
                value[i][col] = value[i - 1][col];
                prev[i][col] = col;
            }
            //Calculo hasta que columna como mucho podré llegar ya que si necesito n personas no puedo asignar si n+1>(max personas puedo asignar)
            int colLimit = (maxN - n + 1) * stride[0];
            for (int col = 0; col < colLimit; col++) {
                //para cada columna miro si hay alguna ganancia >= 0, si es así planteo que he hecho eso y calculo
                //a que columna tendré que guardar y cual será la ganancia
                if (value[i - 1][col] < 0) continue;
                //Decodifico en que columna estoy, es decir, para haber obtenido una ganancia, cuanta gente+roles ya he usado
                int rest = col;
                int p = rest / stride[0];
                rest %= stride[0];
                for (int k = 0; k < R; k++) {
                    s[k] = rest / stride[k + 1];
                    rest %= stride[k + 1];
                }
                //el stride inicial de la nueva columna será la suma de la gente anterior + la de está mision
                int newCol = (p + n) * stride[0];
                double gain = 0;
                //Itero por cada rol
                for (int k = 0; k < R; k++) {
                    //Valoro maximo cuantos especialistas necesito/podré colocar si no es necesario = 0,
                    // si lo necesito sera min entre los que necesito y los que tengo disponibles
                    int put = Math.min(m.getRequiredRoles().getOrDefault(roles.get(k), 0), lim[k] - s[k]);
                    //el valor esperado que ganare será numero de especialistas * valor por especialista
                    gain += put * w[i - 1];
                    //añado stride segun rol a la nueva columna si mientras asigno
                    newCol += (s[k] + put) * stride[k + 1];
                }
                //el valor si cojo la mision seria el valor de la fila anterior + la ganancia
                double cand = value[i - 1][col] + gain;
                //si el valor que acabo de calcular es mejor que el que ya tenia guardado lo guardo
                //el valor anterior es el no escoger la mision o haber hecho otro camino de misiones
                if (cand > value[i][newCol]) {
                    value[i][newCol] = cand;
                    prev[i][newCol] = col;
                }
            }
        }
        //El resultado sera la ganancia más grande de la ultima fila entera, por lo que solo tengo que recorrerla y apuntarme que columna tiene el mejor valor
        int best = 0;
        for (int col = 1; col < cols; col++)
            if (value[M][col] > value[M][best]) best = col;
        //Recorro la matriz prev para saber que misiones he hecho
        LinkedList<Mission> chosen = new LinkedList<>();
        int col = best;
        for (int i = M; i >= 1; i--) {
            //Obtengo de donde he venido
            int from = prev[i][col];
            //Si de donde vengo es diferente a la columna en la que estoy, significa que he hecho esa mision
            if (from != col) {
                chosen.addFirst(order.get(i - 1));
                col = from;
            }
        }
        return chosen;
    }

    private static double valuePerSpecialist(Mission m, PriorityCriterion c) {
        return c.priority(m) * (1 - m.getFailureProb()) / m.getHenchmanCount();
    }

    private List<Mission> sortByValuePerSpecialist(List<Mission> missions, PriorityCriterion c){
        List<Mission> order = new ArrayList<>(missions);
        //TODO Separar esto para que sea mas entendible
        order.sort((a, b) -> {
            int cmp = Double.compare(valuePerSpecialist(b,c), valuePerSpecialist(a,c));
            //TODO Asegurarse que el compare es correcto y no necesita reverse
            return cmp != 0 ? cmp : c.compare(b, a);
        });
        return order;
    }

}
