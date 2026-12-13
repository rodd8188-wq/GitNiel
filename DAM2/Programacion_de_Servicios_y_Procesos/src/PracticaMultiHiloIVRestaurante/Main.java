package PracticaMultiHiloIVRestaurante;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Main {

	public static void main(String[] args) {
		
		Horno horno = new Horno();
		
		ExecutorService executor = Executors.newFixedThreadPool(6);
			
		// Cocineros
		executor.submit(new Cocinero(horno, 'H'));
		executor.submit(new Cocinero(horno, 'P'));
		
		// Repartidores
		executor.submit(new Repartidor("Juan", horno));
		executor.submit(new Repartidor("Paco", horno));
		executor.submit(new Repartidor("Manolo", horno));
		executor.submit(new Repartidor("Cristiano", horno));
		
		executor.shutdown();
		
	}

}
