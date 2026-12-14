package SolucionMultiHiloIVRestaurante;

public class Cocinero extends Thread { // el cocinero ES un hilo

	private Horno horno; // el horno compartido
	private char tipo; // 'H' = hamburguesas, 'P' = pizzas
	private int cocinadas = 0; // comidas que lleva hechas
	private final int A_COCINAR = 15; // comidas de su turno

	public Cocinero(Horno h, char t) {
		this.horno = h; // guarda el horno
		this.tipo = t; // guarda qué cocina
	}

	public int getCocinadas() {
		return cocinadas; // para que Main lo pueda mostrar
	}

	@Override
	public void run() {
		try {
			while (cocinadas < A_COCINAR) { // hasta terminar su turno
				int pos = horno.reservar(); // espera hasta tener hueco (si no hay, no empieza a cocinar)
				int max = (tipo == 'H') ? 300 : 200; // hamburguesa hasta 300 ms, pizza hasta 200 ms
				sleep((int) (Math.random() * (max + 1))); // cocina un tiempo aleatorio (sin tener el cerrojo)
				horno.colocar(tipo, pos); // deja la comida en su hueco
				cocinadas++; // una más
			}
			horno.cocineroTermina(); // avisa al horno de que ha acabado
		} catch (InterruptedException e) {
			System.out.println("ERROR Cocinero: " + e.getMessage()); // solo si interrumpen el hilo
		}
	}
}