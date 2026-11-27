package cl.duoc.digitalfix.audit.mensajeria.ordenes;

import cl.duoc.digitalfix.audit.service.dto.AuditEventoDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Lo que la bitacora dice de cada cambio de tecnico. */
class DetalleDeAuditoriaTest {

    private static AuditEventoDto evento(String tipo, String anterior, String tecnico, String nota) {
        return new AuditEventoDto("k", tipo, 1L, "oid", 7L, LocalDateTime.now(), null, anterior, tecnico, nota);
    }

    @Test
    void distingueAsignacionDeReasignacion() {
        assertThat(AuditEventoConsumer.detalle(evento("ASIGNADA", "CREADA", "Ana", null))).isEqualTo("Tecnico: Ana");
        assertThat(AuditEventoConsumer.detalle(evento("ASIGNADA", "ASIGNADA", "Luis", null))).isEqualTo("Reasignada a Luis");
        assertThat(AuditEventoConsumer.detalle(evento("ASIGNADA", "EN_DESPLAZAMIENTO", "Luis", "Ana con pana")))
                .isEqualTo("Reasignada a Luis (venia de EN_DESPLAZAMIENTO) · Comentario: Ana con pana");
        assertThat(AuditEventoConsumer.detalle(evento("ASIGNADA", "POR_REASIGNAR", "Luis", null)))
                .isEqualTo("Reasignada a Luis (venia de POR_REASIGNAR)");
    }

    @Test
    void dejaQuienLiberoLaOrdenYPorQue() {
        assertThat(AuditEventoConsumer.detalle(evento("POR_REASIGNAR", "EN_DESPLAZAMIENTO", "Ana", "Pinchazo")))
                .isEqualTo("Liberada por Ana · Motivo: Pinchazo");
        assertThat(AuditEventoConsumer.detalle(evento("CREADA", null, null, null))).isNull();
    }
}
