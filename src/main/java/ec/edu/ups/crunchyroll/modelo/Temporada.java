
// paquete de las entidades del programa
package ec.edu.ups.crunchyroll.modelo;

// importacion de las clases necesarias
import jakarta.persistence.*;
import java.util.*;

// entidad que representa las temporadas de una serie
@Entity
@Table(name="temporadas")
public class Temporada {

    // clave primaria generada automaticamente
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // obtiene el id de la temporada
    public Long getId() {
        return id;
    }

    // numero obligatorio de la temporada
    @Column(nullable=false)
    private int numero;

    // obtiene el numero de la temporada
    public int getNumero() {
        return numero;
    }

    // modifica el numero de la temporada
    public void setNumero(int value) {
        this.numero = value;
    }

    // titulo obligatorio de la temporada
    @Column(nullable=false)
    private String titulo;

    // obtiene el titulo de la temporada
    public String getTitulo() {
        return titulo;
    }

    // modifica el titulo de la temporada
    public void setTitulo(String value) {
        this.titulo = value;
    }

    // relacion de varias temporadas con una serie
    @ManyToOne(optional=false)
    @JoinColumn(name="serie_id", nullable=false)
    private Serie serie;

    // obtiene la serie relacionada
    public Serie getSerie() {
        return serie;
    }

    // asigna la serie a la temporada
    public void setSerie(Serie value) {
        this.serie = value;
    }

    // relacion de una temporada con varios episodios
    // propaga las operaciones y elimina episodios desvinculados
    @OneToMany(mappedBy="temporada", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Episodio> episodios = new ArrayList<>();

    // obtiene la lista de episodios
    public List<Episodio> getEpisodios() {
        return episodios;
    }

    // agrega un episodio y establece la relacion en ambos sentidos
    public void agregar(Episodio hijo) {
        episodios.add(hijo);
        hijo.setTemporada(this);
    }

    // constructor vacio requerido por jpa
    public Temporada() {
    }

    // devuelve el titulo como representacion del objeto
    @Override
    public String toString() {
        return titulo;
    }
}