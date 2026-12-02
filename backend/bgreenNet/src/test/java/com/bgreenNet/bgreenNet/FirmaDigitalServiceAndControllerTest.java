package com.bgreenNet.bgreenNet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import com.bgreenNet.bgreenNet.controller.FirmaDigitalController;
import com.bgreenNet.bgreenNet.dto.FirmaDigitalRequisicionDTO;
import com.bgreenNet.bgreenNet.dto.FirmaDigitalRequisicionRequestDTO;
import com.bgreenNet.bgreenNet.repository.FirmaDigitalRepository;
import com.bgreenNet.bgreenNet.services.FirmaDigitalService;

class FirmaDigitalServiceAndControllerTest {

    @Test
    void repositoryConsultaPorRangoDeFechaSinConsecDocto() {
        List<String> capturedSqls = new ArrayList<>();
        List<Object[]> capturedArgs = new ArrayList<>();
        LocalDateTime fechaEntrega = LocalDateTime.of(2026, 11, 24, 8, 30);
        LocalDateTime fechaCreacion = LocalDateTime.of(2026, 11, 24, 9, 15);

        Map<String, Object> row = new HashMap<>();
        row.put("Ubicacion", "UB1 ");
        row.put("CostoUND", new BigDecimal("150000.50"));
        row.put("Fecha_entrega", Timestamp.valueOf(fechaEntrega));
        row.put("Fechacreacion", Timestamp.valueOf(fechaCreacion));
        row.put("Concepto", 501);
        row.put("Motivo", "01 ");
        row.put("unidad", "UND ");
        row.put("Cant", new BigDecimal("5.5000"));
        row.put("Bodega", "01 ");
        row.put("Empresa", "BIOCOSTA S.A.S ");
        row.put("Nit", "900123456 ");
        row.put("tipDoc", "RQ ");
        row.put("ConsecDoc", 7071);
        row.put("Referencia", "REF-01 ");
        row.put("Nota", "Nota de prueba ");
        row.put("UsuarioCreacion", "jdoe ");
        row.put("Usuarioaprobacion", "aprobad ");
        row.put("Usuariocumplido", "cumplid ");
        row.put("Estado", 1);
        row.put("f120_id", "12345 ");
        row.put("Descripcion", "TORNILLO ACERO ");
        row.put("TipoDoc", "SDI ");
        row.put("ConsecDocuSDI", 1001);
        row.put("Usuario", "SOLICITANTE PRUEBA ");
        row.put("Ceco", "CC-100 ");

        ResultSet rsProxy = (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[] { ResultSet.class },
                (proxy, method, args) -> {
                    if (args != null && args.length == 1 && args[0] instanceof String col) {
                        return row.get(col);
                    }
                    return null;
                }
        );

        JdbcTemplate stubJdbc = new JdbcTemplate() {
            @Override
            public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) {
                capturedSqls.add(sql);
                capturedArgs.add(args);
                try {
                    return List.of(rowMapper.mapRow(rsProxy, 0));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        FirmaDigitalRepository repository = new FirmaDigitalRepository(stubJdbc);
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fin = LocalDate.of(2026, 11, 24);

        List<FirmaDigitalRequisicionDTO> resultado = repository.consultarRequisicionesPorFecha(inicio, fin, 2, "RQ");
        assertEquals(1, resultado.size());
        assertFalse(capturedSqls.get(0).contains("f440_consec_docto ="));
        assertTrue(capturedSqls.get(0).contains("t441.[f441_ts] >= ?"));
        assertTrue(capturedSqls.get(0).contains("t441.[f441_ts] < ?"));
        assertEquals(4, capturedArgs.get(0).length);
        assertEquals(Timestamp.valueOf(inicio.atStartOfDay()), capturedArgs.get(0)[0]);
        assertEquals(Timestamp.valueOf(fin.plusDays(1).atStartOfDay()), capturedArgs.get(0)[1]);
        assertEquals(2, capturedArgs.get(0)[2]);
        assertEquals("RQ", capturedArgs.get(0)[3]);

        FirmaDigitalRequisicionDTO dto = resultado.get(0);
        assertEquals("UB1", dto.getUbicacion());
        assertEquals(new BigDecimal("150000.50"), dto.getCostoUnd());
        assertEquals(fechaEntrega, dto.getFechaEntrega());
        assertEquals(fechaCreacion, dto.getFechaCreacion());
        assertEquals(501, dto.getConcepto());
        assertEquals("01", dto.getMotivo());
        assertEquals("UND", dto.getUnidad());
        assertEquals(new BigDecimal("5.5000"), dto.getCant());
        assertEquals("01", dto.getBodega());
        assertEquals("BIOCOSTA S.A.S", dto.getEmpresa());
        assertEquals("900123456", dto.getNit());
        assertEquals("RQ", dto.getTipDoc());
        assertEquals(7071, dto.getConsecDoc());
        assertEquals("REF-01", dto.getReferencia());
        assertEquals("Nota de prueba", dto.getNota());
        assertEquals("jdoe", dto.getUsuarioCreacion());
        assertEquals("aprobad", dto.getUsuarioAprobacion());
        assertEquals("cumplid", dto.getUsuarioCumplido());
        assertEquals(1, dto.getEstado());
        assertEquals("12345", dto.getF120Id());
        assertEquals("TORNILLO ACERO", dto.getDescripcion());
        assertEquals("SDI", dto.getTipoDoc());
        assertEquals(1001, dto.getConsecDocuSdi());
        assertEquals("SOLICITANTE PRUEBA", dto.getUsuario());
        assertEquals("CC-100", dto.getCeco());
    }

    @Test
    void serviceValidaRangoDeFechasYAplicaDefaults() {
        List<Object[]> calls = new ArrayList<>();
        FirmaDigitalRepository stubRepo = new FirmaDigitalRepository(new JdbcTemplate()) {
            @Override
            public List<FirmaDigitalRequisicionDTO> consultarRequisicionesPorFecha(
                    LocalDate fechaInicio, LocalDate fechaFin, Integer idCia, String tipoDocto) {
                calls.add(new Object[] { fechaInicio, fechaFin, idCia, tipoDocto });
                return List.of();
            }
        };

        FirmaDigitalService service = new FirmaDigitalService(stubRepo);

        service.obtenerRequisiciones("2026-11-01", "2026-11-24", null, null);
        assertEquals(1, calls.size());
        assertEquals(LocalDate.of(2026, 11, 1), calls.get(0)[0]);
        assertEquals(LocalDate.of(2026, 11, 24), calls.get(0)[1]);
        assertEquals(2, calls.get(0)[2]);
        assertEquals("RQ", calls.get(0)[3]);

        assertThrows(IllegalArgumentException.class, () -> service.obtenerRequisiciones(null, "2026-11-24", null, null));
        assertThrows(IllegalArgumentException.class, () -> service.obtenerRequisiciones("2026-11-24", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> service.obtenerRequisiciones("2026-11-24", "2026-11-01", null, null));
    }

    @Test
    void controllerRespondeOkYBadRequest() {
        FirmaDigitalRequisicionDTO dto = new FirmaDigitalRequisicionDTO();
        dto.setConsecDoc(7071);

        FirmaDigitalRepository stubRepo = new FirmaDigitalRepository(new JdbcTemplate()) {
            @Override
            public List<FirmaDigitalRequisicionDTO> consultarRequisicionesPorFecha(
                    LocalDate fechaInicio, LocalDate fechaFin, Integer idCia, String tipoDocto) {
                return List.of(dto);
            }
        };

        FirmaDigitalService service = new FirmaDigitalService(stubRepo);
        FirmaDigitalController controller = new FirmaDigitalController(service);

        FirmaDigitalRequisicionRequestDTO reqOk = new FirmaDigitalRequisicionRequestDTO();
        reqOk.setFechaInicio("2026-11-01");
        reqOk.setFechaFin("2026-11-24");
        ResponseEntity<?> okResp = controller.obtenerRequisiciones(reqOk);
        assertEquals(HttpStatus.OK, okResp.getStatusCode());

        ResponseEntity<?> nullBody = controller.obtenerRequisiciones(null);
        assertEquals(HttpStatus.BAD_REQUEST, nullBody.getStatusCode());
    }
}
