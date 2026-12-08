package com.bgreenNet.bgreenNet.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.bgreenNet.bgreenNet.dto.FirmaDigitalRequisicionDTO;

/**
 * Repositorio para consultar requisiciones internas, movimientos de inventario,
 * documentos contables, usuario solicitante y centros de costo en Siesa
 * para el módulo de firmas digitales.
 */
@Repository
public class FirmaDigitalRepository {

    private static final String SQL_REQUISICIONES_POR_FECHA = """
            SELECT TOP 100
                t470.[f470_id_ubicacion_aux] AS Ubicacion,
                t470.[f470_costo_prom_tot] AS CostoUND,
                t441.[f441_fecha_entrega] AS Fecha_entrega,
                t441.[f441_ts] AS Fechacreacion,
                t441.[f441_id_concepto] AS Concepto,
                t441.[f441_id_motivo] AS Motivo,
                t441.[f441_id_unidad_medida] AS unidad,
                t441.[f441_cant1_consumida] AS Cant,
                f.[f150_id] AS Bodega,
                g.[f010_razon_social] AS Empresa,
                g.[f010_nit] AS Nit,
                t440.[f440_id_tipo_docto] AS tipDoc,
                t440.[f440_consec_docto] AS ConsecDoc,
                t440.[f440_referencia] AS Referencia,
                t440.[f440_notas] AS Nota,
                t440.[f440_usuario_creacion] AS UsuarioCreacion,
                t440.[f440_usuario_aprobacion] AS Usuarioaprobacion,
                t440.[f440_usuario_cumplido] AS Usuariocumplido,
                t440.[f440_ind_estado] AS Estado,
                t120.[f120_id],
                t120.[f120_descripcion] AS Descripcion,
                h.[f350_id_tipo_docto] AS TipoDoc,
                h.[f350_consec_docto] AS ConsecDocuSDI,
                i.[f200_razon_social] AS Usuario,
                j.[f284_id] AS Ceco
            FROM [dbo].[t470_cm_movto_invent] AS t470
            INNER JOIN [dbo].[t441_movto_req_int] AS t441
                ON t470.[f470_rowid_movto_req_int] = t441.[f441_rowid]
            INNER JOIN [dbo].[t121_mc_items_extensiones] AS t121
                ON t470.[f470_rowid_item_ext] = t121.[f121_rowid]
            INNER JOIN [dbo].[t150_mc_bodegas] AS f
                ON t470.[f470_rowid_bodega] = f.[f150_rowid]
            INNER JOIN [dbo].[t010_mm_companias] AS g
                ON t470.[f470_id_cia] = g.[f010_id]
            INNER JOIN [dbo].[t350_co_docto_contable] AS h
                ON t470.[f470_rowid_docto] = h.[f350_rowid]
            INNER JOIN [dbo].[t440_docto_req_int] AS t440
                ON t441.[f441_rowid_docto_req_int] = t440.[f440_rowid]
            INNER JOIN [dbo].[t120_mc_items] AS t120
                ON t121.[f121_rowid_item] = t120.[f120_rowid]
            LEFT JOIN [dbo].[t200_mm_terceros] AS i
                ON t440.[f440_rowid_tercero_sol] = i.[f200_rowid]
            INNER JOIN [dbo].[t284_co_ccosto] AS j
                ON t470.[f470_rowid_ccosto_movto] = j.[f284_rowid]
            WHERE t441.[f441_ts] >= ?
              AND t441.[f441_ts] < ?
              AND t441.[f441_id_cia] = ?
              AND t440.[f440_id_tipo_docto] = ?
            ORDER BY t441.[f441_ts] DESC
            """;

    private final JdbcTemplate siesaJdbcTemplate;

    public FirmaDigitalRepository(@Qualifier("siesaJdbcTemplate") JdbcTemplate siesaJdbcTemplate) {
        this.siesaJdbcTemplate = siesaJdbcTemplate;
    }

    private final RowMapper<FirmaDigitalRequisicionDTO> rowMapper = (rs, rowNum) -> {
        FirmaDigitalRequisicionDTO dto = new FirmaDigitalRequisicionDTO();
        dto.setUbicacion(getTrimmedString(rs, "Ubicacion"));
        dto.setCostoUnd(rs.getBigDecimal("CostoUND"));
        dto.setFechaEntrega(getLocalDateTime(rs, "Fecha_entrega"));
        dto.setFechaCreacion(getLocalDateTime(rs, "Fechacreacion"));
        dto.setConcepto(getInt(rs, "Concepto"));
        dto.setMotivo(getTrimmedString(rs, "Motivo"));
        dto.setUnidad(getTrimmedString(rs, "unidad"));
        dto.setCant(rs.getBigDecimal("Cant"));
        dto.setBodega(getTrimmedString(rs, "Bodega"));
        dto.setEmpresa(getTrimmedString(rs, "Empresa"));
        dto.setNit(getTrimmedString(rs, "Nit"));
        dto.setTipDoc(getTrimmedString(rs, "tipDoc"));
        dto.setConsecDoc(getInt(rs, "ConsecDoc"));
        dto.setReferencia(getTrimmedString(rs, "Referencia"));
        dto.setNota(getTrimmedString(rs, "Nota"));
        dto.setUsuarioCreacion(getTrimmedString(rs, "UsuarioCreacion"));
        dto.setUsuarioAprobacion(getTrimmedString(rs, "Usuarioaprobacion"));
        dto.setUsuarioCumplido(getTrimmedString(rs, "Usuariocumplido"));
        dto.setEstado(getInt(rs, "Estado"));
        dto.setF120Id(getTrimmedString(rs, "f120_id"));
        dto.setDescripcion(getTrimmedString(rs, "Descripcion"));
        dto.setTipoDoc(getTrimmedString(rs, "TipoDoc"));
        dto.setConsecDocuSdi(getInt(rs, "ConsecDocuSDI"));
        dto.setUsuario(getTrimmedString(rs, "Usuario"));
        dto.setCeco(getTrimmedString(rs, "Ceco"));
        return dto;
    };

    /**
     * Consulta los movimientos de requisiciones internas en Siesa por rango de fechas (f441_ts).
     */
    public List<FirmaDigitalRequisicionDTO> consultarRequisicionesPorFecha(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Integer idCia,
            String tipoDocto) {
        return siesaJdbcTemplate.query(
                SQL_REQUISICIONES_POR_FECHA,
                rowMapper,
                Timestamp.valueOf(fechaInicio.atStartOfDay()),
                Timestamp.valueOf(fechaFin.plusDays(1).atStartOfDay()),
                idCia,
                tipoDocto
        );
    }

    private static LocalDateTime getLocalDateTime(ResultSet rs, String column) throws SQLException {
        Timestamp ts = rs.getTimestamp(column);
        return ts != null ? ts.toLocalDateTime() : null;
    }

    private static Integer getInt(ResultSet rs, String column) throws SQLException {
        Object val = rs.getObject(column);
        return val instanceof Number n ? n.intValue() : null;
    }

    private static String getTrimmedString(ResultSet rs, String column) throws SQLException {
        String val = rs.getString(column);
        return val != null ? val.trim() : null;
    }
}
