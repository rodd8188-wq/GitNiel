package PracticaMultiHiloIV_Restaurante;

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
		
		//horno.recoger();
		
	}
}
