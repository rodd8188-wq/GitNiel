package Socket;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class MainServidorUDP {

	public static void main(String[] args) throws Exception{
		
		byte[] bufer = new byte[1024]; //bufer para recibir el datagrama
		
		// Asociar el socket al puerto 12345
		DatagramSocket socket = new DatagramSocket(12345);
		
		// Esperar al diagrama
		System.out.println("Esperando diagrama.....");
		
		// Vacio solo defino el tamaño de lo que se envia
		DatagramPacket recibo = new DatagramPacket(bufer, bufer.length);
		
		// Obtener el string
		String paquete1 = new String(recibo.getData());
		
		
		// Visualizar la informacion
		System.out.println("Contenido del Paquete INI: " + paquete1.trim());
		
		// Recibo el datagrama
		socket.receive(recibo);
		// Obtener el numero de bytes
		int bytesRecibidos = recibo.getLength();
		// Obtener el String
		String paquete = new String(recibo.getData());
		
		// Visualizar la informacion
		System.out.println("Numero de Bytes recibidos: " + bytesRecibidos);
		System.out.println("Contenido del Paquete: " + paquete.trim());
		System.out.println("Puerto origen del mensaje: " + recibo.getPort());
		System.out.println("IP de origen: " + recibo.getAddress());
		System.out.println("Puerto destino del mensaje: " + socket.getLocalPort());
		
		String mensajeEnviar = "recibo gracias";
		
		DatagramPacket enviar = new DatagramPacket(mensajeEnviar.getBytes(), mensajeEnviar.length(), recibo.getAddress(), recibo.getPort());
		socket.send(enviar);
		
		socket.close();
	}

}
