package ClauMultiHiloIVRestaurante;

public class Repartidor extends Thread { // Es un hilo

    private Horno horno;         // El horno compartido
    private int pizzas = 0;      // Pizzas repartidas por este repartidor
    private int hamburguesas = 0; // Hamburguesas repartidas por este repartidor

    // Constructor: recibe el nombre y el horno
    public Repartidor(String nombre, Horno horno) {
        super(nombre);       // Le ponemos nombre al hilo
        this.horno = horno;  // Guardamos el horno
    }

    @Override
    public void run() { // Lo que hace el hilo al arrancar
        try {
            while (true) {                       // Repetimos hasta que no quede nada que repartir
                String comida = horno.sacar();   // Cogemos comida del horno (espera si está vacío)
                if (comida == null) {            // Si es null, ya no hay más comida ni vendrá más
                    break;                       // Salimos del bucle y el hilo termina
                }
                int tiempo = 300 + (int) (Math.random() * 301); // Tiempo aleatorio de 300 a 600 ms
                Thread.sleep(tiempo);            // Simulamos el reparto
                if (comida.equals("P")) {        // Si era una pizza...
                    pizzas++;                    // ...sumamos una pizza
                } else {                         // Si no, era una hamburguesa...
                    hamburguesas++;              // ...sumamos una hamburguesa
                }
                System.out.println("El repartidor " + getName() + " ha repartido " + comida);
            }
        } catch (InterruptedException e) {       // Si interrumpen el hilo mientras duerme...
            e.printStackTrace();                 // ...mostramos el error
        }
    }

    public int getPizzas() {       // Devuelve las pizzas repartidas
        return pizzas;
    }

    public int getHamburguesas() { // Devuelve las hamburguesas repartidas
        return hamburguesas;
    }
}