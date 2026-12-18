package PracticaSocketsUDP;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class ServidorUDP_Ejercicio1 {

	public static void main(String[] args) throws Exception{
		
		byte[] bufer = new byte[1024];
		
		DatagramSocket socket = new DatagramSocket(12345);
		
		System.out.println("[Esperando al mensaje...]");
		
		DatagramPacket recibo = new DatagramPacket(bufer, bufer.length);
		String paqueteBufer = new String(recibo.getData());
		
		System.out.println("Contenido en el bufer: " + paqueteBufer.trim());
		
		socket.receive(recibo);
		String paqueteRecibido = new String(recibo.getData());
		String paqueteEnviar = paqueteRecibido.toUpperCase();
		
		System.out.println("[Contenido del paquete recibido] " + paqueteRecibido);
		
		System.out.println("[Mayusculas] " + paqueteEnviar);
		
		DatagramPacket enviar = new DatagramPacket(
				paqueteEnviar.getBytes(), 
				paqueteEnviar.length(), 
				recibo.getAddress(), 
				recibo.getPort());
		
		socket.send(enviar);
		System.out.println("[Mensaje enviado]");
	}

}
