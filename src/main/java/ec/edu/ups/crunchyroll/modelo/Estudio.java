// paquete de las entidades del programa
package ec.edu.ups.crunchyroll.modelo;

// importacion de las clases necesarias
import jakarta.persistence.*;
import java.util.*;

// entidad que representa los estudios de animacion
@Entity
@Table(name="estudios")
public class Estudio {

    // clave primaria generada automaticamente
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // obtiene el id del estudio
    public Long getId() {
        return id;
    }

    // nombre obligatorio del estudio
    @Column(nullable=false)
    private String nombre;

    // obtiene el nombre del estudio
    public String getNombre() {
        return nombre;
    }

    // modifica el nombre del estudio
    public void setNombre(String value) {
        this.nombre = value;
    }

    // constructor vacio requerido por jpa
    public Estudio() {
    }

    // devuelve el nombre del estudio como texto
    @Override
    public String toString() {
        return nombre;
    }
}