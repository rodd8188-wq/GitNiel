package PracticaMultiHiloIVRestaurante;

public class Cocinero extends Thread{
	
	private Horno horno;
	private char tipo;
	private int cocinadas = 0;
	
	private final int A_COCINAR = 15;
	
	public Cocinero(Horno h, char t) {
		this.horno = h;
		this.tipo = t;
	}
	
	@Override
	public void run() {
		
		
		try {
			
			while(cocinadas < A_COCINAR) {
				
				int pos;
				
				//sleep(10);
				
				synchronized (horno) {
					pos = horno.primeraPosicionVacia();
					
					if(pos >= 0)
						horno.reservar(pos);
					
					/*
					if(pos == -1)
						// Si no hay hueco se para
						wait();
					*/
				}
				
				if(pos >= 0) {
					
					horno.cocinar(tipo, pos);
					
					cocinadas++;
					
					/*
					synchronized (this) {
						notifyAll();
					}
					*/
					
				}
			}
			
			if(tipo == 'H')
				System.out.println("HILO PRODUCTOR FIN: El cocinero que hace hamburguesas ha acabado su turno");
			else
				System.out.println("HILO PRODUCTOR FIN: El cocinero que hace pizzas ha acabado su turno");
			
			horno.setTerminado(true);
			
		} catch (Exception e) {
			System.out.println("ERROR Cocinero: " + e.getMessage());
		}
		
	}
}
