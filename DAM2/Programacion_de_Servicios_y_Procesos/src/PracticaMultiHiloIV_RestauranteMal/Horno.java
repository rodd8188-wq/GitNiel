package PracticaMultiHiloIV_RestauranteMal;

import java.util.Arrays;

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
	
	public void colocar(int pos, char esp) {
		
		espacio[pos] = esp;
		
	}
	
	public char getEspacio(int i) {
		return espacio[i];
	}
	
	public int comprobarHornoRecoger() {
		
		for(int i = 0; i < 5; i++) {
			if(espacio[i] == 'H' )
				return i;
			
		}
		for(int i = 0; i < 5; i++) {
			if(espacio[i] == 'P')
				return i;
		}
		
		return -1;
	}
	
	public int comprobarHorno() {
		
		for(int i = 0; i < 5; i++) {
			if(espacio[i] == 'X') {
				return i;
			}
		}
		return -1;
	}
	
	public void reservarEspacio(int pos) {
		espacio[pos] = 'R';
		//mostrarHorno();
	}
	
	public synchronized void recoger() {
		
		for(int i = 0; i < 5; i++) {
			if(espacio[i] == 0) {
				
			}
		}
		
	}
	
	public String mostrarHorno() {
		return Arrays.toString(espacio);
	}
	
}
