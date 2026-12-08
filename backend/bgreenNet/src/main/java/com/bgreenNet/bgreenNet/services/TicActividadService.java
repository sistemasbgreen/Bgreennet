package com.bgreenNet.bgreenNet.services;

import com.bgreenNet.bgreenNet.dto.TicActividadDTO;
import com.bgreenNet.bgreenNet.dto.TicActividadEntradaDTO;
import com.bgreenNet.bgreenNet.dto.TicResumenDTO;
import com.bgreenNet.bgreenNet.dto.TicValidarEntradaRequest;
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
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TicActividadService {

    private static final Logger log = LoggerFactory.getLogger(TicActividadService.class);

    private static final String[] NOMBRES_MESES = {
        "", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private static final String[] ABREV_MESES = {
        "", "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    };

    private final JdbcTemplate jdbcTemplate;
    private volatile boolean schemaChecked = false;

    public TicActividadService(@Qualifier("primaryJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void init() {
        try {
            ensureSchema();
        } catch (Exception e) {
            log.error("Error al inicializar tablas del módulo TIC en @PostConstruct: {}", e.getMessage());
        }
    }

    public synchronized void ensureSchema() {
        if (schemaChecked) {
            return;
        }
        try {
            jdbcTemplate.execute(
                "IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID('tic_actividades') AND type in ('U')) " +
                "CREATE TABLE tic_actividades (" +
                "  id INT IDENTITY(1,1) PRIMARY KEY, " +
                "  consecutivo INT NULL, " +
                "  servicio NVARCHAR(200) NOT NULL, " +
                "  tipo_actividad NVARCHAR(30) NOT NULL DEFAULT 'RECURRENTE', " +
                "  categoria NVARCHAR(100) NULL DEFAULT 'Servicios TIC', " +
                "  contrato_meses INT NOT NULL DEFAULT 1, " +
                "  solicitud NVARCHAR(100) NULL, " +
                "  cantidades INT NOT NULL DEFAULT 1, " +
                "  fecha_ss DATE NULL, " +
                "  orden NVARCHAR(100) NULL, " +
                "  fecha_inicio DATE NOT NULL, " +
                "  dia_corte INT NOT NULL DEFAULT 5, " +
                "  ultima_entrada NVARCHAR(100) NULL, " +
                "  fecha_ult_es DATE NULL, " +
                "  cant_pendiente INT NOT NULL DEFAULT 0, " +
                "  observaciones NVARCHAR(MAX) NULL, " +
                "  estado NVARCHAR(30) NOT NULL DEFAULT 'ACTIVO', " +
                "  activo BIT NOT NULL DEFAULT 1, " +
                "  usuario_creacion NVARCHAR(100) NULL, " +
                "  fecha_creacion DATETIME NOT NULL DEFAULT GETDATE(), " +
                "  fecha_modificacion DATETIME NOT NULL DEFAULT GETDATE()" +
                ")"
            );

            jdbcTemplate.execute(
                "IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID('tic_actividad_entradas') AND type in ('U')) " +
                "CREATE TABLE tic_actividad_entradas (" +
                "  id INT IDENTITY(1,1) PRIMARY KEY, " +
                "  id_actividad INT NOT NULL, " +
                "  numero_mes INT NOT NULL DEFAULT 1, " +
                "  anio INT NOT NULL, " +
                "  mes INT NOT NULL, " +
                "  fecha_programada DATE NOT NULL, " +
                "  validada BIT NOT NULL DEFAULT 0, " +
                "  numero_entrada NVARCHAR(100) NULL, " +
                "  fecha_entrada DATE NULL, " +
                "  cantidad_entrada INT NOT NULL DEFAULT 1, " +
                "  observaciones NVARCHAR(500) NULL, " +
                "  usuario_validacion NVARCHAR(100) NULL, " +
                "  fecha_validacion DATETIME NULL, " +
                "  CONSTRAINT FK_tic_entradas_actividad FOREIGN KEY (id_actividad) REFERENCES tic_actividades(id) ON DELETE CASCADE, " +
                "  CONSTRAINT UQ_tic_actividad_periodo UNIQUE (id_actividad, anio, mes)" +
                ")"
            );

            schemaChecked = true;
            log.info("Esquema del módulo TIC verificado correctamente.");
        } catch (Exception e) {
            log.error("No se pudo verificar el esquema TIC: {}", e.getMessage());
            throw e;
        }
    }

    // =========================================================================
    // CONSULTAS PRINCIPALES
    // =========================================================================

    public List<TicActividadDTO> listarActividades(String tipoActividad, String estado, String busqueda) {
        ensureSchema();

        StringBuilder sql = new StringBuilder(
            "SELECT id, consecutivo, servicio, tipo_actividad, categoria, contrato_meses, " +
            "       solicitud, cantidades, fecha_ss, orden, fecha_inicio, dia_corte, " +
            "       ultima_entrada, fecha_ult_es, cant_pendiente, observaciones, estado, " +
            "       activo, usuario_creacion, fecha_creacion, fecha_modificacion " +
            "FROM tic_actividades " +
            "WHERE activo = 1 "
        );

        List<Object> params = new ArrayList<>();

        if (tipoActividad != null && !tipoActividad.isBlank() && !"TODOS".equalsIgnoreCase(tipoActividad)) {
            sql.append("AND UPPER(tipo_actividad) = UPPER(?) ");
            params.add(normalizarTipo(tipoActividad));
        }

        if (estado != null && !estado.isBlank() && !"TODOS".equalsIgnoreCase(estado)) {
            sql.append("AND UPPER(estado) = UPPER(?) ");
            params.add(estado.trim());
        }

        if (busqueda != null && !busqueda.isBlank()) {
            String like = "%" + busqueda.trim() + "%";
            sql.append("AND (servicio LIKE ? OR solicitud LIKE ? OR orden LIKE ? OR ultima_entrada LIKE ? OR observaciones LIKE ? OR categoria LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        sql.append("ORDER BY COALESCE(consecutivo, id) ASC, id ASC");

        List<TicActividadDTO> actividades = jdbcTemplate.query(
            sql.toString(),
            (rs, rowNum) -> mapActividad(rs),
            params.toArray()
        );

        if (actividades.isEmpty()) {
            return actividades;
        }

        Map<Integer, List<TicActividadEntradaDTO>> entradasPorActividad = cargarEntradasDeActividades(
            actividades.stream().map(TicActividadDTO::getId).collect(Collectors.toList())
        );

        LocalDate hoy = LocalDate.now();
        for (TicActividadDTO act : actividades) {
            List<TicActividadEntradaDTO> lista = entradasPorActividad.getOrDefault(act.getId(), new ArrayList<>());
            for (TicActividadEntradaDTO ent : lista) {
                ent.setServicio(act.getServicio());
                ent.setTipoActividad(act.getTipoActividad());
                ent.setOrden(act.getOrden());
                ent.setSolicitud(act.getSolicitud());
                ent.setContratoMeses(act.getContratoMeses());
                ent.setEstadoEntrada(calcularEstadoEntrada(ent, hoy));
            }
            act.setEntradas(lista);
            enriquecerMetricas(act);
        }

        return actividades;
    }

    public TicActividadDTO obtenerActividadPorId(Integer id) {
        ensureSchema();

        List<TicActividadDTO> list = jdbcTemplate.query(
            "SELECT id, consecutivo, servicio, tipo_actividad, categoria, contrato_meses, " +
            "       solicitud, cantidades, fecha_ss, orden, fecha_inicio, dia_corte, " +
            "       ultima_entrada, fecha_ult_es, cant_pendiente, observaciones, estado, " +
            "       activo, usuario_creacion, fecha_creacion, fecha_modificacion " +
            "FROM tic_actividades WHERE id = ? AND activo = 1",
            (rs, rowNum) -> mapActividad(rs),
            id
        );

        if (list.isEmpty()) {
            return null;
        }

        TicActividadDTO act = list.get(0);
        Map<Integer, List<TicActividadEntradaDTO>> map = cargarEntradasDeActividades(List.of(id));
        List<TicActividadEntradaDTO> entradas = map.getOrDefault(id, new ArrayList<>());
        LocalDate hoy = LocalDate.now();
        for (TicActividadEntradaDTO ent : entradas) {
            ent.setServicio(act.getServicio());
            ent.setTipoActividad(act.getTipoActividad());
            ent.setOrden(act.getOrden());
            ent.setSolicitud(act.getSolicitud());
            ent.setContratoMeses(act.getContratoMeses());
            ent.setEstadoEntrada(calcularEstadoEntrada(ent, hoy));
        }
        act.setEntradas(entradas);
        enriquecerMetricas(act);
        return act;
    }

    // =========================================================================
    // CREACIÓN Y EDICIÓN DE ACTIVIDADES
    // =========================================================================

    @Transactional
    public TicActividadDTO crearActividad(TicActividadDTO dto) {
        ensureSchema();

        if (dto.getServicio() == null || dto.getServicio().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del servicio es obligatorio.");
        }

        String tipo = normalizarTipo(dto.getTipoActividad());
        int contratoMeses = "ONE_OFF".equals(tipo)
            ? 1
            : (dto.getContratoMeses() != null && dto.getContratoMeses() > 0 ? Math.min(dto.getContratoMeses(), 60) : 12);

        int cantidades = (dto.getCantidades() != null && dto.getCantidades() > 0)
            ? dto.getCantidades()
            : contratoMeses;

        LocalDate fechaInicio = parseDate(dto.getFechaInicio());
        LocalDate fechaSs = parseDate(dto.getFechaSs());
        LocalDate fechaUltEs = parseDate(dto.getFechaUltEs());

        if (fechaSs == null) {
            fechaSs = LocalDate.now();
        }

        if (fechaInicio == null) {
            fechaInicio = (fechaUltEs != null) ? fechaUltEs : fechaSs;
        }

        int diaCorte = (dto.getDiaCorte() != null && dto.getDiaCorte() >= 1 && dto.getDiaCorte() <= 28)
            ? dto.getDiaCorte()
            : Math.min(fechaInicio.getDayOfMonth(), 28);

        Integer consecutivo = dto.getConsecutivo();
        if (consecutivo == null || consecutivo <= 0) {
            Integer maxCons = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(COALESCE(consecutivo, 0)), 0) FROM tic_actividades WHERE activo = 1",
                Integer.class
            );
            consecutivo = (maxCons != null ? maxCons : 0) + 1;
        }

        String categoria = (dto.getCategoria() != null && !dto.getCategoria().trim().isEmpty())
            ? dto.getCategoria().trim()
            : "Servicios TIC";

        String estado = (dto.getEstado() != null && !dto.getEstado().trim().isEmpty())
            ? dto.getEstado().trim().toUpperCase()
            : "ACTIVO";

        Integer newId = jdbcTemplate.queryForObject(
            "INSERT INTO tic_actividades (" +
            "  consecutivo, servicio, tipo_actividad, categoria, contrato_meses, solicitud, " +
            "  cantidades, fecha_ss, orden, fecha_inicio, dia_corte, ultima_entrada, " +
            "  fecha_ult_es, cant_pendiente, observaciones, estado, activo, usuario_creacion, " +
            "  fecha_creacion, fecha_modificacion" +
            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, GETDATE(), GETDATE()); " +
            "SELECT CAST(SCOPE_IDENTITY() AS INT);",
            Integer.class,
            consecutivo,
            dto.getServicio().trim(),
            tipo,
            categoria,
            contratoMeses,
            trimOrNull(dto.getSolicitud()),
            cantidades,
            new SqlParameterValue(Types.DATE, toSqlDate(fechaSs)),
            trimOrNull(dto.getOrden()),
            new SqlParameterValue(Types.DATE, toSqlDate(fechaInicio)),
            diaCorte,
            trimOrNull(dto.getUltimaEntrada()),
            new SqlParameterValue(Types.DATE, toSqlDate(fechaUltEs)),
            cantidades,
            trimOrNull(dto.getObservaciones()),
            estado,
            trimOrNull(dto.getUsuarioCreacion())
        );

        if (newId == null) {
            throw new IllegalStateException("No se pudo crear la actividad TIC.");
        }

        // Generar los períodos mensuales de entrada en el calendario
        generarPeriodosIniciales(newId, fechaInicio, diaCorte, contratoMeses,
            trimOrNull(dto.getUltimaEntrada()), fechaUltEs, cantidades, trimOrNull(dto.getUsuarioCreacion()));

        // Recalcular última entrada, fecha ult ES y cantidad pendiente
        recalcularTotalesActividad(newId);

        return obtenerActividadPorId(newId);
    }

    @Transactional
    public TicActividadDTO actualizarActividad(Integer id, TicActividadDTO dto) {
        ensureSchema();

        TicActividadDTO existente = obtenerActividadPorId(id);
        if (existente == null) {
            throw new IllegalArgumentException("Actividad TIC no encontrada con ID: " + id);
        }

        if (dto.getServicio() == null || dto.getServicio().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del servicio es obligatorio.");
        }

        String tipo = normalizarTipo(dto.getTipoActividad() != null ? dto.getTipoActividad() : existente.getTipoActividad());
        int contratoMeses = "ONE_OFF".equals(tipo)
            ? 1
            : (dto.getContratoMeses() != null && dto.getContratoMeses() > 0 ? Math.min(dto.getContratoMeses(), 60) : existente.getContratoMeses());

        int cantidades = (dto.getCantidades() != null && dto.getCantidades() > 0)
            ? dto.getCantidades()
            : existente.getCantidades();

        LocalDate fechaInicio = parseDate(dto.getFechaInicio());
        if (fechaInicio == null) {
            fechaInicio = parseDate(existente.getFechaInicio());
        }
        if (fechaInicio == null) {
            fechaInicio = LocalDate.now();
        }

        LocalDate fechaSs = parseDate(dto.getFechaSs());
        if (fechaSs == null) {
            fechaSs = parseDate(existente.getFechaSs());
        }
        if (fechaSs == null) {
            fechaSs = LocalDate.now();
        }
        int diaCorte = (dto.getDiaCorte() != null && dto.getDiaCorte() >= 1 && dto.getDiaCorte() <= 28)
            ? dto.getDiaCorte()
            : (existente.getDiaCorte() != null ? existente.getDiaCorte() : Math.min(fechaInicio.getDayOfMonth(), 28));

        Integer consecutivo = (dto.getConsecutivo() != null && dto.getConsecutivo() > 0)
            ? dto.getConsecutivo()
            : existente.getConsecutivo();

        String categoria = (dto.getCategoria() != null && !dto.getCategoria().trim().isEmpty())
            ? dto.getCategoria().trim()
            : existente.getCategoria();

        String estado = (dto.getEstado() != null && !dto.getEstado().trim().isEmpty())
            ? dto.getEstado().trim().toUpperCase()
            : existente.getEstado();

        jdbcTemplate.update(
            "UPDATE tic_actividades SET " +
            "  consecutivo = ?, servicio = ?, tipo_actividad = ?, categoria = ?, " +
            "  contrato_meses = ?, solicitud = ?, cantidades = ?, fecha_ss = ?, " +
            "  orden = ?, fecha_inicio = ?, dia_corte = ?, observaciones = ?, " +
            "  estado = ?, fecha_modificacion = GETDATE() " +
            "WHERE id = ?",
            consecutivo,
            dto.getServicio().trim(),
            tipo,
            categoria,
            contratoMeses,
            trimOrNull(dto.getSolicitud()),
            cantidades,
            new SqlParameterValue(Types.DATE, toSqlDate(fechaSs)),
            trimOrNull(dto.getOrden()),
            new SqlParameterValue(Types.DATE, toSqlDate(fechaInicio)),
            diaCorte,
            trimOrNull(dto.getObservaciones()),
            estado,
            id
        );

        // Sincronizar períodos mensuales preservando los ya validados
        sincronizarPeriodos(id, fechaInicio, diaCorte, contratoMeses);
        recalcularTotalesActividad(id);

        return obtenerActividadPorId(id);
    }

    @Transactional
    public void eliminarActividad(Integer id) {
        ensureSchema();
        int updated = jdbcTemplate.update(
            "UPDATE tic_actividades SET activo = 0, fecha_modificacion = GETDATE() WHERE id = ?",
            id
        );
        if (updated == 0) {
            throw new IllegalArgumentException("Actividad TIC no encontrada con ID: " + id);
        }
    }

    // =========================================================================
    // VALIDACIÓN MENSUAL DE ENTRADAS DE SERVICIO (ES)
    // =========================================================================

    @Transactional
    public TicActividadDTO validarEntrada(Integer entradaId, TicValidarEntradaRequest request) {
        ensureSchema();

        List<Integer> actIds = jdbcTemplate.queryForList(
            "SELECT id_actividad FROM tic_actividad_entradas WHERE id = ?",
            Integer.class,
            entradaId
        );
        if (actIds.isEmpty()) {
            throw new IllegalArgumentException("Registro de entrada mensual no encontrado con ID: " + entradaId);
        }
        Integer idActividad = actIds.get(0);

        boolean validada = Boolean.TRUE.equals(request.getValidada());

        if (validada) {
            String numEntrada = trimOrNull(request.getNumeroEntrada());
            if (numEntrada == null) {
                throw new IllegalArgumentException("Debes ingresar el número de entrada (ej. ES-15473) para validar.");
            }
            LocalDate fechaEs = parseDate(request.getFechaEntrada());
            if (fechaEs == null) {
                fechaEs = LocalDate.now();
            }
            int cant = (request.getCantidadEntrada() != null && request.getCantidadEntrada() > 0)
                ? request.getCantidadEntrada()
                : 1;

            jdbcTemplate.update(
                "UPDATE tic_actividad_entradas SET " +
                "  validada = 1, " +
                "  numero_entrada = ?, " +
                "  fecha_entrada = ?, " +
                "  cantidad_entrada = ?, " +
                "  observaciones = ?, " +
                "  usuario_validacion = ?, " +
                "  fecha_validacion = GETDATE() " +
                "WHERE id = ?",
                numEntrada,
                new SqlParameterValue(Types.DATE, toSqlDate(fechaEs)),
                cant,
                trimOrNull(request.getObservaciones()),
                trimOrNull(request.getUsuarioValidacion()),
                entradaId
            );
        } else {
            jdbcTemplate.update(
                "UPDATE tic_actividad_entradas SET " +
                "  validada = 0, " +
                "  numero_entrada = NULL, " +
                "  fecha_entrada = NULL, " +
                "  observaciones = ?, " +
                "  usuario_validacion = NULL, " +
                "  fecha_validacion = NULL " +
                "WHERE id = ?",
                trimOrNull(request.getObservaciones()),
                entradaId
            );
        }

        recalcularTotalesActividad(idActividad);
        return obtenerActividadPorId(idActividad);
    }

    // =========================================================================
    // RESUMEN E INDICADORES (SUBMÓDULO RESUMEN TIC)
    // =========================================================================

    public TicResumenDTO obtenerResumen(Integer anio, Integer mes) {
        ensureSchema();

        LocalDate hoy = LocalDate.now();
        int targetAnio = (anio != null && anio >= 2000 && anio <= 2100) ? anio : hoy.getYear();
        int targetMes = (mes != null && mes >= 1 && mes <= 12) ? mes : hoy.getMonthValue();

        List<TicActividadDTO> actividades = listarActividades(null, null, null);

        TicResumenDTO resumen = new TicResumenDTO();
        resumen.setTotalActividades(actividades.size());

        int recurrentes = 0;
        int oneOff = 0;
        int completadas = 0;
        int activas = 0;
        int mesProgramadas = 0;
        int mesValidadas = 0;
        int vencidasTotal = 0;
        int totalCantPendiente = 0;

        int[] progPorMes = new int[13];
        int[] valPorMes = new int[13];

        for (TicActividadDTO act : actividades) {
            if ("ONE_OFF".equalsIgnoreCase(act.getTipoActividad())) {
                oneOff++;
            } else {
                recurrentes++;
            }

            if ("COMPLETADO".equalsIgnoreCase(act.getEstado())) {
                completadas++;
            } else {
                activas++;
            }

            totalCantPendiente += (act.getCantPendiente() != null ? act.getCantPendiente() : 0);

            for (TicActividadEntradaDTO ent : act.getEntradas()) {
                if ("VENCIDA".equalsIgnoreCase(ent.getEstadoEntrada())) {
                    vencidasTotal++;
                }
                if (ent.getAnio() != null && ent.getAnio() == targetAnio && ent.getMes() != null) {
                    int m = ent.getMes();
                    if (m >= 1 && m <= 12) {
                        progPorMes[m]++;
                        if (Boolean.TRUE.equals(ent.getValidada())) {
                            valPorMes[m]++;
                        }
                    }
                    if (m == targetMes) {
                        mesProgramadas++;
                        if (Boolean.TRUE.equals(ent.getValidada())) {
                            mesValidadas++;
                        }
                    }
                }
            }
        }

        resumen.setTotalRecurrentes(recurrentes);
        resumen.setTotalOneOff(oneOff);
        resumen.setActividadesCompletadas(completadas);
        resumen.setActividadesActivas(activas);
        resumen.setEntradasMesProgramadas(mesProgramadas);
        resumen.setEntradasMesValidadas(mesValidadas);
        resumen.setEntradasMesPendientes(Math.max(0, mesProgramadas - mesValidadas));
        resumen.setEntradasVencidasTotal(vencidasTotal);
        resumen.setTotalCantidadPendiente(totalCantPendiente);
        resumen.setPorcentajeCumplimientoMes(
            mesProgramadas > 0 ? (int) Math.round((mesValidadas * 100.0) / mesProgramadas) : 100
        );

        List<Map<String, Object>> mensual = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("mes", m);
            item.put("nombre", NOMBRES_MESES[m]);
            item.put("abrev", ABREV_MESES[m]);
            item.put("programadas", progPorMes[m]);
            item.put("validadas", valPorMes[m]);
            item.put("pendientes", Math.max(0, progPorMes[m] - valPorMes[m]));
            item.put("porcentaje", progPorMes[m] > 0 ? (int) Math.round((valPorMes[m] * 100.0) / progPorMes[m]) : 0);
            mensual.add(item);
        }
        resumen.setCumplimientoMensual(mensual);

        return resumen;
    }

    // =========================================================================
    // HELPERS INTERNOS
    // =========================================================================

    private void generarPeriodosIniciales(
            Integer idActividad,
            LocalDate fechaInicio,
            int diaCorte,
            int contratoMeses,
            String ultimaEntradaInicial,
            LocalDate fechaUltEsInicial,
            int cantidades,
            String usuario) {

        YearMonth ymInicio = YearMonth.from(fechaInicio);
        int cantPorMes = (contratoMeses == 1 && cantidades > 0) ? cantidades : 1;

        Integer mesMatchIndex = null;
        if (ultimaEntradaInicial != null) {
            if (fechaUltEsInicial != null) {
                YearMonth ymEs = YearMonth.from(fechaUltEsInicial);
                for (int i = 0; i < contratoMeses; i++) {
                    if (ymInicio.plusMonths(i).equals(ymEs)) {
                        mesMatchIndex = i;
                        break;
                    }
                }
            }
            if (mesMatchIndex == null) {
                mesMatchIndex = 0;
            }
        }

        for (int i = 0; i < contratoMeses; i++) {
            YearMonth ym = ymInicio.plusMonths(i);
            int dia = Math.min(diaCorte, ym.lengthOfMonth());
            LocalDate fechaProg = ym.atDay(dia);

            boolean esValidadaInicial = (mesMatchIndex != null && mesMatchIndex == i);
            LocalDate fechaEs = esValidadaInicial
                ? (fechaUltEsInicial != null ? fechaUltEsInicial : fechaProg)
                : null;

            jdbcTemplate.update(
                "INSERT INTO tic_actividad_entradas (" +
                "  id_actividad, numero_mes, anio, mes, fecha_programada, validada, " +
                "  numero_entrada, fecha_entrada, cantidad_entrada, usuario_validacion, fecha_validacion" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                idActividad,
                i + 1,
                ym.getYear(),
                ym.getMonthValue(),
                new SqlParameterValue(Types.DATE, toSqlDate(fechaProg)),
                esValidadaInicial ? 1 : 0,
                esValidadaInicial ? ultimaEntradaInicial : null,
                new SqlParameterValue(Types.DATE, toSqlDate(fechaEs)),
                cantPorMes,
                esValidadaInicial ? usuario : null,
                esValidadaInicial ? new Timestamp(System.currentTimeMillis()) : null
            );
        }
    }

    private void sincronizarPeriodos(Integer idActividad, LocalDate fechaInicio, int diaCorte, int contratoMeses) {
        YearMonth ymInicio = YearMonth.from(fechaInicio);

        // Construir el mapa de períodos deseados (anio-mes -> [numeroMes, fechaProgramada])
        Map<String, Object[]> deseados = new LinkedHashMap<>();
        for (int i = 0; i < contratoMeses; i++) {
            YearMonth ym = ymInicio.plusMonths(i);
            int dia = Math.min(diaCorte, ym.lengthOfMonth());
            String key = ym.getYear() + "-" + ym.getMonthValue();
            deseados.put(key, new Object[]{i + 1, ym.getYear(), ym.getMonthValue(), ym.atDay(dia)});
        }

        List<TicActividadEntradaDTO> actuales = cargarEntradasDeActividades(List.of(idActividad))
            .getOrDefault(idActividad, new ArrayList<>());

        Set<String> existentesKeys = new HashSet<>();
        for (TicActividadEntradaDTO ent : actuales) {
            String key = ent.getAnio() + "-" + ent.getMes();
            existentesKeys.add(key);

            if (deseados.containsKey(key)) {
                Object[] target = deseados.get(key);
                jdbcTemplate.update(
                    "UPDATE tic_actividad_entradas SET numero_mes = ?, fecha_programada = ? WHERE id = ?",
                    (Integer) target[0],
                    new SqlParameterValue(Types.DATE, toSqlDate((LocalDate) target[3])),
                    ent.getId()
                );
            } else if (!Boolean.TRUE.equals(ent.getValidada())) {
                // Solo eliminamos períodos sobrantes si NO han sido validados
                jdbcTemplate.update("DELETE FROM tic_actividad_entradas WHERE id = ?", ent.getId());
            }
        }

        // Insertar los períodos nuevos que faltan
        for (Map.Entry<String, Object[]> entry : deseados.entrySet()) {
            if (!existentesKeys.contains(entry.getKey())) {
                Object[] target = entry.getValue();
                jdbcTemplate.update(
                    "INSERT INTO tic_actividad_entradas (" +
                    "  id_actividad, numero_mes, anio, mes, fecha_programada, validada, cantidad_entrada" +
                    ") VALUES (?, ?, ?, ?, ?, 0, 1)",
                    idActividad,
                    (Integer) target[0],
                    (Integer) target[1],
                    (Integer) target[2],
                    new SqlParameterValue(Types.DATE, toSqlDate((LocalDate) target[3]))
                );
            }
        }
    }

    private void recalcularTotalesActividad(Integer idActividad) {
        Integer cantidadesObj = jdbcTemplate.queryForObject(
            "SELECT cantidades FROM tic_actividades WHERE id = ?",
            Integer.class,
            idActividad
        );
        int cantidades = (cantidadesObj != null && cantidadesObj > 0) ? cantidadesObj : 1;

        Integer sumaValidadasObj = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(COALESCE(cantidad_entrada, 1)), 0) FROM tic_actividad_entradas WHERE id_actividad = ? AND validada = 1",
            Integer.class,
            idActividad
        );
        int sumaValidadas = (sumaValidadasObj != null) ? sumaValidadasObj : 0;
        int cantPendiente = Math.max(0, cantidades - sumaValidadas);

        List<Map<String, Object>> ultima = jdbcTemplate.queryForList(
            "SELECT TOP 1 numero_entrada, fecha_entrada " +
            "FROM tic_actividad_entradas " +
            "WHERE id_actividad = ? AND validada = 1 " +
            "ORDER BY COALESCE(fecha_entrada, fecha_programada) DESC, anio DESC, mes DESC, id DESC",
            idActividad
        );

        String ultimaEntrada = null;
        Date fechaUltEs = null;
        if (!ultima.isEmpty()) {
            Object numObj = ultima.get(0).get("numero_entrada");
            Object fechaObj = ultima.get(0).get("fecha_entrada");
            ultimaEntrada = (numObj != null) ? numObj.toString() : null;
            if (fechaObj instanceof Date) {
                fechaUltEs = (Date) fechaObj;
            } else if (fechaObj instanceof Timestamp) {
                fechaUltEs = new Date(((Timestamp) fechaObj).getTime());
            } else if (fechaObj != null) {
                LocalDate parsed = parseDate(fechaObj.toString());
                fechaUltEs = toSqlDate(parsed);
            }
        }

        // Determinar estado automático (respetando PAUSADO/CANCELADO si el usuario lo puso)
        String estadoActual = jdbcTemplate.queryForObject(
            "SELECT estado FROM tic_actividades WHERE id = ?",
            String.class,
            idActividad
        );
        String nuevoEstado = estadoActual;
        if (!"PAUSADO".equalsIgnoreCase(estadoActual) && !"CANCELADO".equalsIgnoreCase(estadoActual)) {
            nuevoEstado = (cantPendiente == 0 && sumaValidadas > 0) ? "COMPLETADO" : "ACTIVO";
        }

        jdbcTemplate.update(
            "UPDATE tic_actividades SET " +
            "  ultima_entrada = ?, " +
            "  fecha_ult_es = ?, " +
            "  cant_pendiente = ?, " +
            "  estado = ?, " +
            "  fecha_modificacion = GETDATE() " +
            "WHERE id = ?",
            ultimaEntrada,
            new SqlParameterValue(Types.DATE, fechaUltEs),
            cantPendiente,
            nuevoEstado,
            idActividad
        );
    }

    private Map<Integer, List<TicActividadEntradaDTO>> cargarEntradasDeActividades(List<Integer> ids) {
        Map<Integer, List<TicActividadEntradaDTO>> map = new HashMap<>();
        if (ids == null || ids.isEmpty()) {
            return map;
        }

        String placeholders = ids.stream().map(i -> "?").collect(Collectors.joining(","));
        String sql =
            "SELECT id, id_actividad, numero_mes, anio, mes, fecha_programada, validada, " +
            "       numero_entrada, fecha_entrada, cantidad_entrada, observaciones, " +
            "       usuario_validacion, fecha_validacion " +
            "FROM tic_actividad_entradas " +
            "WHERE id_actividad IN (" + placeholders + ") " +
            "ORDER BY anio ASC, mes ASC, numero_mes ASC";

        List<TicActividadEntradaDTO> todas = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> mapEntrada(rs),
            ids.toArray()
        );

        for (TicActividadEntradaDTO ent : todas) {
            map.computeIfAbsent(ent.getIdActividad(), k -> new ArrayList<>()).add(ent);
        }
        return map;
    }

    private void enriquecerMetricas(TicActividadDTO act) {
        List<TicActividadEntradaDTO> entradas = act.getEntradas();
        int validadas = 0;
        int pendientes = 0;
        int vencidas = 0;
        for (TicActividadEntradaDTO e : entradas) {
            if (Boolean.TRUE.equals(e.getValidada())) {
                validadas++;
            } else {
                pendientes++;
                if ("VENCIDA".equalsIgnoreCase(e.getEstadoEntrada())) {
                    vencidas++;
                }
            }
        }
        act.setEntradasValidadas(validadas);
        act.setEntradasPendientes(pendientes);
        act.setEntradasVencidas(vencidas);

        int total = entradas.size();
        act.setPorcentajeAvance(total > 0 ? (int) Math.round((validadas * 100.0) / total) : 0);
    }

    private String calcularEstadoEntrada(TicActividadEntradaDTO ent, LocalDate hoy) {
        if (Boolean.TRUE.equals(ent.getValidada())) {
            return "VALIDADA";
        }
        YearMonth actual = YearMonth.from(hoy);
        YearMonth periodo = YearMonth.of(ent.getAnio(), ent.getMes());
        if (periodo.isBefore(actual)) {
            return "VENCIDA";
        }
        if (periodo.equals(actual)) {
            return "PENDIENTE";
        }
        return "PROGRAMADA";
    }

    private TicActividadDTO mapActividad(ResultSet rs) throws SQLException {
        TicActividadDTO dto = new TicActividadDTO();
        dto.setId(rs.getInt("id"));
        int cons = rs.getInt("consecutivo");
        dto.setConsecutivo(rs.wasNull() ? null : cons);
        dto.setServicio(rs.getString("servicio"));
        dto.setTipoActividad(rs.getString("tipo_actividad"));
        dto.setCategoria(rs.getString("categoria"));
        dto.setContratoMeses(rs.getInt("contrato_meses"));
        dto.setSolicitud(rs.getString("solicitud"));
        dto.setCantidades(rs.getInt("cantidades"));
        dto.setFechaSs(formatDate(rs.getDate("fecha_ss")));
        dto.setOrden(rs.getString("orden"));
        dto.setFechaInicio(formatDate(rs.getDate("fecha_inicio")));
        dto.setDiaCorte(rs.getInt("dia_corte"));
        dto.setUltimaEntrada(rs.getString("ultima_entrada"));
        dto.setFechaUltEs(formatDate(rs.getDate("fecha_ult_es")));
        dto.setCantPendiente(rs.getInt("cant_pendiente"));
        dto.setObservaciones(rs.getString("observaciones"));
        dto.setEstado(rs.getString("estado"));
        dto.setActivo(rs.getBoolean("activo"));
        dto.setUsuarioCreacion(rs.getString("usuario_creacion"));
        dto.setFechaCreacion(formatTimestamp(rs.getTimestamp("fecha_creacion")));
        dto.setFechaModificacion(formatTimestamp(rs.getTimestamp("fecha_modificacion")));
        return dto;
    }

    private TicActividadEntradaDTO mapEntrada(ResultSet rs) throws SQLException {
        TicActividadEntradaDTO dto = new TicActividadEntradaDTO();
        dto.setId(rs.getInt("id"));
        dto.setIdActividad(rs.getInt("id_actividad"));
        dto.setNumeroMes(rs.getInt("numero_mes"));
        dto.setAnio(rs.getInt("anio"));
        dto.setMes(rs.getInt("mes"));
        dto.setFechaProgramada(formatDate(rs.getDate("fecha_programada")));
        dto.setValidada(rs.getBoolean("validada"));
        dto.setNumeroEntrada(rs.getString("numero_entrada"));
        dto.setFechaEntrada(formatDate(rs.getDate("fecha_entrada")));
        dto.setCantidadEntrada(rs.getInt("cantidad_entrada"));
        dto.setObservaciones(rs.getString("observaciones"));
        dto.setUsuarioValidacion(rs.getString("usuario_validacion"));
        dto.setFechaValidacion(formatTimestamp(rs.getTimestamp("fecha_validacion")));
        return dto;
    }

    private String normalizarTipo(String tipo) {
        if (tipo == null) return "RECURRENTE";
        String norm = tipo.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        if (norm.contains("ONE") || norm.contains("PUNTUAL") || norm.contains("UNICA")) {
            return "ONE_OFF";
        }
        return "RECURRENTE";
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        String clean = s.trim();
        if (clean.length() >= 10) {
            clean = clean.substring(0, 10);
        }
        return LocalDate.parse(clean);
    }

    private Date toSqlDate(LocalDate d) {
        return d != null ? Date.valueOf(d) : null;
    }

    private String formatDate(Date d) {
        return d != null ? d.toLocalDate().toString() : null;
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
