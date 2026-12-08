import {
  Component,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  SimpleChanges,
  ChangeDetectorRef,
  Inject,
  PLATFORM_ID,
  ViewChild,
  ElementRef
} from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import Swal from 'sweetalert2';

import { TicService } from '../../../servicios/tic.service';
import { TicExcelUtil } from '../../../servicios/tic-excel.util';
import {
  EstadoCronogramaTic,
  PrioridadCronogramaTic,
  TicCronogramaItem,
  TipoCronogramaTic
} from '../../../models/tic/tic-actividad.model';

interface GanttColumnaMes {
  anio: number;
  mes: number;
  label: string;
  startMs: number;
  endMs: number;
}

@Component({
  selector: 'app-cronograma-tic',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cronograma-tic.html',
  styleUrl: './cronograma-tic.css'
})
export class CronogramaTic implements OnInit, OnChanges, OnDestroy {
  @Input() tipo: TipoCronogramaTic = 'TAREAS';
  @Input() usuarioActual = '';
  @ViewChild('excelFileInput') excelFileInput!: ElementRef<HTMLInputElement>;

  private destroy$ = new Subject<void>();

  items: TicCronogramaItem[] = [];
  cargando = false;
  guardando = false;
  error: string | null = null;
  mensajeToast: string | null = null;
  private toastTimer: any = null;

  // Vista y filtros
  vistaModo: 'tabla' | 'gantt' = 'tabla';
  busqueda = '';
  filtroEstado: 'TODOS' | EstadoCronogramaTic = 'TODOS';
  filtroPrioridad: 'TODOS' | PrioridadCronogramaTic = 'TODOS';
  filtroResponsable = 'TODOS';
  agruparPorResponsable = false;

  // Modal Crear / Editar
  mostrarModalItem = false;
  modoEdicion = false;
  editandoId: number | null = null;
  formItem: TicCronogramaItem = this.crearFormularioVacio();

  // Modal Importar Excel
  mostrarModalImport = false;
  importNombreArchivo = '';
  importPreviewItems: TicCronogramaItem[] = [];
  importReemplazar = false;
  importando = false;

  // Gantt
  ganttMeses: GanttColumnaMes[] = [];
  ganttMinMs = 0;
  ganttMaxMs = 0;
  ganttZoom: 'compacto' | 'normal' | 'amplio' = 'normal';
  ganttHoyPct: number | null = null;

  readonly estadosOpciones: { value: EstadoCronogramaTic; label: string }[] = [
    { value: 'PENDIENTE', label: 'Pendiente' },
    { value: 'EN_PROGRESO', label: 'En Progreso' },
    { value: 'EN_REVISION', label: 'En Revisión' },
    { value: 'COMPLETADO', label: 'Completado' },
    { value: 'BLOQUEADO', label: 'Bloqueado' }
  ];

  readonly prioridadesOpciones: { value: PrioridadCronogramaTic; label: string }[] = [
    { value: 'CRITICA', label: 'Crítica' },
    { value: 'ALTA', label: 'Alta' },
    { value: 'MEDIA', label: 'Media' },
    { value: 'BAJA', label: 'Baja' }
  ];

  private readonly mesesCorto = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];

  constructor(
    private ticService: TicService,
    private cdr: ChangeDetectorRef,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {}

  ngOnInit(): void {
    this.cargarItems();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['tipo'] && !changes['tipo'].firstChange) {
      this.busqueda = '';
      this.filtroEstado = 'TODOS';
      this.filtroPrioridad = 'TODOS';
      this.filtroResponsable = 'TODOS';
      this.cargarItems();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    if (this.toastTimer) clearTimeout(this.toastTimer);
  }

  // ==================== ETIQUETAS CONTEXTUALES ====================

  get esDesarrollo(): boolean {
    return this.tipo === 'DESARROLLO';
  }

  get labelTituloCampo(): string {
    return this.esDesarrollo ? 'Requerimiento / Desarrollo' : 'Tarea / Actividad';
  }

  get labelFaseCampo(): string {
    return this.esDesarrollo ? 'Módulo / Sprint' : 'Área / Fase';
  }

  // ==================== CARGA DE DATOS ====================

  cargarItems(): void {
    this.cargando = true;
    this.error = null;

    this.ticService.getCronogramaItems(this.tipo)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          this.items = data || [];
          this.cargando = false;
          this.recalcularGantt();
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error cargando cronograma TIC:', err);
          this.error = err?.error?.error || 'No se pudo cargar el cronograma TIC. Verifica que el backend esté activo.';
          this.cargando = false;
          this.recalcularGantt();
          this.cdr.detectChanges();
        }
      });
  }

  // ==================== FILTROS Y KPIS ====================

  get responsablesDisponibles(): string[] {
    const set = new Set<string>();
    for (const it of this.items) {
      const resp = (it.responsable || '').trim();
      if (resp) set.add(resp);
    }
    return Array.from(set).sort((a, b) => a.localeCompare(b, 'es'));
  }

  get haySinAsignar(): boolean {
    return this.items.some(it => !(it.responsable || '').trim());
  }

  get itemsFiltrados(): TicCronogramaItem[] {
    const q = this.busqueda.trim().toLowerCase();
    return this.items.filter(it => {
      if (this.filtroEstado !== 'TODOS' && it.estado !== this.filtroEstado) return false;
      if (this.filtroPrioridad !== 'TODOS' && it.prioridad !== this.filtroPrioridad) return false;
      if (this.filtroResponsable !== 'TODOS') {
        const resp = (it.responsable || '').trim();
        if (this.filtroResponsable === 'SIN_ASIGNAR') {
          if (resp) return false;
        } else if (resp !== this.filtroResponsable) {
          return false;
        }
      }
      if (q) {
        const texto = [
          it.codigo || '',
          it.titulo || '',
          it.faseModulo || '',
          it.responsable || '',
          it.observaciones || ''
        ].join(' ').toLowerCase();
        if (!texto.includes(q)) return false;
      }
      return true;
    });
  }

  get gruposPorResponsable(): Array<{
    responsable: string;
    sinAsignar: boolean;
    iniciales: string;
    items: TicCronogramaItem[];
    completados: number;
    avancePromedio: number;
  }> {
    const map = new Map<string, TicCronogramaItem[]>();
    for (const it of this.itemsFiltrados) {
      const key = (it.responsable || '').trim() || 'Sin asignar';
      if (!map.has(key)) map.set(key, []);
      map.get(key)!.push(it);
    }

    return Array.from(map.entries())
      .sort(([a], [b]) => {
        if (a === 'Sin asignar') return 1;
        if (b === 'Sin asignar') return -1;
        return a.localeCompare(b, 'es');
      })
      .map(([responsable, lista]) => {
        const completados = lista.filter(i => i.estado === 'COMPLETADO').length;
        const avancePromedio = lista.length > 0
          ? Math.round(lista.reduce((acc, i) => acc + (i.avance || 0), 0) / lista.length)
          : 0;
        return {
          responsable,
          sinAsignar: responsable === 'Sin asignar',
          iniciales: responsable === 'Sin asignar' ? '?' : this.iniciales(responsable),
          items: lista,
          completados,
          avancePromedio
        };
      });
  }

  get kpiTotal(): number {
    return this.items.length;
  }

  get kpiEnProgreso(): number {
    return this.items.filter(i => i.estado === 'EN_PROGRESO' || i.estado === 'EN_REVISION').length;
  }

  get kpiCompletados(): number {
    return this.items.filter(i => i.estado === 'COMPLETADO').length;
  }

  get kpiPorcentajeCompletados(): number {
    if (this.items.length === 0) return 0;
    return Math.round((this.kpiCompletados / this.items.length) * 100);
  }

  get kpiVencidos(): number {
    return this.items.filter(i => this.estaVencido(i)).length;
  }

  get kpiAvancePromedio(): number {
    if (this.items.length === 0) return 0;
    const sum = this.items.reduce((acc, i) => acc + (i.avance || 0), 0);
    return Math.round(sum / this.items.length);
  }

  conteoPorEstado(estado: EstadoCronogramaTic): number {
    return this.items.filter(i => i.estado === estado).length;
  }

  estaVencido(item: TicCronogramaItem): boolean {
    if (!item.fechaFin || item.estado === 'COMPLETADO') return false;
    const hoyIso = this.toIsoDate(new Date());
    return item.fechaFin.substring(0, 10) < hoyIso;
  }

  iniciales(nombre?: string | null): string {
    if (!nombre || !nombre.trim()) return '?';
    const parts = nombre.trim().split(/\s+/);
    if (parts.length >= 2) {
      return `${parts[0].charAt(0)}${parts[1].charAt(0)}`.toUpperCase();
    }
    return parts[0].substring(0, 2).toUpperCase();
  }

  // ==================== GANTT ====================

  recalcularGantt(): void {
    const fechas: number[] = [];
    for (const it of this.items) {
      if (it.fechaInicio) fechas.push(this.isoToMs(it.fechaInicio));
      if (it.fechaFin) fechas.push(this.isoToMs(it.fechaFin));
    }

    const hoy = new Date();
    let minDate: Date;
    let maxDate: Date;

    if (fechas.length === 0) {
      minDate = new Date(hoy.getFullYear(), hoy.getMonth(), 1);
      maxDate = new Date(hoy.getFullYear(), hoy.getMonth() + 4, 0);
    } else {
      const minMs = Math.min(...fechas);
      const maxMs = Math.max(...fechas);
      const dMin = new Date(minMs);
      const dMax = new Date(maxMs);
      minDate = new Date(dMin.getFullYear(), dMin.getMonth(), 1);
      maxDate = new Date(dMax.getFullYear(), dMax.getMonth() + 1, 0);

      // Asegurar al menos 3 meses visibles para una línea de tiempo clara
      const minSpanEnd = new Date(minDate.getFullYear(), minDate.getMonth() + 3, 0);
      if (maxDate.getTime() < minSpanEnd.getTime()) {
        maxDate = minSpanEnd;
      }
    }

    const cols: GanttColumnaMes[] = [];
    let curY = minDate.getFullYear();
    let curM = minDate.getMonth();
    const endY = maxDate.getFullYear();
    const endM = maxDate.getMonth();

    let safety = 0;
    while ((curY < endY || (curY === endY && curM <= endM)) && safety < 24) {
      const s = new Date(curY, curM, 1).getTime();
      const e = new Date(curY, curM + 1, 0, 23, 59, 59).getTime();
      cols.push({
        anio: curY,
        mes: curM + 1,
        label: `${this.mesesCorto[curM]} ${curY}`,
        startMs: s,
        endMs: e
      });
      curM++;
      if (curM > 11) {
        curM = 0;
        curY++;
      }
      safety++;
    }

    this.ganttMeses = cols;
    this.ganttMinMs = cols.length > 0 ? cols[0].startMs : minDate.getTime();
    this.ganttMaxMs = cols.length > 0 ? cols[cols.length - 1].endMs : maxDate.getTime();

    const hoyMs = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate(), 12, 0, 0).getTime();
    if (hoyMs >= this.ganttMinMs && hoyMs <= this.ganttMaxMs) {
      this.ganttHoyPct = ((hoyMs - this.ganttMinMs) / Math.max(1, this.ganttMaxMs - this.ganttMinMs)) * 100;
    } else {
      this.ganttHoyPct = null;
    }
  }

  get ganttColWidthPx(): number {
    const base = this.ganttZoom === 'compacto' ? 140 : (this.ganttZoom === 'amplio' ? 280 : 200);
    const count = Math.max(1, this.ganttMeses.length);
    return Math.max(base, Math.ceil(760 / count));
  }

  get ganttTimelineWidthPx(): number {
    return Math.max(1, this.ganttMeses.length) * this.ganttColWidthPx;
  }

  getGanttBarStyle(item: TicCronogramaItem): {
    leftPct: number;
    widthPct: number;
    left: string;
    width: string;
    duracion: number;
    labelOnLeft: boolean;
  } | null {
    if (!item.fechaInicio && !item.fechaFin) return null;
    const totalSpan = Math.max(1, this.ganttMaxMs - this.ganttMinMs);
    const startMs = this.isoToMs(item.fechaInicio || item.fechaFin!);
    const endMsRaw = this.isoToMs(item.fechaFin || item.fechaInicio!);
    const endMs = Math.max(startMs, endMsRaw) + 86399000;
    const duracion = Math.max(1, Math.round((endMs - startMs) / 86400000));

    const clampedStart = Math.max(this.ganttMinMs, Math.min(this.ganttMaxMs, startMs));
    const clampedEnd = Math.max(clampedStart + 86400000, Math.min(this.ganttMaxMs, endMs));

    const leftPct = ((clampedStart - this.ganttMinMs) / totalSpan) * 100;
    const widthPct = Math.max(1.2, Math.min(100 - leftPct, ((clampedEnd - clampedStart) / totalSpan) * 100));

    return {
      leftPct,
      widthPct,
      left: `${leftPct.toFixed(2)}%`,
      width: `${widthPct.toFixed(2)}%`,
      duracion,
      labelOnLeft: (leftPct + widthPct) > 74
    };
  }

  // ==================== CREAR / EDITAR / ELIMINAR ====================

  private crearFormularioVacio(): TicCronogramaItem {
    const hoy = this.toIsoDate(new Date());
    const fin = new Date();
    fin.setDate(fin.getDate() + 7);
    return {
      tipoCronograma: this.tipo,
      codigo: '',
      titulo: '',
      faseModulo: '',
      responsable: '',
      prioridad: 'MEDIA',
      estado: 'PENDIENTE',
      fechaInicio: hoy,
      fechaFin: this.toIsoDate(fin),
      avance: 0,
      observaciones: '',
      usuarioCreacion: this.usuarioActual
    };
  }

  abrirModalNuevo(): void {
    this.modoEdicion = false;
    this.editandoId = null;
    this.formItem = this.crearFormularioVacio();
    this.mostrarModalItem = true;
  }

  abrirModalEditar(it: TicCronogramaItem): void {
    this.modoEdicion = true;
    this.editandoId = it.id || null;
    this.formItem = {
      id: it.id,
      tipoCronograma: it.tipoCronograma || this.tipo,
      codigo: it.codigo || '',
      titulo: it.titulo || '',
      faseModulo: it.faseModulo || '',
      responsable: it.responsable || '',
      prioridad: it.prioridad || 'MEDIA',
      estado: it.estado || 'PENDIENTE',
      fechaInicio: it.fechaInicio || '',
      fechaFin: it.fechaFin || '',
      avance: it.avance ?? 0,
      observaciones: it.observaciones || '',
      usuarioCreacion: it.usuarioCreacion || this.usuarioActual
    };
    this.mostrarModalItem = true;
  }

  cerrarModalItem(): void {
    this.mostrarModalItem = false;
  }

  onEstadoFormChange(): void {
    if (this.formItem.estado === 'COMPLETADO') {
      this.formItem.avance = 100;
    } else if (this.formItem.estado === 'PENDIENTE' && this.formItem.avance === 100) {
      this.formItem.avance = 0;
    }
  }

  guardarItem(): void {
    if (!this.formItem.titulo || !this.formItem.titulo.trim()) {
      Swal.fire({
        title: 'Campo requerido',
        text: `Por favor ingresa el nombre de ${this.labelTituloCampo.toLowerCase()}.`,
        icon: 'warning',
        confirmButtonColor: '#059669'
      });
      return;
    }

    this.guardando = true;
    const payload: TicCronogramaItem = {
      ...this.formItem,
      tipoCronograma: this.tipo,
      titulo: this.formItem.titulo.trim(),
      usuarioCreacion: this.usuarioActual
    };

    const obs$ = (this.modoEdicion && this.editandoId)
      ? this.ticService.actualizarCronogramaItem(this.editandoId, payload)
      : this.ticService.crearCronogramaItem(payload);

    obs$.pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.guardando = false;
        this.mostrarModalItem = false;
        this.mostrarToast(this.modoEdicion ? 'Registro actualizado correctamente' : 'Registro agregado al cronograma');
        this.cargarItems();
      },
      error: (err) => {
        this.guardando = false;
        Swal.fire({
          title: 'Error',
          text: err?.error?.error || 'No se pudo guardar el registro.',
          icon: 'error',
          confirmButtonColor: '#059669'
        });
        this.cdr.detectChanges();
      }
    });
  }

  eliminarItem(it: TicCronogramaItem): void {
    if (!it.id) return;
    Swal.fire({
      title: '¿Eliminar registro?',
      html: `Se eliminará <strong>${it.titulo}</strong> del cronograma.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, eliminar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#dc2626',
      cancelButtonColor: '#64748b'
    }).then(res => {
      if (res.isConfirmed && it.id) {
        this.ticService.eliminarCronogramaItem(it.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe({
            next: () => {
              this.mostrarToast('Registro eliminado');
              this.cargarItems();
            },
            error: (err) => {
              Swal.fire({
                title: 'Error',
                text: err?.error?.error || 'No se pudo eliminar el registro.',
                icon: 'error',
                confirmButtonColor: '#059669'
              });
            }
          });
      }
    });
  }

  // ==================== IMPORTAR / EXPORTAR EXCEL (.XLSX) ====================

  exportarExcel(): void {
    if (!isPlatformBrowser(this.platformId)) return;
    if (this.itemsFiltrados.length === 0) {
      Swal.fire({
        title: 'Sin datos para exportar',
        text: 'Agrega o importa registros antes de exportar a Excel, o descarga la plantilla de ejemplo.',
        icon: 'info',
        confirmButtonColor: '#059669'
      });
      return;
    }
    TicExcelUtil.exportarCronogramaXlsx(this.tipo, this.itemsFiltrados);
    this.mostrarToast('Archivo Excel (.xlsx) exportado correctamente');
  }

  descargarPlantilla(): void {
    if (!isPlatformBrowser(this.platformId)) return;
    TicExcelUtil.descargarPlantillaXlsx(this.tipo);
    this.mostrarToast('Plantilla Excel (.xlsx) descargada');
  }

  abrirSelectorExcel(): void {
    if (this.excelFileInput?.nativeElement) {
      this.excelFileInput.nativeElement.value = '';
      this.excelFileInput.nativeElement.click();
    }
  }

  async onArchivoExcelSeleccionado(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files[0];
    if (!file) return;

    try {
      const parsed = await TicExcelUtil.parsearArchivoCronograma(file, this.tipo);
      this.importNombreArchivo = file.name;
      this.importPreviewItems = parsed;
      this.importReemplazar = false;
      this.mostrarModalImport = true;
      this.cdr.detectChanges();
    } catch (err: any) {
      Swal.fire({
        title: 'Error al leer el archivo',
        text: err?.message || 'No se pudo interpretar el archivo Excel. Verifica que sea .xlsx o .csv válido.',
        icon: 'error',
        confirmButtonColor: '#059669'
      });
    }
  }

  cerrarModalImport(): void {
    this.mostrarModalImport = false;
    this.importPreviewItems = [];
    this.importNombreArchivo = '';
  }

  confirmarImportacionExcel(): void {
    if (this.importPreviewItems.length === 0) return;

    this.importando = true;
    this.ticService.importarCronogramaExcel(
      this.tipo,
      this.importPreviewItems,
      this.importReemplazar,
      this.usuarioActual
    ).pipe(takeUntil(this.destroy$)).subscribe({
      next: (resp) => {
        this.importando = false;
        this.mostrarModalImport = false;
        this.items = resp.items || [];
        this.recalcularGantt();
        this.mostrarToast(`Se importaron ${resp.importados} registros desde Excel`);
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.importando = false;
        Swal.fire({
          title: 'Error al importar',
          text: err?.error?.error || 'No se pudieron guardar los registros importados.',
          icon: 'error',
          confirmButtonColor: '#059669'
        });
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== HELPERS DE FORMATO ====================

  etiquetaEstado(e: EstadoCronogramaTic): string {
    return TicExcelUtil.etiquetaEstado(e);
  }

  etiquetaPrioridad(p: PrioridadCronogramaTic): string {
    return TicExcelUtil.etiquetaPrioridad(p);
  }

  formatearFecha(iso?: string | null): string {
    if (!iso || iso.length < 10) return '—';
    const parts = iso.substring(0, 10).split('-');
    if (parts.length !== 3) return iso;
    const mIdx = parseInt(parts[1], 10) - 1;
    const mes = this.mesesCorto[mIdx] || parts[1];
    return `${parts[2]}-${mes}-${parts[0].slice(-2)}`;
  }

  private isoToMs(iso: string): number {
    const parts = iso.substring(0, 10).split('-').map(Number);
    return new Date(parts[0], (parts[1] || 1) - 1, parts[2] || 1).getTime();
  }

  private toIsoDate(d: Date): string {
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  mostrarToast(msg: string): void {
    this.mensajeToast = msg;
    if (this.toastTimer) clearTimeout(this.toastTimer);
    this.toastTimer = setTimeout(() => {
      this.mensajeToast = null;
      this.cdr.detectChanges();
    }, 3200);
  }
}
