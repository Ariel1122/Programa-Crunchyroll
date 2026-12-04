// paquete de las entidades del programa
package ec.edu.ups.crunchyroll.modelo;

// importacion de las clases necesarias
import jakarta.persistence.*;
import java.util.*;

// entidad principal que representa las series
@Entity
@Table(name="series")
public class Serie {

    // clave primaria generada automaticamente
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // obtiene el id de la serie
    public Long getId() {
        return id;
    }

    // titulo obligatorio de la serie
    @Column(nullable=false)
    private String titulo;

    // obtiene el titulo
    public String getTitulo() {
        return titulo;
    }

    // modifica el titulo
    public void setTitulo(String value) {
        this.titulo = value;
    }

    // anio de estreno de la serie
    @Column(nullable=false)
    private int anioEstreno;

    // obtiene el anio de estreno
    public int getAnioEstreno() {
        return anioEstreno;
    }

    // modifica el anio de estreno
    public void setAnioEstreno(int value) {
        this.anioEstreno = value;
    }


    // relacion de varias series con un genero
    @ManyToOne(optional=false)
    @JoinColumn(name="genero_id", nullable=false)
    private Genero genero;

    // obtiene el genero relacionado
    public Genero getGenero() {
        return genero;
    }

    // asigna el genero de la serie
    public void setGenero(Genero value) {
        this.genero = value;
    }

    // relacion de varias series con un estudio
    @ManyToOne(optional=false)
    @JoinColumn(name="estudio_id", nullable=false)
    private Estudio estudio;

    // obtiene el estudio relacionado
    public Estudio getEstudio() {
        return estudio;
    }

    // asigna el estudio de la serie
    public void setEstudio(Estudio value) {
        this.estudio = value;
    }

    // relacion de una serie con varias temporadas
    // propaga las operaciones y elimina temporadas desvinculadas
    @OneToMany(mappedBy="serie", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Temporada> temporadas = new ArrayList<>();

    // obtiene la lista de temporadas
    public List<Temporada> getTemporadas() {
        return temporadas;
    }

    // agrega una temporada y establece la relacion en ambos sentidos
    public void agregar(Temporada hijo) {
        temporadas.add(hijo);
        hijo.setSerie(this);
    }

    // constructor vacio requerido por jpa
    public Serie() {
    }

    // devuelve el titulo como representacion del objeto
    @Override
    public String toString() {
        return titulo;
    }
}