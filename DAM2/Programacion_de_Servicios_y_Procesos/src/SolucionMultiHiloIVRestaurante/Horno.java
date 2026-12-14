package SolucionMultiHiloIVRestaurante;

import java.util.Arrays; // para imprimir el array del horno

public class Horno {

	// Huecos del horno: X = libre, R = reservado por un cocinero, H = hamburguesa lista, P = pizza lista
	private char[] espacio = {'X', 'X', 'X', 'X', 'X'};

	// Cocineros que todavía no han terminado su turno (empezamos con 2)
	private int cocinerosActivos = 2;

	// El cocinero llama a este método para pedir un hueco
	// synchronized: solo un hilo a la vez puede estar dentro de los métodos synchronized del horno
	public synchronized int reservar() throws InterruptedException {
		int pos = primeraPosicionVacia(); // busca un hueco libre
		while (pos == -1) { // mientras no haya hueco...
			wait(); // ...el cocinero se duerme y suelta el cerrojo del horno
			pos = primeraPosicionVacia(); // cuando le despiertan, vuelve a mirar
		}
		espacio[pos] = 'R'; // marca el hueco como reservado para que nadie más lo use
		return pos; // devuelve la posición reservada
	}

	// El cocinero llama a este método cuando termina de cocinar
	public synchronized void colocar(char tipo, int pos) {
		espacio[pos] = tipo; // deja la comida en el hueco que había reservado
		System.out.println("Preparada " + tipo + " -> " + Arrays.toString(espacio)); // muestra cómo está el horno
		notifyAll(); // despierta a los repartidores: ya hay comida
	}

	// El repartidor llama a este método para coger comida
	// Devuelve 'H' (hamburguesa), 'P' (pizza) o 'F' (fin: no queda nada ni va a haber más)
	public synchronized char recoger() throws InterruptedException {
		while (true) { // repite hasta que haya algo que devolver
			int pos = primeraPosicionLlena(); // busca comida (las hamburguesas primero)
			if (pos != -1) { // si hay comida...
				char tipo = espacio[pos]; // ...mira qué es
				espacio[pos] = 'X'; // ...y la quita, todo en el mismo bloque synchronized
				notifyAll(); // despierta a los cocineros: ha quedado un hueco libre
				return tipo; // devuelve H o P
			}
			if (cocinerosActivos == 0) { // no hay comida y los cocineros han terminado
				return 'F'; // se acabó el trabajo
			}
			wait(); // todavía van a cocinar más: espera y suelta el cerrojo
		}
	}

	// Cada cocinero llama a este método cuando acaba su turno
	public synchronized void cocineroTermina() {
		cocinerosActivos--; // un cocinero menos
		notifyAll(); // despierta a los repartidores para que comprueben si ya hay que terminar
	}

	// Busca comida: primero hamburguesas, luego pizzas (private: solo se usa dentro del horno)
	private int primeraPosicionLlena() {
		for (int i = 0; i < espacio.length; i++) { // recorre el horno
			if (espacio[i] == 'H') return i; // hamburguesa encontrada
		}
		for (int i = 0; i < espacio.length; i++) { // recorre otra vez
			if (espacio[i] == 'P') return i; // pizza encontrada
		}
		return -1; // no hay comida lista
	}

	// Busca un hueco libre
	private int primeraPosicionVacia() {
		for (int i = 0; i < espacio.length; i++) { // recorre el horno
			if (espacio[i] == 'X') return i; // hueco libre
		}
		return -1; // horno lleno
	}
}