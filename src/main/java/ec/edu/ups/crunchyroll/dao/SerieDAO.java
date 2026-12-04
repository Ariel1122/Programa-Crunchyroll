// paquete de acceso a datos
package ec.edu.ups.crunchyroll.dao;

// importacion de las clases necesarias
import ec.edu.ups.crunchyroll.modelo.*;
import ec.edu.ups.crunchyroll.persistencia.JPAUtil;
import jakarta.persistence.*;
import java.util.*;

// clase encargada de las operaciones crud
public class SerieDAO {

    // registra una nueva serie
    public void crear(Serie s) {
        JPAUtil.transaccion(em -> {

            // establece las relaciones de la serie
            vincular(em, s);

            // guarda la serie en la base de datos
            em.persist(s);
        });
    }

    // busca una serie por su id
    public Serie buscar(Long id) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.find(Serie.class, id);
        }
    }

    // lista todas las series ordenadas por id
    public List<Serie> listar() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                "SELECT s FROM Serie s ORDER BY s.id",
                Serie.class
            ).getResultList();
        }
    }

    // actualiza una serie existente
    public void actualizar(Long id, Serie datos) {
        JPAUtil.transaccion(em -> {

            // recupera la serie mediante su id
            Serie s = em.find(Serie.class, id);

            // verifica que la serie exista
            if (s == null)
                throw new IllegalArgumentException("Serie inexistente");

            // modifica los datos de la serie
            s.setTitulo(datos.getTitulo());
            s.setAnioEstreno(datos.getAnioEstreno());
 

            // actualiza el genero y estudio relacionados
            s.setGenero(em.getReference(Genero.class, datos.getGenero().getId()));
            s.setEstudio(em.getReference(Estudio.class, datos.getEstudio().getId()));
        });
    }

    // elimina una serie de la base de datos
    public void eliminar(Long id) {
        JPAUtil.transaccion(em -> {

            // busca la serie que se desea eliminar
            Serie s = em.find(Serie.class, id);

            // elimina la serie si existe
            if (s != null)
                em.remove(s);
        });
    }

    // relaciona la serie con su genero y estudio
    private void vincular(EntityManager em, Serie s) {
        s.setGenero(em.getReference(Genero.class, s.getGenero().getId()));
        s.setEstudio(em.getReference(Estudio.class, s.getEstudio().getId()));
    }

    // consulta los registros de cualquier entidad del modelo
    public <T> List<T> catalogo(Class<T> tipo) {
        try (EntityManager em = JPAUtil.getEntityManager()) {

            // ejecuta una consulta jpql generica
            return em.createQuery(
                "SELECT x FROM " + tipo.getSimpleName() + " x ORDER BY x.id",
                tipo
            ).getResultList();
        }
    }
}
