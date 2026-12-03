package ec.monitoreo.alertas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "personal")
public class Personal {

    public static final int MAX_GRADO = 30;
    public static final int MAX_APELLIDOS = 100;
    public static final int MAX_NOMBRES = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "grado",
            nullable = false,
            length = MAX_GRADO
    )
    private String grado;

    @Column(
            name = "apellidos",
            nullable = false,
            length = MAX_APELLIDOS
    )
    private String apellidos;

    @Column(
            name = "nombres",
            nullable = false,
            length = MAX_NOMBRES
    )
    private String nombres;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    // Constructor requerido por JPA.
    public Personal() {
    }

    public Personal(
            String grado,
            String apellidos,
            String nombres) {

        setGrado(grado);
        setApellidos(apellidos);
        setNombres(nombres);
        validarDatos();
    }

    @PrePersist
    @PreUpdate
    private void antesDeGuardar() {
        validarDatos();
    }

    public void validarDatos() {
        validarTexto("Grado", grado, MAX_GRADO);
        validarTexto("Apellidos", apellidos, MAX_APELLIDOS);
        validarTexto("Nombres", nombres, MAX_NOMBRES);
    }

    private static void validarTexto(
            String campo,
            String valor,
            int maximo) {

        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    campo + " es obligatorio."
            );
        }

        if (valor.length() > maximo) {
            throw new IllegalArgumentException(
                    campo + " admite hasta "
                    + maximo + " caracteres."
            );
        }
    }

    private static String limpiar(String valor) {
        return valor == null ? null : valor.strip();
    }

    public Long getId() {
        return id;
    }

    public String getGrado() {
        return grado;
    }

    public void setGrado(String grado) {
        this.grado = limpiar(grado);
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = limpiar(apellidos);
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = limpiar(nombres);
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getNombreCompleto() {
        return String.join(
                " ",
                grado == null ? "" : grado,
                apellidos == null ? "" : apellidos,
                nombres == null ? "" : nombres
        ).strip();
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}