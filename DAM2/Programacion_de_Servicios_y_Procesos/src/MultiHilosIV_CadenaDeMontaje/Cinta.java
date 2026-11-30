package MultiHilosIV_CadenaDeMontaje;

public class Cinta {
	
	private int[] recogidos = new int[3];
	private int[] espacio = new int[3];
	
	public Cinta() {
		for(int i = 0; i < 3; i++)
			espacio[i] = 0;
	}
	
	public void colocar(int tipo, int pos) {
		
		espacio[pos] = tipo;
		
		mostrarCinta();
		
	}
	
	public void recoger(int pos, int tipo) {
		
		espacio[pos] = 0;
		
		recogidos[tipo-1] += 1;

	}
	
	public int comprobarTipoPosicion(int tipo) {
		
		for(int i = 0; i < 3; i++) {
			if(espacio[i] == tipo)
				return i;
		}
		
		return -1;
	}
	
	public int primeraPosicionDisponible() {
		
		for(int i = 0; i < 3; i++) {
			if(espacio[i] == 0)
				return i;
		}
		// Si no hay ninguno disponible
		return -1;
	}
	
	public void mostrarCinta() {
		System.out.print("[");
		for(int i = 0; i < 3; i++) {
			System.out.print(espacio[i]);
			if(i < 2)
				System.out.print(", ");
		}
		System.out.println("]");
	}
	
	public void mostrarRecogidos() {
		System.out.print("[");
		for(int i = 0; i < 3; i++) {
			System.out.print(recogidos[i]);
			if(i < 2)
				System.out.print(", ");
		}
		System.out.println("]");
	}

}
