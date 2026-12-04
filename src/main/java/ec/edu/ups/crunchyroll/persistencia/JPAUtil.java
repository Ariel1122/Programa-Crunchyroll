// paquete encargado de la persistencia de datos
package ec.edu.ups.crunchyroll.persistencia;

// importacion de las clases necesarias
import jakarta.persistence.*;
import java.util.function.Consumer;

// clase encargada de administrar la persistencia y las transacciones
public final class JPAUtil {

    // fabrica encargada de crear instancias de entitymanager
    private static EntityManagerFactory emf;

    // inicializa la unidad de persistencia
    public static void iniciar() {
        emf = Persistence.createEntityManagerFactory("crunchyrollPU");
    }

    // crea y devuelve un nuevo entitymanager
    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    // administra las transacciones de la base de datos
    public static void transaccion(Consumer<EntityManager> accion) {

        // obtiene el entitymanager y lo cierra al finalizar
        try (EntityManager em = getEntityManager()) {
            try {

                // inicia la transaccion
                em.getTransaction().begin();

                // ejecuta la operacion de persistencia
                accion.accept(em);

                // confirma los cambios en la base de datos
                em.getTransaction().commit();

            } catch (RuntimeException e) {

                // verifica si la transaccion sigue activa
                if (em.getTransaction().isActive()) {

                    // revierte los cambios no confirmados
                    em.getTransaction().rollback();
                }

                // propaga el error para su posterior manejo
                throw e;
            }
        }
    }

    // cierra la fabrica de entitymanager
    public static void cerrar() {

        // verifica que la fabrica exista y se encuentre abierta
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}