// paquete de acceso a datos
package ec.edu.ups.crunchyroll.dao;

// importacion de las clases necesarias
import ec.edu.ups.crunchyroll.modelo.*;
import ec.edu.ups.crunchyroll.persistencia.JPAUtil;
import jakarta.persistence.*;
import java.util.*;

// clase encargada de realizar las consultas jpql
public class ConsultasDAO {

    // consulta las series de un genero y las ordena por titulo
    public List<Serie> porGenero(String g) {

        // obtiene el entitymanager y lo cierra al finalizar
        try (EntityManager em = JPAUtil.getEntityManager()) {

            return em.createQuery(
                "SELECT s FROM Serie s WHERE s.genero.nombre=:genero ORDER BY s.titulo",
                Serie.class
            )
            .setParameter("genero", g)
            .getResultList();
        }
    }

    // consulta las series de un estudio y las ordena por año descendente
    public List<Serie> porEstudio(String e) {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            return em.createQuery(
                "SELECT s FROM Serie s JOIN s.estudio e WHERE e.nombre=:estudio ORDER BY s.anioEstreno DESC",
                Serie.class
            )
            .setParameter("estudio", e)
            .getResultList();
        }
    }

    // agrupa y cuenta las series registradas por genero
    public List<Object[]> cantidadPorGenero() {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            return em.createQuery(
                "SELECT g.nombre, COUNT(s) FROM Serie s JOIN s.genero g GROUP BY g.id,g.nombre ORDER BY COUNT(s) DESC",
                Object[].class
            )
            .getResultList();
        }
    }

    // realiza la busqueda con filtrado ordenamiento y paginacion
    public List<Serie> buscarPaginado(String titulo, int pagina) {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            // filtra por titulo y ordena de forma ascendente
            return em.createQuery(
                "SELECT s FROM Serie s WHERE LOWER(s.titulo) LIKE LOWER(:titulo) ORDER BY s.titulo ASC, s.id ASC",
                Serie.class
            )

            // permite buscar coincidencias parciales
            .setParameter("titulo", "%" + titulo + "%")

            // establece la posicion inicial de la pagina
            .setFirstResult(pagina * 5)

            // limita los resultados a cinco registros por pagina
            .setMaxResults(5)

            // devuelve la lista de resultados
            .getResultList();
        }
    }

    // cuenta las series que coinciden con el filtro de busqueda
    public long contar(String titulo) {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            return em.createQuery(
                "SELECT COUNT(s) FROM Serie s WHERE LOWER(s.titulo) LIKE LOWER(:titulo)",
                Long.class
            )
            .setParameter("titulo", "%" + titulo + "%")

            // devuelve el total de registros encontrados
            .getSingleResult();
        }
    }
}