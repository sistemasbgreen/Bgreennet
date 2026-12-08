package com.bgreenNet.bgreenNet.services;

import com.bgreenNet.bgreenNet.dto.TicCronogramaItemDTO;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class TicCronogramaService {

    private static final Logger log = LoggerFactory.getLogger(TicCronogramaService.class);

    private final JdbcTemplate jdbcTemplate;
    private volatile boolean schemaChecked = false;

    public TicCronogramaService(@Qualifier("primaryJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void init() {
        try {
            ensureSchema();
        } catch (Exception e) {
            log.error("Error al inicializar tabla tic_cronograma_items en @PostConstruct: {}", e.getMessage());
        }
    }

    public synchronized void ensureSchema() {
        if (schemaChecked) return;
        try {
            jdbcTemplate.execute(
                "IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID('tic_cronograma_items') AND type in ('U')) " +
                "CREATE TABLE tic_cronograma_items (" +
                "  id INT IDENTITY(1,1) PRIMARY KEY, " +
                "  tipo_cronograma NVARCHAR(30) NOT NULL DEFAULT 'TAREAS', " +
                "  codigo NVARCHAR(50) NULL, " +
                "  titulo NVARCHAR(250) NOT NULL, " +
                "  fase_modulo NVARCHAR(120) NULL, " +
                "  responsable NVARCHAR(120) NULL, " +
                "  prioridad NVARCHAR(30) NOT NULL DEFAULT 'MEDIA', " +
                "  estado NVARCHAR(30) NOT NULL DEFAULT 'PENDIENTE', " +
                "  fecha_inicio DATE NULL, " +
                "  fecha_fin DATE NULL, " +
                "  avance INT NOT NULL DEFAULT 0, " +
                "  observaciones NVARCHAR(MAX) NULL, " +
                "  activo BIT NOT NULL DEFAULT 1, " +
                "  usuario_creacion NVARCHAR(100) NULL, " +
                "  fecha_creacion DATETIME NOT NULL DEFAULT GETDATE(), " +
                "  fecha_modificacion DATETIME NOT NULL DEFAULT GETDATE()" +
                ")"
            );
            schemaChecked = true;
            log.info("Tabla tic_cronograma_items verificada correctamente.");
        } catch (Exception e) {
            log.error("No se pudo verificar tic_cronograma_items: {}", e.getMessage());
            throw e;
        }
    }

    // =========================================================================
    // CONSULTAS
    // =========================================================================

    public List<TicCronogramaItemDTO> listar(String tipoCronograma, String estado, String prioridad, String busqueda) {
        ensureSchema();

        StringBuilder sql = new StringBuilder(
            "SELECT id, tipo_cronograma, codigo, titulo, fase_modulo, responsable, prioridad, " +
            "       estado, fecha_inicio, fecha_fin, avance, observaciones, activo, " +
            "       usuario_creacion, fecha_creacion, fecha_modificacion " +
            "FROM tic_cronograma_items WHERE activo = 1 "
        );
        List<Object> params = new ArrayList<>();

        if (tipoCronograma != null && !tipoCronograma.isBlank() && !"TODOS".equalsIgnoreCase(tipoCronograma)) {
            sql.append("AND UPPER(tipo_cronograma) = UPPER(?) ");
            params.add(normalizarTipo(tipoCronograma));
        }
        if (estado != null && !estado.isBlank() && !"TODOS".equalsIgnoreCase(estado)) {
            sql.append("AND UPPER(estado) = UPPER(?) ");
            params.add(normalizarEstado(estado));
        }
        if (prioridad != null && !prioridad.isBlank() && !"TODOS".equalsIgnoreCase(prioridad)) {
            sql.append("AND UPPER(prioridad) = UPPER(?) ");
            params.add(normalizarPrioridad(prioridad));
        }
        if (busqueda != null && !busqueda.isBlank()) {
            String like = "%" + busqueda.trim() + "%";
            sql.append("AND (codigo LIKE ? OR titulo LIKE ? OR fase_modulo LIKE ? OR responsable LIKE ? OR observaciones LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        sql.append("ORDER BY COALESCE(fecha_inicio, '2099-12-31') ASC, id ASC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> mapItem(rs), params.toArray());
    }

    public TicCronogramaItemDTO obtenerPorId(Integer id) {
        ensureSchema();
        List<TicCronogramaItemDTO> list = jdbcTemplate.query(
            "SELECT id, tipo_cronograma, codigo, titulo, fase_modulo, responsable, prioridad, " +
            "       estado, fecha_inicio, fecha_fin, avance, observaciones, activo, " +
            "       usuario_creacion, fecha_creacion, fecha_modificacion " +
            "FROM tic_cronograma_items WHERE id = ? AND activo = 1",
            (rs, rowNum) -> mapItem(rs),
            id
        );
        return list.isEmpty() ? null : list.get(0);
    }

    // =========================================================================
    // CREAR, ACTUALIZAR, ELIMINAR
    // =========================================================================

    @Transactional
    public TicCronogramaItemDTO crear(TicCronogramaItemDTO dto) {
        ensureSchema();

        if (dto.getTitulo() == null || dto.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título de la actividad/tarea es obligatorio.");
        }

        String tipo = normalizarTipo(dto.getTipoCronograma());
        String codigo = trimOrNull(dto.getCodigo());
        if (codigo == null) {
            codigo = generarSiguienteCodigo(tipo);
        }

        String estado = normalizarEstado(dto.getEstado());
        int avance = clampAvance(dto.getAvance(), estado);
        if (avance == 100 && !"COMPLETADO".equals(estado)) {
            estado = "COMPLETADO";
        } else if ("COMPLETADO".equals(estado) && avance == 0) {
            avance = 100;
        }

        LocalDate inicio = parseDate(dto.getFechaInicio());
        LocalDate fin = parseDate(dto.getFechaFin());
        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            fin = inicio;
        }

        Integer newId = jdbcTemplate.queryForObject(
            "INSERT INTO tic_cronograma_items (" +
            "  tipo_cronograma, codigo, titulo, fase_modulo, responsable, prioridad, estado, " +
            "  fecha_inicio, fecha_fin, avance, observaciones, activo, usuario_creacion, " +
            "  fecha_creacion, fecha_modificacion" +
            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, GETDATE(), GETDATE()); " +
            "SELECT CAST(SCOPE_IDENTITY() AS INT);",
            Integer.class,
            tipo,
            codigo,
            dto.getTitulo().trim(),
            trimOrNull(dto.getFaseModulo()),
            trimOrNull(dto.getResponsable()),
            normalizarPrioridad(dto.getPrioridad()),
            estado,
            new SqlParameterValue(Types.DATE, toSqlDate(inicio)),
            new SqlParameterValue(Types.DATE, toSqlDate(fin)),
            avance,
            trimOrNull(dto.getObservaciones()),
            trimOrNull(dto.getUsuarioCreacion())
        );

        return obtenerPorId(newId);
    }

    @Transactional
    public TicCronogramaItemDTO actualizar(Integer id, TicCronogramaItemDTO dto) {
        ensureSchema();

        TicCronogramaItemDTO existente = obtenerPorId(id);
        if (existente == null) {
            throw new IllegalArgumentException("Elemento de cronograma no encontrado con ID: " + id);
        }

        if (dto.getTitulo() == null || dto.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título es obligatorio.");
        }

        String tipo = normalizarTipo(dto.getTipoCronograma() != null ? dto.getTipoCronograma() : existente.getTipoCronograma());
        String codigo = trimOrNull(dto.getCodigo());
        if (codigo == null) {
            codigo = existente.getCodigo();
        }

        String estado = normalizarEstado(dto.getEstado() != null ? dto.getEstado() : existente.getEstado());
        int avance = clampAvance(dto.getAvance() != null ? dto.getAvance() : existente.getAvance(), estado);
        if (avance == 100) {
            estado = "COMPLETADO";
        }

        LocalDate inicio = parseDate(dto.getFechaInicio());
        LocalDate fin = parseDate(dto.getFechaFin());
        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            fin = inicio;
        }

        jdbcTemplate.update(
            "UPDATE tic_cronograma_items SET " +
            "  tipo_cronograma = ?, codigo = ?, titulo = ?, fase_modulo = ?, responsable = ?, " +
            "  prioridad = ?, estado = ?, fecha_inicio = ?, fecha_fin = ?, avance = ?, " +
            "  observaciones = ?, fecha_modificacion = GETDATE() " +
            "WHERE id = ?",
            tipo,
            codigo,
            dto.getTitulo().trim(),
            trimOrNull(dto.getFaseModulo()),
            trimOrNull(dto.getResponsable()),
            normalizarPrioridad(dto.getPrioridad() != null ? dto.getPrioridad() : existente.getPrioridad()),
            estado,
            new SqlParameterValue(Types.DATE, toSqlDate(inicio)),
            new SqlParameterValue(Types.DATE, toSqlDate(fin)),
            avance,
            trimOrNull(dto.getObservaciones()),
            id
        );

        return obtenerPorId(id);
    }

    @Transactional
    public void eliminar(Integer id) {
        ensureSchema();
        int updated = jdbcTemplate.update(
            "UPDATE tic_cronograma_items SET activo = 0, fecha_modificacion = GETDATE() WHERE id = ?",
            id
        );
        if (updated == 0) {
            throw new IllegalArgumentException("Elemento de cronograma no encontrado con ID: " + id);
        }
    }

    // =========================================================================
    // IMPORTACIÓN MASIVA DESDE EXCEL
    // =========================================================================

    @Transactional
    public Map<String, Object> importarLote(
            String tipoCronograma,
            List<TicCronogramaItemDTO> items,
            boolean reemplazar,
            String usuario) {
        ensureSchema();

        String tipo = normalizarTipo(tipoCronograma);
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El archivo no contiene registros válidos para importar.");
        }

        if (reemplazar) {
            jdbcTemplate.update(
                "UPDATE tic_cronograma_items SET activo = 0, fecha_modificacion = GETDATE() WHERE UPPER(tipo_cronograma) = UPPER(?) AND activo = 1",
                tipo
            );
        }

        int importados = 0;
        for (TicCronogramaItemDTO item : items) {
            if (item == null || item.getTitulo() == null || item.getTitulo().trim().isEmpty()) {
                continue;
            }
            item.setTipoCronograma(tipo);
            if (trimOrNull(item.getUsuarioCreacion()) == null) {
                item.setUsuarioCreacion(usuario);
            }
            crear(item);
            importados++;
        }

        List<TicCronogramaItemDTO> listaActualizada = listar(tipo, null, null, null);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("importados", importados);
        resp.put("totalActual", listaActualizada.size());
        resp.put("items", listaActualizada);
        return resp;
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private String generarSiguienteCodigo(String tipo) {
        String prefix = "DESARROLLO".equals(tipo) ? "DEV-" : "TAR-";
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM tic_cronograma_items WHERE UPPER(tipo_cronograma) = UPPER(?)",
            Integer.class,
            tipo
        );
        int next = (count != null ? count : 0) + 1;
        return String.format("%s%03d", prefix, next);
    }

    private TicCronogramaItemDTO mapItem(ResultSet rs) throws SQLException {
        TicCronogramaItemDTO dto = new TicCronogramaItemDTO();
        dto.setId(rs.getInt("id"));
        dto.setTipoCronograma(rs.getString("tipo_cronograma"));
        dto.setCodigo(rs.getString("codigo"));
        dto.setTitulo(rs.getString("titulo"));
        dto.setFaseModulo(rs.getString("fase_modulo"));
        dto.setResponsable(rs.getString("responsable"));
        dto.setPrioridad(rs.getString("prioridad"));
        dto.setEstado(rs.getString("estado"));

        Date dIni = rs.getDate("fecha_inicio");
        Date dFin = rs.getDate("fecha_fin");
        dto.setFechaInicio(dIni != null ? dIni.toLocalDate().toString() : null);
        dto.setFechaFin(dFin != null ? dFin.toLocalDate().toString() : null);

        if (dIni != null && dFin != null) {
            long dias = ChronoUnit.DAYS.between(dIni.toLocalDate(), dFin.toLocalDate()) + 1;
            dto.setDuracionDias((int) Math.max(1, dias));
        } else {
            dto.setDuracionDias(null);
        }

        dto.setAvance(rs.getInt("avance"));
        dto.setObservaciones(rs.getString("observaciones"));
        dto.setActivo(rs.getBoolean("activo"));
        dto.setUsuarioCreacion(rs.getString("usuario_creacion"));
        dto.setFechaCreacion(formatTimestamp(rs.getTimestamp("fecha_creacion")));
        dto.setFechaModificacion(formatTimestamp(rs.getTimestamp("fecha_modificacion")));
        return dto;
    }

    private String normalizarTipo(String tipo) {
        if (tipo == null) return "TAREAS";
        String n = tipo.trim().toUpperCase();
        if (n.contains("DESARR") || n.contains("DEV")) return "DESARROLLO";
        return "TAREAS";
    }

    private String normalizarPrioridad(String p) {
        if (p == null || p.isBlank()) return "MEDIA";
        String n = p.trim().toUpperCase().replace("Í", "I");
        if (n.contains("CRIT")) return "CRITICA";
        if (n.contains("ALT")) return "ALTA";
        if (n.contains("BAJ")) return "BAJA";
        return "MEDIA";
    }

    private String normalizarEstado(String e) {
        if (e == null || e.isBlank()) return "PENDIENTE";
        String n = e.trim().toUpperCase()
            .replace("Ó", "O").replace("Í", "I").replace(" ", "_").replace("-", "_");
        if (n.contains("COMPLET") || n.contains("FINALIZ") || n.contains("TERMIN") || n.contains("HECH") || n.contains("CERRAD")) {
            return "COMPLETADO";
        }
        if (n.contains("PROGRES") || n.contains("CURSO") || n.contains("EJECUC") || n.contains("DESARR")) {
            return "EN_PROGRESO";
        }
        if (n.contains("REVIS") || n.contains("PRUEB") || n.contains("QA")) {
            return "EN_REVISION";
        }
        if (n.contains("BLOQ") || n.contains("PAUS") || n.contains("DETEN")) {
            return "BLOQUEADO";
        }
        return "PENDIENTE";
    }

    private int clampAvance(Integer av, String estado) {
        if (av == null) {
            return "COMPLETADO".equals(estado) ? 100 : 0;
        }
        return Math.max(0, Math.min(100, av));
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        String clean = s.trim();
        if (clean.length() >= 10) clean = clean.substring(0, 10);
        try {
            return LocalDate.parse(clean);
        } catch (Exception ex) {
            return null;
        }
    }

    private Date toSqlDate(LocalDate d) {
        return d != null ? Date.valueOf(d) : null;
    }

    private String formatTimestamp(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime().toString() : null;
    }

    private String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
