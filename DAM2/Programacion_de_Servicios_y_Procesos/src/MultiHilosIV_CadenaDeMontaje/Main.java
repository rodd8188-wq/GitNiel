package MultiHilosIV_CadenaDeMontaje;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

	public static void main(String[] args) {
		
		Cinta cinta = new Cinta();
		
		ExecutorService executor = Executors.newFixedThreadPool(4);
			//Colocador
			executor.submit(new Colocador(cinta));
			//Empaquetadores
	        executor.submit(new Empaquetador(cinta, 1));
	        executor.submit(new Empaquetador(cinta, 2));
	        executor.submit(new Empaquetador(cinta, 3));
       
        executor.shutdown();
		
	}

}