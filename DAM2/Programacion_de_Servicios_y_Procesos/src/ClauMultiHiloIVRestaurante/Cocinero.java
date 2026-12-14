package ClauMultiHiloIVRestaurante;

public class Cocinero extends Thread { // Es un hilo

    private String tipo;      // "H" para hamburguesas o "P" para pizzas
    private int tiempoMaximo; // Tiempo máximo de cocinado (300 o 200 ms)
    private Horno horno;      // El horno compartido

    // Constructor: recibe los datos del cocinero
    public Cocinero(String tipo, int tiempoMaximo, Horno horno) {
        this.tipo = tipo;                 // Guardamos el tipo de comida
        this.tiempoMaximo = tiempoMaximo; // Guardamos el tiempo máximo
        this.horno = horno;               // Guardamos el horno
    }

    @Override
    public void run() { // Lo que hace el hilo al arrancar
        try {
            for (int i = 0; i < 15; i++) {  // Cada cocinero hace 15 comidas
                horno.reservarHueco();      // Espera a que haya sitio antes de ponerse a cocinar
                int tiempo = (int) (Math.random() * (tiempoMaximo + 1)); // Tiempo aleatorio de 0 a tiempoMaximo
                Thread.sleep(tiempo);       // Simulamos que cocina durante ese tiempo
                horno.meter(tipo);          // Deja la comida en el horno
            }
        } catch (InterruptedException e) {  // Si interrumpen el hilo mientras duerme...
            e.printStackTrace();            // ...mostramos el error
        }
        horno.cocineroTerminado();          // Avisamos al horno de que este cocinero ya acabó
        System.out.println("COCINERO FIN: el cocinero de " + tipo + " ha acabado su turno");
    }
}