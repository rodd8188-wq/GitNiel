package Hilos_ProductorConsumidor;

public class Recurso {

	private int[] huecos = new int[5]; // zona compartida (la capacidad del enunciado)
	private int productoresActivos = 2; // cuántos productores quedan por terminar

	public synchronized int reservar() throws InterruptedException { // lo llama el productor
		while (noHayHueco()) { // mientras no haya sitio...
			wait(); // ...espera (suelta el cerrojo)
		}
		// aquí se marca el hueco como reservado
		return 0; // devuelve la posición
	}

	public synchronized void colocar(int pos) { // lo llama el productor al acabar
		// aquí se deja el producto en su hueco
		notifyAll(); // avisa: hay producto nuevo
	}

	public synchronized int recoger() throws InterruptedException { // lo llama el consumidor
		while (true) { // repite hasta devolver algo
			if (hayProducto()) { // si hay producto...
				// aquí se busca Y se quita, todo junto
				notifyAll(); // avisa: hay un hueco libre
				return 1; // devuelve lo que cogió
			}
			if (productoresActivos == 0) { // si no hay y nadie va a producir más...
				return -1; // señal de fin
			}
			wait(); // si no, espera
		}
	}

	public synchronized void productorTermina() { // lo llama cada productor al acabar
		productoresActivos--; // uno menos
		notifyAll(); // despierta a los consumidores para que comprueben si deben terminar
	}

	private boolean noHayHueco() { return false; } // tu lógica
	private boolean hayProducto() { return false; } // tu lógica
}