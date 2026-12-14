package SolucionMultiHiloIVRestaurante;

public class Repartidor extends Thread { // el repartidor ES un hilo

	private int pRepartidas = 0; // pizzas repartidas
	private int hRepartidas = 0; // hamburguesas repartidas
	private Horno horno; // el horno compartido

	public Repartidor(String nombre, Horno h) {
		super(nombre); // le pone nombre al hilo (Juan, Paco...)
		this.horno = h; // guarda el horno
	}

	public int getP() {
		return pRepartidas; // para que Main lo pueda mostrar
	}

	public int getH() {
		return hRepartidas; // para que Main lo pueda mostrar
	}

	@Override
	public void run() {
		try {
			while (true) { // trabaja hasta que no quede nada
				char tipo = horno.recoger(); // espera y coge comida del horno
				if (tipo == 'F') { // si el horno dice "fin"...
					break; // ...sale del bucle y el hilo termina
				}
				if (tipo == 'H') { // si ha cogido una hamburguesa...
					hRepartidas++; // ...la cuenta
				} else { // si no, es una pizza
					pRepartidas++; // la cuenta
				}
				sleep((int) (Math.random() * 301) + 300); // reparte: entre 300 y 600 ms
				System.out.println(getName() + " ha repartido " + tipo); // avisa de que ha repartido
			}
		} catch (InterruptedException e) {
			System.out.println("ERROR Repartidor: " + e.getMessage()); // solo si interrumpen el hilo
		}
	}
}