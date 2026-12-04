package ec.edu.ups.crunchyroll.modelo;
import jakarta.persistence.*;
import java.util.*;
@Entity @Table(name="generos") public class Genero {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    public Long getId() {
        return id;
    }
    @Column(nullable=false) private String nombre;
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String value) {
        this.nombre=value;
    }
    public Genero() {
    }
    @Override public String toString() {
        return nombre;
    }
}
