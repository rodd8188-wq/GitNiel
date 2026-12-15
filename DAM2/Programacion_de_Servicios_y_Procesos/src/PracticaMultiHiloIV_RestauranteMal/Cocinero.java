package PracticaMultiHiloIV_RestauranteMal;

public class Cocinero extends Thread {
	
	// H = Hamburguesa	
	// P = Pizza
	private char especialidad;
	
	Horno horno = new Horno();
	
	private int cocinadas = 0;
	private final int A_COCINAR = 15;
	
	public Cocinero () {
	}
	
	public Cocinero (Horno horno, char esp) {
		this.especialidad = esp;
		this.horno = horno;
	}
	
	@Override
	public void run() {
		
		while(cocinadas < 15) {
			
			int pos = -1;
			
			try {
				
				synchronized (this) {
					
					sleep(10);
					
					if (horno.comprobarHorno() == -1) {
					    wait();
					} else {
						
						System.out.println("Preparando " + especialidad);
						
						pos = horno.comprobarHorno();
						horno.colocar(pos, especialidad);
					}
					
					System.out.println(horno.mostrarHorno());
					
					notifyAll();
				}
				
				
				
				//sleep(100);
				
				/*	
				if (pos != -1) {
					
					horno.colocar(pos, especialidad);
					
					if(especialidad == 'H') {
						System.out.println("Preparando una hamburguesa...");
						// Entre 0 y 300 ms
						sleep((int)(Math.random()*(300-0+1))+0);
						System.out.print("Hamburguesa preparada para el reparto. " + horno.mostrarHorno() + "\n");
						
					} else {
						System.out.println("Preparando una pizza...");
						// Entre 0 y 200 ms
						sleep((int)(Math.random()*(200-0+1))+0);
						System.out.print("Pizza preparada para el reparto. " + horno.mostrarHorno() + "\n");
					}
				}
				*/
				
			} catch (Exception e) {
				e.getMessage();
			}
			
		}
		
	}
	
	
}


