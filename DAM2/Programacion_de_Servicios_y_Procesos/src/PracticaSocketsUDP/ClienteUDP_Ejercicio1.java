package PracticaSocketsUDP;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class ClienteUDP_Ejercicio1 {

public static void main(String[] args) throws Exception{
		
		InetAddress destino = InetAddress.getLocalHost();
		int port = 12345;
		byte[] bufer = new byte[1024];
		
		System.out.print("Mensaje a enviar: ");
		Scanner sc = new Scanner(System.in);
		
		String saludo = sc.nextLine();
		byte[] mensaje = saludo.getBytes();
		
		// Construir el datagrama a enviar
		DatagramPacket envio = new DatagramPacket(mensaje, mensaje.length, destino, port);
		DatagramSocket socket = new DatagramSocket();	// Puerto local
		
		// Enviar el datagrama
		socket.send(envio);
		System.out.println("IP: " + destino + "\nPort: " + port);
		
		DatagramPacket respuestaRecibida = new DatagramPacket(bufer, bufer.length);
		socket.receive(respuestaRecibida);
		String respuesta = new String(respuestaRecibida.getData());
		
		System.out.println("[Contenido del paquete recibido] " + respuesta);
		socket.close();
		
	}

}
