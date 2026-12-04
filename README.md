# Programa Crunchyroll

Proyecto académico de Persistencia de Datos: Java 21, Maven, JPA/Hibernate, H2 y Swing.

## Ejecutar en Eclipse

1. Instalar JDK 21 y usar Eclipse con soporte Maven (m2e).
2. Descomprimir el ZIP. En Eclipse: File > Import > Maven > Existing Maven Projects. Seleccionar la carpeta que contiene `pom.xml` y pulsar Finish.
3. Clic derecho en el proyecto > Maven > Update Project. Maven descarga Hibernate y H2 automáticamente; para la primera descarga se requiere Internet si no están en la caché local.
4. Abrir `src/main/java/ec/edu/ups/crunchyroll/Main.java` > Run As > Java Application. No se necesita PostgreSQL, pgAdmin, un servidor externo ni variables de entorno.

El artefacto Maven se llama `Programa-Crunchyroll`. El título de la aplicación es Programa Crunchyroll.

## Base de datos

H2 funciona en modo archivo integrado: `jdbc:h2:file:./crunchyroll`. Crea automáticamente el archivo `crunchyroll.mv.db` en el directorio de trabajo de la aplicación (normalmente la carpeta del proyecto en Eclipse). La unidad de persistencia sigue siendo `crunchyrollPU` y Hibernate usa `update` para conservar los datos entre ejecuciones. El usuario local de demostración es `sa` con contraseña vacía; no es una configuración para producción.

En la primera ejecución, Hibernate crea las cinco tablas y `DatosIniciales.cargar()` inserta 15 series académicas de ejemplo en la base nueva. En las siguientes ejecuciones no vuelve a sembrar los registros si ya existen géneros. No es necesario crear tablas manualmente.

Mantener el mismo directorio de trabajo al reiniciar. Para respaldar los datos locales, cerrar el programa y copiar `crunchyroll.mv.db` a un lugar seguro. El archivo de datos se excluye de Git; cada persona que clone el repositorio tendrá su propia base con los datos de ejemplo. No ejecutar dos instancias simultáneas sobre el mismo archivo.

La versión anterior con PostgreSQL no se modifica. Sus registros personalizados no se migran automáticamente a H2.

## Funciones

- CRUD de Serie: título, año, estado, género y estudio. Seleccionar una fila para editar o eliminar.
- Tres consultas JPQL: por género, por estudio y conteo por género.
- Búsqueda por título, orden A-Z y paginación fija de 5 registros.
- Cinco entidades: Serie, Genero, Estudio, Temporada y Episodio. Eliminar una serie elimina sus temporadas y episodios asociados.

## Código

`modelo`: entidades; `persistencia`: fábrica y transacciones; `dao`: CRUD y JPQL; `servicio`: datos iniciales; `vista`: Swing; `Main`: arranque. `diagrama.puml` contiene las relaciones.

Los datos son ilustrativos, no un catálogo oficial. Antes de la exposición, verificar las cuatro operaciones CRUD, las consultas y la persistencia cerrando y volviendo a abrir el programa.
