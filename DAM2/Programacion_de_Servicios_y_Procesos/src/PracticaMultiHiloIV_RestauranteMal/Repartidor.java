package PracticaMultiHiloIV_RestauranteMal;

public class Repartidor extends Thread{
	
	private int repartidas = 0;
	
	Horno horno = new Horno();
	
	public Repartidor() {
	}
	
	public Repartidor(Horno horno) {
		this.horno = horno;
	}
	
	@Override
	public void run() {
		
		while(true) {
			
			int pos = -1;
			
			try {
				
				synchronized (this) {
					
					sleep(10);
					
					if (horno.comprobarHornoRecoger() == -1) {
					    wait();
					} else {
						
						System.out.println("Recogiendo " + horno.getEspacio(pos));
						
						pos = horno.comprobarHornoRecoger();
						horno.colocar(pos, 'X');
						
					}
					
					notifyAll();
				}	
				
				//sleep(100);
				
			} catch (Exception e) {
				System.out.println(e.getMessage());
			}
		}
	}
}
