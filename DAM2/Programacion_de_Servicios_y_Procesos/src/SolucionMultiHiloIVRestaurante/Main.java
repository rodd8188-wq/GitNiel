package SolucionMultiHiloIVRestaurante;

public class Main {

	public static void main(String[] args) throws InterruptedException {

		Horno horno = new Horno(); // un único horno para todos

		Cocinero cocineroH = new Cocinero(horno, 'H'); // cocinero de hamburguesas
		Cocinero cocineroP = new Cocinero(horno, 'P'); // cocinero de pizzas

		Repartidor[] repartidores = { // los 4 repartidores
				new Repartidor("Juan", horno), new Repartidor("Paco", horno), new Repartidor("Manolo", horno),
				new Repartidor("Cristiano", horno) };

		cocineroH.start(); // arranca el cocinero de hamburguesas
		cocineroP.start(); // arranca el cocinero de pizzas
		for (Repartidor r : repartidores) { // recorre los repartidores
			r.start(); // arranca cada uno
		}

		cocineroH.join(); // espera a que acabe el cocinero de hamburguesas
		cocineroP.join(); // espera a que acabe el cocinero de pizzas
		for (Repartidor r : repartidores) { // recorre los repartidores
			r.join(); // espera a que acabe cada uno (así los totales son definitivos)
		}

		int totalP = 0; // pizzas repartidas en total
		int totalH = 0; // hamburguesas repartidas en total
		System.out.println("==========================================");
		for (Repartidor r : repartidores) { // recorre los repartidores
			System.out.println("El repartidor " + r.getName() + " ha repartido " + r.getP() + " pizzas y " + r.getH()
					+ " hamburguesas.");
			totalP += r.getP(); // suma pizzas
			totalH += r.getH(); // suma hamburguesas
		}
		System.out.println("==========================================");
		System.out.println("Pizzas cocinadas en total: " + cocineroP.getCocinadas());
		System.out.println("Hamburguesas cocinadas en total: " + cocineroH.getCocinadas());
		System.out.println("Pizzas repartidas en total: " + totalP);
		System.out.println("Hamburguesas repartidas en total: " + totalH);
	}
}

/*
 * La idea central
 * 
 * Tu código tenía la lógica de "esperar" repartida entre Cocinero, Repartidor y
 * Horno, y cada uno cerraba el cerrojo por su cuenta y a medias. Mi cambio
 * principal es que el Horno es el único que controla el acceso. Los cocineros y
 * repartidores solo le piden cosas ("dame un hueco", "dame comida") y él decide
 * cuándo esperar.
 * 
 * Horno
 * 
 * Todos los métodos que tocan el array son synchronized.
 * 
 * Antes: el cerrojo lo ponían desde fuera Cocinero y Repartidor, y solo
 * alrededor de media operación (buscar, pero no quitar). Por qué: si buscar y
 * quitar no son una sola operación atómica, dos repartidores pueden coger la
 * misma comida. Con synchronized en el método entero, mientras uno está dentro,
 * los demás esperan fuera.
 * 
 * reservar() espera con wait() si no hay hueco.
 * 
 * Antes: devolvía -1 y el cocinero hacía reservar(-1), lo que lanzaba
 * ArrayIndexOutOfBounds y mataba al hilo. Por qué: el enunciado dice que el
 * cocinero no empieza otra comida hasta que haya sitio. wait() lo duerme sin
 * gastar CPU y suelta el cerrojo para que los repartidores puedan vaciar el
 * horno. El while (en vez de if) es necesario: al despertar hay que volver a
 * comprobar si de verdad hay hueco, porque otro cocinero pudo cogerlo antes.
 * 
 * recoger() busca y quita la comida en el mismo método y devuelve qué ha
 * sacado.
 * 
 * Antes: el repartidor buscaba la posición dentro del synchronized, pero leía
 * el contenido y lo quitaba fuera. Por qué: eso causaba repartos duplicados y
 * pizzas contadas como hamburguesas. Ahora el repartidor recibe 'H' o 'P' y
 * cuenta exactamente lo que se llevó.
 * 
 * recoger() devuelve 'F' cuando no hay comida y no quedan cocineros activos.
 * 
 * Antes: un solo boolean terminado, que ponía a true el primer cocinero que
 * acababa. Por qué: así los repartidores paraban aunque el otro cocinero
 * siguiera trabajando y aunque quedara comida en el horno. El enunciado exige
 * las dos condiciones: cocineros acabados y horno vacío. Para eso uso el
 * contador cocinerosActivos.
 * 
 * notifyAll() en colocar, recoger y cocineroTermina.
 * 
 * Por qué: cada wait() necesita que alguien despierte al hilo. Al colocar
 * comida se despierta a los repartidores. Al quitarla se despierta a los
 * cocineros (hay hueco). Al terminar un cocinero se despierta a los
 * repartidores, que podrían estar esperando comida que ya no va a llegar. Sin
 * esto, se quedarían bloqueados para siempre.
 * 
 * Los wait()/notifyAll() están sobre el horno.
 * 
 * Antes: los tenías comentados, y tal como estaban habrían fallado, porque sin
 * indicar objeto se aplican al propio hilo y no al horno.
 * 
 * Quitado: cocinar() (el sleep ahora está en Cocinero),
 * getTerminado/setTerminado, repartir, mostrar con el truco del
 * replace("R","X") y los imports que no usabas. Menos código, menos fallos.
 * 
 * Cocinero Cocina sin tener el cerrojo. El sleep está fuera de los métodos
 * synchronized. Si durmiera dentro, el horno quedaría bloqueado mientras cocina
 * y los repartidores no podrían coger nada. Orden: reservar, cocinar, colocar.
 * Reservar antes de cocinar garantiza que hay sitio para lo que va a salir,
 * como pide el enunciado. Al terminar llama a cocineroTermina(). Antes ponía el
 * terminado global, con el problema descrito arriba. Quitado el catch
 * (Exception). Capturaba errores reales (como el -1) y los escondía. Ahora solo
 * capturo InterruptedException, que es la única excepción esperable. Repartidor
 * Un bucle simple: recoger() → contar → dormir. Antes hacía espera activa
 * (while(true) girando sin parar), que consumía el 100 % de CPU. Cuenta lo que
 * le devuelve recoger(). Ya no mira el horno por su cuenta. super(nombre) en el
 * constructor. Así getName() devuelve "Juan" y no Thread-3. El mensaje
 * "ha repartido" sale después del sleep. Antes salía antes, y el reparto aún no
 * había terminado. Quitado el resumen de dentro del hilo. Lo imprime Main. Main
 * start() y join() en vez de ExecutorService. Antes: usabas submit con objetos
 * que ya extienden Thread. El pool solo ejecutaba su run() dentro de otros
 * hilos, así que tus Cocinero y Repartidor no eran los hilos reales (por eso
 * los nombres salían como pool-1-thread-N). Además, shutdown() no espera a
 * nadie. Por qué join(): el programa principal espera a que todos acaben, y
 * solo entonces suma e imprime los totales. Sin eso, los números saldrían antes
 * de tiempo o incompletos.
 */
