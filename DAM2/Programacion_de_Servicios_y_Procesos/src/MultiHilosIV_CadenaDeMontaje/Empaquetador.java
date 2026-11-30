package MultiHilosIV_CadenaDeMontaje;

public class Empaquetador extends Thread{
	
	private Cinta cinta;
	private int tipo;
	
	public Empaquetador(Cinta cinta, int tipo) {
		this.cinta = cinta;
		this.tipo = tipo;
	}

	public int getTipo() {
		return tipo;
	}
	
	@Override
	public void run() {
		
		try {
			
			while(true) {
				
				sleep(10);
				
				if(cinta.comprobarTipoPosicion(tipo) != -1) {
					
					int pos = cinta.comprobarTipoPosicion(tipo);
					
					cinta.recoger(pos, tipo);
					
					System.out.println("Recogido producto " + tipo);
					
					//notifyAll();
					
					//Entre 0 y 500 ms
					sleep((int)(Math.random()*(500-0+1))+0);

				}else {
					//wait();
				}
			}
			
		} catch (InterruptedException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			System.out.println(e.getLocalizedMessage());
		}
		
			
	}
	
}
