package ec.monitoreo.alertas.view;

import ec.monitoreo.alertas.dao.PersonalDAO;
import ec.monitoreo.alertas.model.Personal;
import jakarta.persistence.EntityManagerFactory;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelPersonal extends JPanel {

    private final PersonalDAO dao;
    private final Consumer<Boolean> cambiarOcupado;
    private final BooleanSupplier estaOcupado;

    private final JTextField grado = new JTextField();
    private final JTextField apellidos = new JTextField();
    private final JTextField nombres = new JTextField();
    private final JTextField buscar = new JTextField(20);

    private final JCheckBox incluirInactivos =
            new JCheckBox("Incluir inactivos");

    private final JButton registrar = new JButton("Registrar");
    private final JButton consultar = new JButton("Buscar");
    private final JButton anterior = new JButton("Anterior");
    private final JButton siguiente = new JButton("Siguiente");

    private final JLabel informacion = new JLabel("Página 1");

    private final DefaultTableModel modelo =
            new DefaultTableModel(
                    new String[]{
                        "ID", "Grado", "Apellidos", "Nombres", "Activo"
                    }, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private int pagina = 0;
    private boolean trabajando = false;

    // Conserva los filtros usados al cambiar de página.
    private String filtroActual = "";
    private boolean mostrarInactivos = false;

    public PanelPersonal(
            EntityManagerFactory fabrica,
            Consumer<Boolean> cambiarOcupado,
            BooleanSupplier estaOcupado) {

        this.dao = new PersonalDAO(fabrica);
        this.cambiarOcupado = cambiarOcupado;
        this.estaOcupado = estaOcupado;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(3, 2, 8, 8));
        formulario.add(new JLabel("Grado — máximo 30:"));
        formulario.add(grado);
        formulario.add(new JLabel("Apellidos — máximo 100:"));
        formulario.add(apellidos);
        formulario.add(new JLabel("Nombres — máximo 100:"));
        formulario.add(nombres);

        JPanel filtros = new JPanel();
        filtros.add(registrar);
        filtros.add(new JLabel("Buscar:"));
        filtros.add(buscar);
        filtros.add(incluirInactivos);
        filtros.add(consultar);

        JPanel superior = new JPanel(new BorderLayout(8, 8));
        superior.add(formulario, BorderLayout.NORTH);
        superior.add(filtros, BorderLayout.SOUTH);

        JTable tabla = new JTable(modelo);
        tabla.setAutoCreateRowSorter(true);

        JPanel navegacion = new JPanel();
        navegacion.add(anterior);
        navegacion.add(informacion);
        navegacion.add(siguiente);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(navegacion, BorderLayout.SOUTH);

        anterior.setEnabled(false);
        siguiente.setEnabled(false);

        registrar.addActionListener(e -> registrarPersona());
        consultar.addActionListener(e -> nuevaBusqueda());
        buscar.addActionListener(e -> nuevaBusqueda());

        anterior.addActionListener(e -> cargarPagina(pagina - 1));
        siguiente.addActionListener(e -> cargarPagina(pagina + 1));
    }

    private void registrarPersona() {
        final String g = grado.getText();
        final String a = apellidos.getText();
        final String n = nombres.getText();

        // Validar antes de iniciar la operación.
        try {
            new Personal(g, a, n).validarDatos();
        } catch (IllegalArgumentException error) {
            JOptionPane.showMessageDialog(this, error.getMessage());
            return;
        }

        ejecutar(() -> dao.registrar(g, a, n), id -> {
            grado.setText("");
            apellidos.setText("");
            nombres.setText("");

            JOptionPane.showMessageDialog(
                    this, "Persona registrada. ID: " + id
            );

            // Mostrar todos los registros tras guardar.
            buscar.setText("");
            incluirInactivos.setSelected(false);
            nuevaBusqueda();
        });
    }

    private void nuevaBusqueda() {
        if (trabajando || estaOcupado.getAsBoolean()) {
            return;
        }

        filtroActual = buscar.getText();
        mostrarInactivos = incluirInactivos.isSelected();
        cargarPagina(0);
    }

    private void cargarPagina(int destino) {
        if (destino < 0) {
            return;
        }

        final String filtro = filtroActual;
        final boolean inactivos = mostrarInactivos;

        ejecutar(
                () -> dao.consultar(filtro, inactivos, destino, 10),
                personas -> mostrar(personas, destino)
        );
    }

    private void mostrar(List<Personal> personas, int destino) {
        // Conservar la página anterior si ya no hay más resultados.
        if (personas.isEmpty() && destino > 0) {
            siguiente.setEnabled(false);
            JOptionPane.showMessageDialog(
                    this, "No hay más resultados."
            );
            return;
        }

        pagina = destino;
        modelo.setRowCount(0);

        for (Personal persona : personas) {
            modelo.addRow(new Object[]{
                persona.getId(),
                persona.getGrado(),
                persona.getApellidos(),
                persona.getNombres(),
                persona.isActivo() ? "Sí" : "No"
            });
        }

        informacion.setText(
                "Página " + (pagina + 1)
                + " | Registros: " + personas.size()
                + " | Hasta 10 por página"
        );

        anterior.setEnabled(pagina > 0);
        siguiente.setEnabled(personas.size() == 10);
    }

    private <T> void ejecutar(
            Callable<T> tarea,
            Consumer<T> alTerminar) {

        if (trabajando || estaOcupado.getAsBoolean()) {
            JOptionPane.showMessageDialog(
                    this, "Espere a que termine la operación actual."
            );
            return;
        }

        trabajando = true;
        cambiarOcupado.accept(true);

        boolean anteriorHabilitado = anterior.isEnabled();
        boolean siguienteHabilitado = siguiente.isEnabled();

        registrar.setEnabled(false);
        consultar.setEnabled(false);
        anterior.setEnabled(false);
        siguiente.setEnabled(false);

        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                trabajando = false;
                cambiarOcupado.accept(false);

                registrar.setEnabled(true);
                consultar.setEnabled(true);
                anterior.setEnabled(anteriorHabilitado);
                siguiente.setEnabled(siguienteHabilitado);

                try {
                    alTerminar.accept(get());

                } catch (Exception error) {
                    Throwable causa = error;

                    while (causa.getCause() != null
                            && causa.getCause() != causa) {
                        causa = causa.getCause();
                    }

                    JOptionPane.showMessageDialog(
                            PanelPersonal.this,
                            causa.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
}