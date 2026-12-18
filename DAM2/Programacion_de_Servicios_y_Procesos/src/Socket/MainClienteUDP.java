package Socket;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class MainClienteUDP {

	public static void main(String[] args) throws Exception{
		
		InetAddress destino = InetAddress.getLocalHost();
		int port = 12345;		// Puerto a enviar el datagrama
		byte[] bufer = new byte[1024];
		
		String saludo = "Enviando Saludos !!";
		byte[] mensaje = saludo.getBytes();
		
		// Construir el datagrama a enviar
		DatagramPacket envio = new DatagramPacket
				(mensaje, mensaje.length, destino, port);
		DatagramSocket socket = new DatagramSocket();	// Puerto local
		
		System.out.println("Enviando Datagrama de longitud: " + mensaje.length);
		
		System.out.println("Host destino: " + destino.getHostName());
		System.out.println("IP Destino: " + destino.getHostAddress());
		System.out.println("Puerto local del socket: " + socket.getLocalPort());
		System.out.println("Puerto al que envio: " + envio.getPort());
		
		// Enviar el datagrama
		socket.send(envio);
		
		DatagramPacket respuestaRecibida = new DatagramPacket(bufer, bufer.length);
		socket.receive(respuestaRecibida);
		int bytesRecibidos = respuestaRecibida.getLength();
		String respuesta = new String(respuestaRecibida.getData());
		
		System.out.println("Contenido del paquete; " + respuesta);
		
		socket.close();
		
	}

}
