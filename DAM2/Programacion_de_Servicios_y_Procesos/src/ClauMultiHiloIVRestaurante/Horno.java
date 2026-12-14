package ClauMultiHiloIVRestaurante;

import java.util.ArrayList;

public class Horno {

    private ArrayList<String> comidas = new ArrayList<String>(); // Lista con la comida lista: "H" (hamburguesa) o "P" (pizza)
    private int ocupados = 0;           // Huecos usados: comida lista + comida que se está cocinando
    private int cocinerosTerminados = 0; // Cuántos cocineros han acabado su turno

    // El cocinero llama a este método ANTES de empezar a cocinar
    public synchronized void reservarHueco() throws InterruptedException {
        while (ocupados == 5) { // Mientras no haya sitio (5 huecos)...
            wait();             // ...el cocinero espera dormido
        }
        ocupados++;             // Hay sitio: reservamos un hueco para lo que va a cocinar
    }

    // El cocinero llama a este método cuando ya ha terminado la comida
    public synchronized void meter(String tipo) {
        comidas.add(tipo);                  // Metemos la comida en el horno
        System.out.println("Preparada: " + tipo + " -> Horno: " + comidas); // Mostramos el estado del horno
        notifyAll();                        // Avisamos a los repartidores de que hay comida
    }

    // El repartidor llama a este método para coger comida
    public synchronized String sacar() throws InterruptedException {
        while (comidas.isEmpty()) {          // Mientras no haya comida en el horno...
            if (cocinerosTerminados == 2) {  // ...si los 2 cocineros ya acabaron, no vendrá más comida
                return null;                 // Devolvemos null para avisar al repartidor de que termine
            }
            wait();                          // Si no, espera a que llegue comida
        }
        int posicion = comidas.indexOf("H"); // Buscamos la primera hamburguesa (se enfrían antes)
        if (posicion == -1) {                // Si no hay hamburguesas...
            posicion = 0;                    // ...cogemos la primera pizza
        }
        String comida = comidas.remove(posicion); // Sacamos la comida de la lista
        ocupados--;                          // Se libera un hueco
        notifyAll();                         // Avisamos a los cocineros de que hay sitio
        return comida;                       // Devolvemos la comida al repartidor
    }

    // Cada cocinero llama a este método cuando acaba su turno
    public synchronized void cocineroTerminado() {
        cocinerosTerminados++; // Sumamos un cocinero que ha acabado
        notifyAll();           // Despertamos a los repartidores por si están esperando
    }
}