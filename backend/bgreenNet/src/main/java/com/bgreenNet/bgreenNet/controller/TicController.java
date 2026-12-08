package com.bgreenNet.bgreenNet.controller;

import com.bgreenNet.bgreenNet.dto.TicActividadDTO;
import com.bgreenNet.bgreenNet.dto.TicCronogramaItemDTO;
import com.bgreenNet.bgreenNet.dto.TicResumenDTO;
import com.bgreenNet.bgreenNet.dto.TicValidarEntradaRequest;
import com.bgreenNet.bgreenNet.services.TicActividadService;
import com.bgreenNet.bgreenNet.services.TicCronogramaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/tic", "/tic"})
@CrossOrigin(origins = "*")
public class TicController {

    private final TicActividadService ticActividadService;
    private final TicCronogramaService ticCronogramaService;

    public TicController(
            TicActividadService ticActividadService,
            TicCronogramaService ticCronogramaService) {
        this.ticActividadService = ticActividadService;
        this.ticCronogramaService = ticCronogramaService;
    }

    /**
     * Lista todas las actividades TIC con sus entradas mensuales.
     * GET /api/tic/actividades?tipo=RECURRENTE|ONE_OFF|TODOS&estado=...&busqueda=...
     */
    @GetMapping("/actividades")
    public ResponseEntity<?> listarActividades(
            @RequestParam(value = "tipo", required = false) String tipo,
            @RequestParam(value = "estado", required = false) String estado,
            @RequestParam(value = "busqueda", required = false) String busqueda) {
        try {
            List<TicActividadDTO> actividades = ticActividadService.listarActividades(tipo, estado, busqueda);
            return ResponseEntity.ok(actividades);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al consultar actividades TIC: " + e.getMessage()
            ));
        }
    }

    /**
     * Obtiene una actividad TIC específica por ID con todo su historial de entradas.
     * GET /api/tic/actividades/{id}
     */
    @GetMapping("/actividades/{id}")
    public ResponseEntity<?> obtenerActividad(@PathVariable("id") Integer id) {
        try {
            TicActividadDTO dto = ticActividadService.obtenerActividadPorId(id);
            if (dto == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "Actividad TIC no encontrada."
                ));
            }
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al obtener actividad TIC: " + e.getMessage()
            ));
        }
    }

    /**
     * Crea una nueva actividad TIC (Recurrente multi-mes o One-off).
     * POST /api/tic/actividades
     */
    @PostMapping("/actividades")
    public ResponseEntity<?> crearActividad(@RequestBody TicActividadDTO dto) {
        try {
            TicActividadDTO creada = ticActividadService.crearActividad(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al crear actividad TIC: " + e.getMessage()
            ));
        }
    }

    /**
     * Actualiza los datos de una actividad TIC y sincroniza sus períodos mensuales.
     * PUT /api/tic/actividades/{id}
     */
    @PutMapping("/actividades/{id}")
    public ResponseEntity<?> actualizarActividad(
            @PathVariable("id") Integer id,
            @RequestBody TicActividadDTO dto) {
        try {
            TicActividadDTO actualizada = ticActividadService.actualizarActividad(id, dto);
            return ResponseEntity.ok(actualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al actualizar actividad TIC: " + e.getMessage()
            ));
        }
    }

    /**
     * Elimina lógicamente una actividad TIC.
     * DELETE /api/tic/actividades/{id}
     */
    @DeleteMapping("/actividades/{id}")
    public ResponseEntity<?> eliminarActividad(@PathVariable("id") Integer id) {
        try {
            ticActividadService.eliminarActividad(id);
            return ResponseEntity.ok(Map.of("mensaje", "Actividad eliminada correctamente."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al eliminar actividad TIC: " + e.getMessage()
            ));
        }
    }

    /**
     * Valida o revierte la entrada de servicio (ES) de un mes específico.
     * PUT /api/tic/entradas/{entradaId}/validar
     */
    @PutMapping("/entradas/{entradaId}/validar")
    public ResponseEntity<?> validarEntrada(
            @PathVariable("entradaId") Integer entradaId,
            @RequestBody TicValidarEntradaRequest request) {
        try {
            TicActividadDTO actualizada = ticActividadService.validarEntrada(entradaId, request);
            return ResponseEntity.ok(actualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al validar entrada de servicio: " + e.getMessage()
            ));
        }
    }

    /**
     * Obtiene el resumen gerencial e indicadores mensuales del módulo TIC.
     * GET /api/tic/resumen?anio=2026&mes=12
     */
    @GetMapping("/resumen")
    public ResponseEntity<?> obtenerResumen(
            @RequestParam(value = "anio", required = false) Integer anio,
            @RequestParam(value = "mes", required = false) Integer mes) {
        try {
            TicResumenDTO resumen = ticActividadService.obtenerResumen(anio, mes);
            return ResponseEntity.ok(resumen);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al consultar resumen TIC: " + e.getMessage()
            ));
        }
    }

    // =========================================================================
    // MÓDULO CRONOGRAMA TIC (TAREAS Y DESARROLLO)
    // =========================================================================

    @GetMapping("/cronograma")
    public ResponseEntity<?> listarCronograma(
            @RequestParam(value = "tipo", required = false) String tipo,
            @RequestParam(value = "estado", required = false) String estado,
            @RequestParam(value = "prioridad", required = false) String prioridad,
            @RequestParam(value = "busqueda", required = false) String busqueda) {
        try {
            return ResponseEntity.ok(ticCronogramaService.listar(tipo, estado, prioridad, busqueda));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al consultar cronograma TIC: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/cronograma")
    public ResponseEntity<?> crearCronogramaItem(@RequestBody TicCronogramaItemDTO dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(ticCronogramaService.crear(dto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al crear elemento de cronograma: " + e.getMessage()
            ));
        }
    }

    @PutMapping("/cronograma/{id}")
    public ResponseEntity<?> actualizarCronogramaItem(
            @PathVariable("id") Integer id,
            @RequestBody TicCronogramaItemDTO dto) {
        try {
            return ResponseEntity.ok(ticCronogramaService.actualizar(id, dto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al actualizar elemento de cronograma: " + e.getMessage()
            ));
        }
    }

    @DeleteMapping("/cronograma/{id}")
    public ResponseEntity<?> eliminarCronogramaItem(@PathVariable("id") Integer id) {
        try {
            ticCronogramaService.eliminar(id);
            return ResponseEntity.ok(Map.of("mensaje", "Elemento eliminado correctamente."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al eliminar elemento de cronograma: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/cronograma/importar")
    public ResponseEntity<?> importarCronogramaExcel(
            @RequestParam("tipo") String tipo,
            @RequestParam(value = "reemplazar", defaultValue = "false") boolean reemplazar,
            @RequestParam(value = "usuario", required = false) String usuario,
            @RequestBody List<TicCronogramaItemDTO> items) {
        try {
            return ResponseEntity.ok(ticCronogramaService.importarLote(tipo, items, reemplazar, usuario));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Error al importar cronograma desde Excel: " + e.getMessage()
            ));
        }
    }
}
