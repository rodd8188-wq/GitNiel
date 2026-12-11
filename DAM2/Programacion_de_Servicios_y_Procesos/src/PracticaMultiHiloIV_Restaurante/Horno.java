package PracticaMultiHiloIV_Restaurante;

public class Horno {
	
	char[] espacio = new char[5];
	int temperatura = 200;
	
	public Horno () {
		hornoVacio();
	}
	
	public void hornoVacio() {
		for(int i = 0; i < 5; i++)
			espacio[i] = 'X';
	}
	
	public synchronized void colocar(int pos, char esp) {
		
		espacio[pos] = esp;
		
	}
	
	public synchronized int comprobarHorno() {
		
		for(int i = 0; i < 5; i++) {
			
			if(espacio[i] == 'X') {
				//reservarEspacio(i);
				return i;
			}
		}
		
		return -1;
	}
	
	public void reservarEspacio(int pos) {
		espacio[pos] = 'R';
		
	}
	
	public synchronized void recoger() {
		
		for(int i = 0; i < 5; i++) {
			if(espacio[i] == 0) {
				
			}
		}
		
	}
	
	public String mostrarHorno() {
		String s = "[";
		for(int i = 0; i < 5; i++) {
			s += espacio[i];
			if(i < 4)
				s += ", ";
		}
		return s + "]";
	}
	
}
