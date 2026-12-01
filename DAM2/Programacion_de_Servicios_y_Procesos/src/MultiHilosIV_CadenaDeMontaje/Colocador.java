package MultiHilosIV_CadenaDeMontaje;

public class Colocador extends Thread{
	
	private int colocar = 20;
	private int colocados = 0;
	private Cinta cinta;
	
	
	public Colocador(Cinta cinta) {
		this.cinta = cinta;
	}
	
	@Override
	public void run() {
		
		try {
			while(colocados < colocar) {
				
				if(cinta.primeraPosicionDisponible() != -1) {
					
					colocados += 1;
					
					int pos = cinta.primeraPosicionDisponible();
					int tipo = (int)(Math.random()*(3-1+1))+1;
					
					System.out.println("Produciendo tipo " + tipo);
					System.out.println("Coloco un producto " + tipo + " en la posición " + pos);
					
					cinta.colocar(tipo, pos);
					
					//notifyAll();
					
					//Entre 0 y 250 ms
					sleep((int)(Math.random()*(250-0+1))+0);
					
				} else {
					//wait();
				}
			}
		} catch (InterruptedException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			System.out.println(e.getLocalizedMessage());
		}
		
		try {
			sleep(2000);
		} catch (InterruptedException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			System.out.println(e.getLocalizedMessage());
		}
		
		System.out.println("************************************************************");
		System.out.print("Quedan en la cinta ");
		cinta.mostrarCinta();
		System.out.println("Puestos en total: " + colocados);
		System.out.print("Recogidos por tipo: ");
		cinta.mostrarRecogidos();
		
	}
	
}
