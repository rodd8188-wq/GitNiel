package ClauMultiHiloIVRestaurante;

import java.util.concurrent.ExecutorService; // Importamos el ExecutorService
import java.util.concurrent.Executors;       // Importamos Executors para crear el pool
import java.util.concurrent.TimeUnit;        // Importamos TimeUnit para indicar el tiempo de espera

public class Main {

    public static void main(String[] args) throws InterruptedException {

        Horno horno = new Horno(); // Creamos el horno que comparten todos

        Cocinero cocineroHamburguesas = new Cocinero("H", 300, horno); // Cocinero de hamburguesas (0-300 ms)
        Cocinero cocineroPizzas = new Cocinero("P", 200, horno);       // Cocinero de pizzas (0-200 ms)

        Repartidor[] repartidores = new Repartidor[4]; // Array para los 4 repartidores
        repartidores[0] = new Repartidor("Maria", horno);  // Creamos cada repartidor con su nombre
        repartidores[1] = new Repartidor("Juan", horno);
        repartidores[2] = new Repartidor("Pedro", horno);
        repartidores[3] = new Repartidor("Ana", horno);

        // Pool de 6 hilos: 2 cocineros + 4 repartidores. Tienen que ser 6 para que todos corran a la vez
        ExecutorService pool = Executors.newFixedThreadPool(6);

        pool.execute(cocineroHamburguesas); // Mandamos las tareas al pool (sustituye a start())
        pool.execute(cocineroPizzas);
        for (int i = 0; i < repartidores.length; i++) { // Recorremos los repartidores
            pool.execute(repartidores[i]);              // Mandamos cada repartidor al pool
        }

        pool.shutdown(); // No admite más tareas, pero deja terminar las que ya tiene
        pool.awaitTermination(1, TimeUnit.MINUTES); // Espera a que acaben todas (sustituye a join())

        // Cuando todos han acabado, mostramos los resultados
        for (int i = 0; i < repartidores.length; i++) {
            System.out.println("=======================================");
            System.out.println("El repartidor " + repartidores[i].getName() + " ha repartido "
                    + repartidores[i].getPizzas() + " pizzas.");
            System.out.println("El repartidor " + repartidores[i].getName() + " ha repartido "
                    + repartidores[i].getHamburguesas() + " hamburguesas.");
        }
    }
}