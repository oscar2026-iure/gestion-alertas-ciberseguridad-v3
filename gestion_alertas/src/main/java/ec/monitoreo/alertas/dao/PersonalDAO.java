package ec.monitoreo.alertas.dao;

import ec.monitoreo.alertas.model.Personal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class PersonalDAO {

    private final EntityManagerFactory fabrica;

    public PersonalDAO(EntityManagerFactory fabrica) {
        this.fabrica = Objects.requireNonNull(fabrica);
    }

    public Long registrar(
            String grado,
            String apellidos,
            String nombres) {

        Personal persona = new Personal(
                grado,
                apellidos,
                nombres
        );

        EntityManager gestor = fabrica.createEntityManager();
        EntityTransaction transaccion = gestor.getTransaction();

        try {
            transaccion.begin();

            gestor.persist(persona);

            transaccion.commit();
            return persona.getId();

        } catch (RuntimeException error) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            throw error;

        } finally {
            gestor.close();
        }
    }

    public List<Personal> consultar(
            String texto,
            boolean incluirInactivos,
            int pagina,
            int tamanioPagina) {

        if (pagina < 0) {
            throw new IllegalArgumentException(
                    "La página no puede ser negativa."
            );
        }

        if (tamanioPagina < 1 || tamanioPagina > 100) {
            throw new IllegalArgumentException(
                    "El tamaño de página debe estar entre 1 y 100."
            );
        }

        int inicio = Math.multiplyExact(pagina, tamanioPagina);

        String filtro = texto == null
                ? ""
                : texto.strip().toLowerCase(Locale.ROOT);

        // Escapar los caracteres especiales de LIKE.
        filtro = filtro.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");

        EntityManager gestor = fabrica.createEntityManager();

        try {
            String jpql = """
                    SELECT p
                    FROM Personal p
                    WHERE (:incluirInactivos = true OR p.activo = true)
                      AND (
                          LOWER(p.apellidos) LIKE :texto ESCAPE '!'
                          OR LOWER(p.nombres) LIKE :texto ESCAPE '!'
                          OR LOWER(p.grado) LIKE :texto ESCAPE '!'
                      )
                    ORDER BY p.apellidos ASC, p.nombres ASC, p.id ASC
                    """;

            return gestor.createQuery(jpql, Personal.class)
                    .setParameter("incluirInactivos", incluirInactivos)
                    .setParameter("texto", "%" + filtro + "%")
                    .setFirstResult(inicio)
                    .setMaxResults(tamanioPagina)
                    .getResultList();

        } finally {
            gestor.close();
        }
    }
}