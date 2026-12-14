package PracticaMultiHiloIVRestaurante;

public class Repartidor extends Thread{
	
	private int pRepartidas = 0;
	private int hRepartidas = 0;
	
	private String nombre;
	
	private Horno horno;
	
	public Repartidor(String n, Horno h) {
		this.horno = h;
		this.nombre = n;
	}
	
	@Override
	public void run() {
		
		try {
			
			while(true) {
				
				
				int pos;
				
				//sleep(10);
				
				if(horno.getTerminado() == true) {
					System.out.println("======================================\n" +
							"El repartidor " + nombre + " ha repartido " + 
							pRepartidas + " pizzas." + 
							"\nEl repartidor " + nombre + " ha repartido " + 
							hRepartidas + " hamburguesas. \n" + 
							"======================================");
					break;
				}
				
				
				synchronized (horno) {
					pos = horno.primeraPosicionLLena();
					/*
					if(pos == -1)
						// Si no hay para repartir se para
						wait();
					*/
				}
				
				if(pos >= 0) {
					
					if(horno.getEspacio(pos) == 'H')
						hRepartidas++;
					else
						pRepartidas++;
					
					horno.repartir(pos);
					
					/*
					synchronized (this) {
						notifyAll();
					}
					*/
					
					sleep((int)(Math.random()*(600-300+1))+300);
					
				}
				
			}
			
		} catch (InterruptedException e) {
			System.out.println("ERROR Repartidor: " + e.getMessage());
		}
		
	}
}
