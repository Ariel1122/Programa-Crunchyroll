// paquete de las entidades del programa
package ec.edu.ups.crunchyroll.modelo;

// importacion de las clases necesarias
import jakarta.persistence.*;
import java.util.*;

// entidad que representa los episodios de una temporada
@Entity
@Table(name="episodios")
public class Episodio {

    // identificador unico generado automaticamente
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // obtiene el identificador del episodio
    public Long getId() {
        return id;
    }

    // numero del episodio
    @Column(nullable=false)
    private int numero;

    // obtiene el numero del episodio
    public int getNumero() {
        return numero;
    }

    // modifica el numero del episodio
    public void setNumero(int value) {
        this.numero = value;
    }

    // titulo obligatorio del episodio
    @Column(nullable=false)
    private String titulo;

    // obtiene el titulo del episodio
    public String getTitulo() {
        return titulo;
    }

    // modifica el titulo del episodio
    public void setTitulo(String value) {
        this.titulo = value;
    }

    // relacion de varios episodios con una temporada
    @ManyToOne(optional=false)
    @JoinColumn(name="temporada_id", nullable=false)
    private Temporada temporada;

    // obtiene la temporada relacionada
    public Temporada getTemporada() {
        return temporada;
    }

    // asigna la temporada del episodio
    public void setTemporada(Temporada value) {
        this.temporada = value;
    }

    // constructor vacio requerido por jpa
    public Episodio() {
    }

    // devuelve el titulo como representacion del objeto
    @Override
    public String toString() {
        return titulo;
    }
}