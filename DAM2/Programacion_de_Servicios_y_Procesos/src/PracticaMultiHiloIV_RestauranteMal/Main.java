package PracticaMultiHiloIV_RestauranteMal;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
	
public static void main(String[] args) {
		
		Horno horno = new Horno();
		
		ExecutorService executor = Executors.newFixedThreadPool(6);
			//Cocineros
			executor.submit(new Cocinero(horno, 'H'));
			executor.submit(new Cocinero(horno, 'P'));
			//Empaquetadores
			executor.submit(new Repartidor(horno));
			executor.submit(new Repartidor(horno));
			executor.submit(new Repartidor(horno));
			executor.submit(new Repartidor(horno));
	        
        executor.shutdown();
		
	}
}
