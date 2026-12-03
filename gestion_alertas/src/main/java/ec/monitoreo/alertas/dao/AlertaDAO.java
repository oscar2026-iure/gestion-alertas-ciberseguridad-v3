package ec.monitoreo.alertas.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Objects;

import ec.monitoreo.alertas.model.Alerta;
import java.util.Locale;

public class AlertaDAO {
    private final EntityManagerFactory fabrica;

    public AlertaDAO(EntityManagerFactory fabrica) {
        this.fabrica = Objects.requireNonNull(fabrica);
    }

    public List<Alerta> consultar(String texto, boolean incluirAnuladas,
                                int pagina, int tamanioPagina) {
        if (pagina < 0 || tamanioPagina < 1 || tamanioPagina > 100) {
            throw new IllegalArgumentException("Página o tamaño de página inválidos.");
        }
        int inicio = Math.multiplyExact(pagina, tamanioPagina);
        String filtro = texto == null ? "" : texto.strip().toLowerCase(Locale.ROOT);
        filtro = filtro.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        EntityManager gestor = fabrica.createEntityManager();
        try {
            String jpql = """
                    SELECT a FROM Alerta a
                    WHERE (:incluirAnuladas = true OR a.activo = true)
                      AND (LOWER(a.descripcion) LIKE :texto ESCAPE '!'
                           OR LOWER(a.responsable) LIKE :texto ESCAPE '!')
                    ORDER BY a.fecha DESC, a.id DESC
                    """;
            return gestor.createQuery(jpql, Alerta.class)
                    .setParameter("incluirAnuladas", incluirAnuladas)
                    .setParameter("texto", "%" + filtro + "%")
                    .setFirstResult(inicio)
                    .setMaxResults(tamanioPagina)
                    .getResultList();
        } finally {
            gestor.close();
        }
    }
}
