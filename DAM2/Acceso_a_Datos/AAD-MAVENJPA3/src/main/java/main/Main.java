package main;

import model.*;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class Main {

	private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

	public static void main(String[] args) {

		LOG_HIBERNATE.setLevel(Level.SEVERE);
		EntityManagerFactory emf = Persistence.createEntityManagerFactory("clasePU");
		EntityManager em = emf.createEntityManager();
		try {
			
			
			//listadoNombresPaises(em);
			
			//insertarContinente(em, "Narnia");
			
			borrarContinente(em, "Asia");
			
			listadoNombresContinentes(em);
			
			//borrarRegion(em, "Region de la Pradera");
			
			
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
		em.close();
		emf.close();

	} // main

	public static void listadoNombresPaises(EntityManager em) {
		String jpql = "SELECT pais.name FROM Countries pais";
		List<String> listaNombres = em.createQuery(jpql, String.class).getResultList();
		System.out.println("--- Nombres de todos los paises ---");
		for (String nombre : listaNombres) {
			System.out.println(nombre);
		}
		System.out.println("Total de paises: " + listaNombres.size());
	}
	
	public static void listadoNombresContinentes(EntityManager em) {
		String jpql = "SELECT continents.name FROM Continents continents";
		List<String> listaNombres = em.createQuery(jpql, String.class).getResultList();
		System.out.println("--- Nombres de todos los continentes ---");
		for (String nombre : listaNombres) {
			System.out.println(nombre);
		}
		System.out.println("Total de continentes: " + listaNombres.size());
	}

	public static void verIdiomas(EntityManager em, String pais) {
		String jpql = "FROM Countries WHERE name = :pais";
		List<Countries> listaPaises = em.createQuery(jpql, Countries.class).setParameter("pais", pais).getResultList();
		if (listaPaises.isEmpty())
			System.out.println("No existe ese país");
		else if (listaPaises.size() != 1)
			System.out.println("Hay mas de un país con el mismo nombre");
		else {
			Countries miPais = (Countries) listaPaises.get(0);
			Set<CountryLanguages> listaIdiomas = miPais.getCountryLanguageses();
			if (listaIdiomas.size() != 0) {
				System.out.println("--- Idiomas de " + pais + " ---");
				for (CountryLanguages fila : listaIdiomas)
					System.out.println(fila.getLanguages().getLanguage());
			} else
				System.out.println("No hay idiomas para " + pais);
		}
	}
	
	private static void paisesDeUnContinente(EntityManager em, String continente) {
		String jpql = "SELECT c FROM Countries c "
				+ "JOIN c.regions r "
				+ "JOIN r.continents co "
				+ "WHERE co.name = :continente "
				+ "ORDER BY c.name";
		List<Countries> paises = em.createQuery(jpql, Countries.class).setParameter("continente", continente)
				.getResultList();
		System.out.println("--- Paises de " + continente + " ---");
		for (Countries pais : paises) {
			System.out.println(pais.getName());
		}
	}
	
	private static void insertarContinente(EntityManager em, String continente) {
		
		EntityTransaction tx = em.getTransaction();
		
		try {
			
			tx.begin();
			
			Continents c = new Continents(continente);
			
			em.persist(c);
			
			//em.flush();
			
			tx.commit();
			
			System.out.printf("Continente %s insertado con exito\n",continente);
			
		} catch (Exception e) {
			
			tx.rollback();
			System.out.println("ERROR: " + e.getMessage());
		}
		
	}
	
	public static void insertarRegion(EntityManager em, String continente, String region) {

		 EntityTransaction tx = em.getTransaction();

		 String jpql1 = "FROM Continents WHERE name = :continente";

		 try {

			 tx.begin();
	
			 Continents c = em.createQuery(jpql1, Continents.class)
					 .setParameter("continente", continente)
					 .getSingleResult();
	
			 Regions r = new Regions(c, region);	 
	
			 //PARA CREAR NUEVOS REGISTROS
	
			 em.persist(r);
	
			 System.out.println("ID: " + r.getRegionId());
	
			 tx.commit();

		 } catch (Exception e) {
			 tx.rollback();
			 System.out.println("ERROR: " + e.getMessage());
		 }

	 }
	
	private static void insertarEstadistica(EntityManager em, String pais, int anno, int poblacion, long pib) {
		
		EntityTransaction tx = em.getTransaction();
		String jpql1 = "FROM Contries WHERE name = :pais";
		
		try {
			
			tx.begin();
			Countries c = em.createQuery(jpql1, Countries.class)
					.setParameter("pais", pais)
					.getSingleResult();
			CountryStatsId id = new CountryStatsId(c.getCountryId(), anno);
			CountryStats e = new CountryStats(id, c, poblacion, pib);
			
			em.persist(e);
			
			tx.commit();
			
			System.out.println("Grabación realizad con exito");
			
		} catch (Exception e) {
			tx.rollback();
			System.out.println("ERROR: " + e.getMessage());
			
		}
	}
	
	
	public static void borrarRegion (EntityManager em, String region) {
		
		EntityTransaction tx = em.getTransaction();
		
		String jpql = "FROM Regions WHERE name = :region";
		
		try {
			
			tx.begin();
			Regions r = em.createQuery(jpql, Regions.class)
					.setParameter("region", region)
					.getSingleResult();
			em.remove(r);
			tx.commit();
			
			System.out.println("Registro eliminado");
			
		} catch (Exception e) {
			tx.rollback();
			System.out.println("ERROR: " + e.getMessage());
		}
		
		
	}
	
	public static void borrarContinente (EntityManager em, String continente) {
		
		EntityTransaction tx = em.getTransaction();
		
		String jpql1 = "FROM Continents WHERE name = :continente";
		String jpql2 = "FROM Regions WHERE continents = :continente";
		String jpql3 = "FROM Countries WHERE regions = :region";
		String jpql4 = "FROM CountryLanguages WHERE countries = :pais";
		String jpql5 = "FROM CountryStats WHERE countries = :pais";
		
		try {
			
			tx.begin();
			
			Continents c = em.createQuery(jpql1, Continents.class).setParameter("continente", continente).getSingleResult();
			
			List<Regions> regiones = em.createQuery(jpql2, Regions.class).setParameter("continente", c).getResultList();
			
			for(Regions region: regiones) {
				List<Countries> paises = em.createQuery(jpql3, Countries.class).setParameter("region", region).getResultList();
				
				for(Countries p: paises) {
					List<CountryLanguages> countryLanguages = em.createQuery(jpql4, CountryLanguages.class).setParameter("pais", p).getResultList();
					
					List<CountryStats> countryStats = em.createQuery(jpql5, CountryStats.class).setParameter("pais", p).getResultList();
					
					for(CountryStats cs: countryStats) {
							
						em.remove(cs);
					}
					
					for(CountryLanguages cl: countryLanguages) {
						
						
						em.remove(cl);
					}
					
					
					em.remove(p);
				}
				
				em.remove(region);
			}
			
			em.remove(c);
			
			tx.commit();
			
			System.out.println("Registro eliminado");
			
		} catch (Exception e) {
			tx.rollback();
			System.out.print("ERROR: ");
			e.printStackTrace();
			System.out.println();
		}
		
		
		
		
	}
	

} // class
