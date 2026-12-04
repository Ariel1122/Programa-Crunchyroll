// paquete de servicios del programa
package ec.edu.ups.crunchyroll.servicio;

// importacion de las clases necesarias
import ec.edu.ups.crunchyroll.modelo.*;
import ec.edu.ups.crunchyroll.persistencia.JPAUtil;

// clase encargada de cargar los datos iniciales
public class DatosIniciales {

    // carga los registros iniciales en la base de datos
    public static void cargar() {
        JPAUtil.transaccion(em -> {

            // verifica si existen registros para evitar duplicar los datos iniciales
            if (em.createQuery("SELECT COUNT(g) FROM Genero g", Long.class)
                    .getSingleResult() > 0)
                return;

            // nombres de los generos iniciales
            String[] nombres = {
                "Acción", "Aventura", "Comedia", "Drama", "Fantasía"
            };

            // crea un arreglo para almacenar los generos
            Genero[] gs = new Genero[nombres.length];

            // crea y guarda cada genero
            for (int i = 0; i < gs.length; i++) {
                gs[i] = new Genero();
                gs[i].setNombre(nombres[i]);
                em.persist(gs[i]);
            }

         // estudios de animacion disponibles
            String[] estudios = {
                "Ufotable",
                "Toei Animation",
                "MAPPA",
                "Pierrot",
                "Bones",
                "Wit Studio",
                "Madhouse",
                "Otro"
            };

            // crea un arreglo para almacenar los estudios
            Estudio[] es = new Estudio[estudios.length];

            // crea y guarda cada estudio
            for (int i = 0; i < es.length; i++) {
                es[i] = new Estudio();
                es[i].setNombre(estudios[i]);
                em.persist(es[i]);
            }

            // titulos de las series iniciales
            String[] titulos = {
                "Demon Slayer", "One Piece", "Jujutsu Kaisen",
                "Naruto", "My Hero Academia", "Spy x Family",
                "Hunter x Hunter", "Black Clover", "Chainsaw Man",
                "Mob Psycho 100", "Dragon Ball Z", "Bleach",
                "Vinland Saga", "Death Note",
                "Fullmetal Alchemist: Brotherhood"
            };

            // anios de estreno de cada serie
            int[] anios = {
                2019, 1999, 2020, 2002, 2016, 2022, 2011, 2017,
                2022, 2016, 1989, 2004, 2019, 2006, 2009
            };

            // indices de los generos correspondientes a cada serie
            int[] g = {
                0, 1, 0, 0, 0, 2, 1, 4, 0, 2, 0, 0, 3, 3, 4
            };

            // indices de los estudios correspondientes a cada serie
            int[] e = {
                0, 1, 2, 3, 4, 5, 6, 3, 2, 4, 1, 3, 5, 6, 4
            };

            // recorre y crea cada una de las series
            for (int i = 0; i < titulos.length; i++) {

                // crea la serie y asigna sus atributos
                Serie s = new Serie();
                s.setTitulo(titulos[i]);
                s.setAnioEstreno(anios[i]);
               

                // relaciona la serie con su genero y estudio
                s.setGenero(gs[g[i]]);
                s.setEstudio(es[e[i]]);

                // crea la primera temporada de la serie
                Temporada t = new Temporada();
                t.setNumero(1);
                t.setTitulo("Temporada 1");

                // crea el primer episodio de la temporada
                Episodio ep = new Episodio();
                ep.setNumero(1);
                ep.setTitulo("Episodio 1");

                // relaciona el episodio con la temporada
                t.agregar(ep);

                // relaciona la temporada con la serie
                s.agregar(t);

                // guarda la serie y sus entidades relacionadas
                em.persist(s);
            }
        });
    }
}