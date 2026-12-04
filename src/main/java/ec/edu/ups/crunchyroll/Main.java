// paquete principal del programa
package ec.edu.ups.crunchyroll;

// importacion de las clases necesarias
import ec.edu.ups.crunchyroll.persistencia.JPAUtil;
import ec.edu.ups.crunchyroll.servicio.DatosIniciales;
import ec.edu.ups.crunchyroll.vista.VentanaPrincipal;
import javax.swing.*;

// clase principal del programa
public class Main {

    // metodo que inicia la ejecucion del programa
    public static void main(String[] args) {

        // ejecuta la interfaz grafica en el hilo de swing
        SwingUtilities.invokeLater(() -> {

            try {
                // inicializa la unidad de persistencia
                JPAUtil.iniciar();

                // carga los datos iniciales si es necesario
                DatosIniciales.cargar();

                // crea y muestra la ventana principal
                new VentanaPrincipal().setVisible(true);

            } catch (Exception e) {

                // muestra los detalles del error en la consola
                e.printStackTrace();

                // muestra un mensaje de error al usuario
                JOptionPane.showMessageDialog(
                    null,
                    "No se pudo iniciar: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );

                // cierra la fabrica de entitymanager
                JPAUtil.cerrar();
            }
        });
    }
}