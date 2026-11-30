package MultiHilosIV_CadenaDeMontaje;

public class Cinta {
	
	private int[] recogidos = new int[3];
	private int[] espacio = new int[3];
	
	public Cinta() {
		for(int i = 0; i < 3; i++)
			espacio[i] = 0;
	}
	
	public synchronized void colocar(int tipo, int pos) {
		
		espacio[pos] = tipo;
		
		mostrarCinta();
		
	}
	
	public synchronized void recoger(int pos, int tipo) {
		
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
		String s = "[";
		for(int i = 0; i < 3; i++) {
			s += espacio[i];
			if(i < 2)
				s += ", ";
		}
		System.out.println(s +"]");
	}
	
	public void mostrarRecogidos() {
		String s = "[";
		for(int i = 0; i < 3; i++) {
			s += recogidos[i];
			if(i < 2)
				s += ", ";
		}
		System.out.println(s + "]");
	}

}
