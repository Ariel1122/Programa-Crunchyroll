// paquete encargado de la interfaz grafica
package ec.edu.ups.crunchyroll.vista;

// importacion de las clases necesarias
import ec.edu.ups.crunchyroll.modelo.*;
import ec.edu.ups.crunchyroll.dao.*;
import ec.edu.ups.crunchyroll.persistencia.JPAUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

// clase encargada de la ventana principal del programa
public class VentanaPrincipal extends JFrame {

    // objetos para acceder a los datos y realizar consultas
    private final SerieDAO dao = new SerieDAO();
    private final ConsultasDAO consultas = new ConsultasDAO();

    // campos de texto del formulario
    private final JTextField titulo = new JTextField(20),
    	    anio = new JTextField(6);

    // listas desplegables de genero y estudio
    private final JComboBox<Genero> genero = new JComboBox<>();
    private final JComboBox<Estudio> estudio = new JComboBox<>();

    // tablas para mostrar los registros y consultas
    private final JTable tabla = new JTable(),
        resultados = new JTable(),
        busqueda = new JTable();

    // identificador de la serie seleccionada
    private Long seleccionado;

    // componentes de filtrado y paginacion
    private final JTextField filtro = new JTextField(18);
    private final JLabel paginaLabel = new JLabel();
    private int pagina = 0;

    // botones de navegacion entre paginas
    private final JButton anterior = new JButton("Anterior"),
        siguiente = new JButton("Siguiente");

    // constructor de la ventana principal
    public VentanaPrincipal() {

        // configura el titulo y dimensiones de la ventana
        super("Programa Crunchyroll | Catálogo académico");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // cierra la unidad de persistencia al cerrar la ventana
        addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                JPAUtil.cerrar();
            }
        });

        // carga los generos y estudios en las listas desplegables
        dao.catalogo(Genero.class).forEach(genero::addItem);
        dao.catalogo(Estudio.class).forEach(estudio::addItem);

        // crea las tres pestanas del programa
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Series / CRUD", crud());
        tabs.addTab("Consultas JPQL", jpql());
        tabs.addTab("Búsqueda avanzada", avanzada());
        add(tabs);

        // actualiza la busqueda al ingresar en la tercera pestana
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 2)
                seguro(() -> {
                    pagina = 0;
                    refrescarBusqueda();
                });
        });

        // carga los registros en las tablas
        refrescar();
        refrescarBusqueda();
    }

    // ejecuta una accion y controla los posibles errores
    private void seguro(Runnable r) {
        try {
            r.run();
        } catch (Exception e) {

            // muestra el error en la consola
            e.printStackTrace();

            // muestra un mensaje de error al usuario
            JOptionPane.showMessageDialog(
                this, e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // crea un boton y asigna una accion
    private JButton boton(String texto, Runnable r) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> seguro(r));
        return b;
    }

    // crea un panel con margenes y distribucion de componentes
    private JPanel panel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return p;
    }

    // agrega una etiqueta y un componente al formulario
    private void campo(JPanel p, String texto, JComponent c) {
        p.add(new JLabel(texto));
        p.add(c);
    }

    // crea la pestana de operaciones crud
    private JPanel crud() {

        // crea los paneles del formulario y los botones
        JPanel p = panel(),
            arriba = new JPanel(new BorderLayout()),
            form = new JPanel(new GridLayout(0, 4, 8, 8)),
            acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // agrega los campos del formulario
        campo(form, "Título", titulo);
        campo(form, "Año", anio);
        campo(form, "Género", genero);
        campo(form, "Estudio", estudio);

        arriba.add(form, BorderLayout.CENTER);

        // registra una nueva serie
        acciones.add(boton("Registrar", () -> {
            dao.crear(datos());
            limpiar();
            refrescar();
        }));

        // actualiza la serie seleccionada
        acciones.add(boton("Actualizar", () -> {
            exigirSeleccion();
            dao.actualizar(seleccionado, datos());
            limpiar();
            refrescar();
        }));

        // elimina la serie seleccionada
        acciones.add(boton("Eliminar", () -> {
            exigirSeleccion();

            // solicita confirmacion antes de eliminar
            if (JOptionPane.showConfirmDialog(
                    this,
                    "¿Eliminar la serie y sus temporadas y episodios?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.PLAIN_MESSAGE
                ) == JOptionPane.YES_OPTION) {

                dao.eliminar(seleccionado);
                limpiar();
                refrescar();
            }
        }));

        // botones para limpiar y consultar los registros
        acciones.add(boton("Limpiar", this::limpiar));
        

        // organiza los componentes del panel crud
        arriba.add(acciones, BorderLayout.SOUTH);
        p.add(arriba, BorderLayout.NORTH);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);

        // permite seleccionar una sola serie de la tabla
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // carga los datos de la serie seleccionada
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0)
                seguro(() -> cargar(
                    (Long) tabla.getValueAt(tabla.getSelectedRow(), 0)
                ));
        });

        return p;
    }

    // verifica que exista una serie seleccionada
    private void exigirSeleccion() {
        if (seleccionado == null)
            throw new IllegalArgumentException(
                "Selecciona una serie en la tabla"
            );
    }

 // obtiene y valida los datos ingresados en el formulario
    private Serie datos() {

        // crea un objeto de la entidad serie
        Serie s = new Serie();

        // verifica que el titulo no este vacio
        if (titulo.getText().isBlank())
            throw new IllegalArgumentException("Título obligatorio");

        // convierte el anio ingresado en un numero entero
        int a = Integer.parseInt(anio.getText().trim());

        // valida el rango permitido para el anio
        if (a < 1900 || a > 2100)
            throw new IllegalArgumentException("Año fuera de rango");

        // asigna los datos del formulario
        s.setTitulo(titulo.getText().trim());
        s.setAnioEstreno(a);

        // asigna el genero y estudio seleccionados
        s.setGenero((Genero) genero.getSelectedItem());
        s.setEstudio((Estudio) estudio.getSelectedItem());

        return s;
    }

    // selecciona un elemento de una lista segun una condicion
    private <T> void elegir(
            JComboBox<T> combo,
            java.util.function.Predicate<T> prueba) {

        // recorre los elementos de la lista
        for (int i = 0; i < combo.getItemCount(); i++)
            if (prueba.test(combo.getItemAt(i))) {

                // selecciona el elemento que cumple la condicion
                combo.setSelectedIndex(i);
                return;
            }
    }

    // carga los datos de una serie en el formulario
    private void cargar(Long id) {

        // busca la serie mediante su identificador
        Serie s = dao.buscar(id);

        // verifica que la serie exista
        if (s == null)
            return;

        // guarda el identificador seleccionado
        seleccionado = id;

        // muestra los datos de la serie en el formulario
        titulo.setText(s.getTitulo());
        anio.setText("" + s.getAnioEstreno());
 

        // selecciona el genero y estudio correspondientes
        elegir(genero, g -> g.getId().equals(s.getGenero().getId()));
        elegir(estudio, g -> g.getId().equals(s.getEstudio().getId()));
    }

 // limpia los campos y la seleccion de la tabla
    private void limpiar() {
        seleccionado = null;
        tabla.clearSelection();
        titulo.setText("");
        anio.setText("");
    }

    // crea un modelo de tabla que impide editar sus celdas
    private DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {

            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

 // muestra una lista de series en una tabla
    private void mostrar(JTable t, List<Serie> datos) {

        // define las columnas de la tabla
        DefaultTableModel m = modelo(
            "ID", "Título", "Año", "Género", "Estudio"
        );

        // agrega cada serie como una fila de la tabla
        for (Serie s : datos)
            m.addRow(new Object[] {
                s.getId(),
                s.getTitulo(),
                s.getAnioEstreno(),
                s.getGenero().getNombre(),
                s.getEstudio().getNombre()
            });

        // asigna el modelo a la tabla
        t.setModel(m);
    }

    // actualiza la tabla principal con los registros existentes
    private void refrescar() {
        mostrar(tabla, dao.listar());
    }

    // crea la pestana de consultas jpql
    private JPanel jpql() {

        // crea los paneles y las listas desplegables
        JPanel p = panel(),
            top = new JPanel(new GridLayout(0, 1, 4, 4));

        JComboBox<String> g = new JComboBox<>(),
            e = new JComboBox<>();

        // carga los nombres de los generos y estudios
        dao.catalogo(Genero.class).forEach(x -> g.addItem(x.getNombre()));
        dao.catalogo(Estudio.class).forEach(x -> e.addItem(x.getNombre()));

        // crea un area para mostrar el codigo jpql
        JTextArea codigo = new JTextArea(3, 60);
        codigo.setEditable(false);
        codigo.setLineWrap(true);
        codigo.setWrapStyleWord(true);

        // primera consulta jpql por genero
        JPanel a = new JPanel(new FlowLayout(FlowLayout.LEFT));
        a.add(g);

        a.add(boton("1. Series por género", () -> {

            // muestra la consulta jpql utilizada
            codigo.setText(
                "SELECT s FROM Serie s WHERE s.genero.nombre = :genero ORDER BY s.titulo"
            );

            // ejecuta la consulta y muestra los resultados
            mostrar(resultados,
                consultas.porGenero((String) g.getSelectedItem()));
        }));

        top.add(a);

        // segunda consulta jpql por estudio
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(e);

        b.add(boton("2. Series por estudio", () -> {

            // muestra la consulta jpql utilizada
            codigo.setText(
                "SELECT s FROM Serie s JOIN s.estudio e WHERE e.nombre = :estudio ORDER BY s.anioEstreno DESC"
            );

            // ejecuta la consulta y muestra los resultados
            mostrar(resultados,
                consultas.porEstudio((String) e.getSelectedItem()));
        }));

        top.add(b);

        // tercera consulta jpql de cantidad por genero
        JPanel c = new JPanel(new FlowLayout(FlowLayout.LEFT));

        c.add(boton("3. Cantidad por género", () -> {

            // muestra la consulta de agrupacion y conteo
            codigo.setText(
                "SELECT g.nombre, COUNT(s) FROM Serie s JOIN s.genero g GROUP BY g.id, g.nombre ORDER BY COUNT(s) DESC"
            );

            // crea una tabla para mostrar las cantidades
            DefaultTableModel m = modelo("Género", "Cantidad");

            // ejecuta la consulta y agrega los resultados
            consultas.cantidadPorGenero().forEach(m::addRow);

            resultados.setModel(m);
        }));

        top.add(c);

        // organiza los componentes de la pestana jpql
        top.add(new JScrollPane(codigo));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(resultados), BorderLayout.CENTER);

        return p;
    }

    // crea la pestana de filtrado ordenamiento y paginacion
    private JPanel avanzada() {

        // crea los paneles de busqueda y navegacion
        JPanel p = panel(),
            top = new JPanel(new FlowLayout(FlowLayout.LEFT)),
            abajo = new JPanel();

        // agrega el campo de filtrado por titulo
        campo(top, "Título", filtro);

        // indica el orden y cantidad de registros por pagina
        top.add(new JLabel("Orden A-Z | 5 por página"));

        // ejecuta la busqueda desde la primera pagina
        top.add(boton("Buscar", () -> {
            pagina = 0;
            refrescarBusqueda();
        }));

        // permite regresar a la pagina anterior
        anterior.addActionListener(e -> seguro(() -> {
            if (pagina > 0)
                pagina--;

            refrescarBusqueda();
        }));

        // permite avanzar a la siguiente pagina
        siguiente.addActionListener(e -> seguro(() -> {
            pagina++;
            refrescarBusqueda();
        }));

        // agrega los controles de paginacion
        abajo.add(anterior);
        abajo.add(paginaLabel);
        abajo.add(siguiente);

        // organiza los componentes de la busqueda avanzada
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(busqueda), BorderLayout.CENTER);
        p.add(abajo, BorderLayout.SOUTH);

        return p;
    }

    // actualiza los resultados de la busqueda avanzada
    private void refrescarBusqueda() {

        // establece cinco registros por pagina
        int n = 5;

        // obtiene el total de registros y calcula las paginas
        long total = consultas.contar(filtro.getText()),
            paginas = (total + n - 1) / n;

        // evita acceder a paginas inexistentes
        pagina = (int) Math.min(pagina, Math.max(0, paginas - 1));

        // ejecuta la consulta con filtrado ordenamiento y paginacion
        mostrar(busqueda,
            consultas.buscarPaginado(filtro.getText(), pagina));

        // muestra la pagina actual y el total de registros
        paginaLabel.setText(
            "Página " + (total == 0 ? 0 : pagina + 1)
            + " de " + paginas + " | " + total + " registros"
        );

        // habilita o deshabilita los botones de navegacion
        anterior.setEnabled(pagina > 0);
        siguiente.setEnabled(pagina + 1 < paginas);
    }
}