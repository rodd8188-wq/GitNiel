package PracticaMultiHiloIVRestaurante;

import java.util.Arrays;
import java.util.Iterator;

public class Horno {
	
	private boolean terminado = false;
	///private char[] espacio = {'X', 'X', 'X'};
	private char[] espacio = {'X', 'X', 'X', 'X', 'X'};
	
	public Horno() {
		
	}
	
	public int aleatorio(int min, int max) {
		return (int)(Math.random()*(max-min+1))+min;
	}
	
	public void cocinar(char tipo, int pos) {
		
		try {
			
			if(tipo == 'H') {
				System.out.println("Preparando una hamburguesa...");
				///System.out.println(tipo + " - " + (pos+1));
				Thread.sleep(aleatorio(0, 300));
			}
			else {
				System.out.println("Preparando una pizza...");
				///System.out.println(tipo + " - " + (pos+1));
				Thread.sleep(aleatorio(0, 200));
			}
			
			
		} catch (InterruptedException e) {
			System.out.println("ERROR: " + e.getMessage());
		}
		
		// Colocar
		
		espacio[pos] = tipo;
		
		// Cocinada
		
		String linea = "";
		
		if(tipo == 'H') {
			linea += "Hamburguesa preparada para reparto. ";
		}
		else {
			linea += "Pizza preparada para reparto. ";
		}
		
		System.out.println(linea + mostrar());
		
	}
	
	public void repartir(int pos) {
		
		char tipo = espacio[pos];
		
		espacio[pos] = 'X';
		
		String s = "El repartidor " + Thread.currentThread().getName() + " ha repartido una";
		
		if(tipo == 'H')
			System.out.println(s + " hamburguesa.");
		else
			System.out.println(s + " pizza.");
	}
	
	public int primeraPosicionLLena() {
		
		for(int i=0; i<espacio.length; i++) {
			if(espacio[i] == 'H')
				return i;
		}
		for(int i=0; i<espacio.length; i++) {
			if(espacio[i] == 'P')
				return i;
		}
		
		return -1;
	}
	
	public int primeraPosicionVacia() {
		
		for(int i=0; i<espacio.length; i++) {
			if(espacio[i] == 'X')
				return i;
		}
		
		return -1;
	}
	
	public String mostrar() {
		return Arrays.toString(espacio).replace("R", "X");
	}
	
	public void reservar(int pos) {
		espacio[pos] = 'R';
	}
	
	public boolean getTerminado() {
		return terminado;
	}
	
	public void setTerminado(boolean b) {
		terminado = b;
	}
	
	public char getEspacio(int pos) {
		return espacio[pos];
	}
	
	
}
