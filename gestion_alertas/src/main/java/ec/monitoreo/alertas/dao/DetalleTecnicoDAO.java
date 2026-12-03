package ec.monitoreo.alertas.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Objects;

public class DetalleTecnicoDAO {
    private final EntityManagerFactory fabrica;

    public DetalleTecnicoDAO(EntityManagerFactory fabrica) {
        this.fabrica = Objects.requireNonNull(fabrica);
    }

    public List<Object[]> consultar(Long alertaId, int pagina, int tamanioPagina) {
        if (alertaId == null || alertaId <= 0) {
            throw new IllegalArgumentException("Seleccione una alerta válida.");
        }
        if (pagina < 0 || tamanioPagina < 1 || tamanioPagina > 100) {
            throw new IllegalArgumentException("Página o tamaño de página inválidos.");
        }
        int inicio = Math.multiplyExact(pagina, tamanioPagina);
        EntityManager gestor = fabrica.createEntityManager();
        try {
            String jpql = """
                    SELECT d.id, d.tipoHallazgo, d.descripcion, d.cve, d.ttp,
                           d.vectorAtaque, d.estadoValidacion,
                           d.institucionAfectada, d.otroDetalle
                    FROM DetalleTecnico d
                    WHERE d.alerta.id = :alertaId
                    ORDER BY d.id DESC
                    """;
            return gestor.createQuery(jpql, Object[].class)
                    .setParameter("alertaId", alertaId)
                    .setFirstResult(inicio)
                    .setMaxResults(tamanioPagina)
                    .getResultList();
        } finally {
            gestor.close();
        }
    }
}
