import {
  Component,
  OnInit,
  OnDestroy,
  ChangeDetectorRef,
  Inject,
  PLATFORM_ID
} from '@angular/core';
import { CommonModule, Location, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import Swal from 'sweetalert2';

import { TicService } from '../../servicios/tic.service';
import { CronogramaTic } from './cronograma-tic/cronograma-tic';
import {
  DiaCalendarioTic,
  EventoCalendarioTic,
  SubmoduloTic,
  TicActividad,
  TicActividadEntrada,
  TicResumen,
  TicValidarEntradaRequest,
  TipoActividadTic
} from '../../models/tic/tic-actividad.model';

@Component({
  selector: 'app-tic',
  standalone: true,
  imports: [CommonModule, FormsModule, CronogramaTic],
  templateUrl: './tic.html',
  styleUrl: './tic.css'
})
export class Tic implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  // ==================== SUBMÓDULOS DE TIC ====================
  submoduloActivo: SubmoduloTic = 'home';
  sidebarColapsado = false;
  comprasTicExpandido = true;
  cronogramaTicExpandido = true;

  toggleSidebarTic(): void {
    this.sidebarColapsado = !this.sidebarColapsado;
  }

  toggleComprasTic(): void {
    if (this.sidebarColapsado) {
      this.sidebarColapsado = false;
      this.comprasTicExpandido = true;
      return;
    }
    this.comprasTicExpandido = !this.comprasTicExpandido;
  }

  toggleCronogramaTic(): void {
    if (this.sidebarColapsado) {
      this.sidebarColapsado = false;
      this.cronogramaTicExpandido = true;
      return;
    }
    this.cronogramaTicExpandido = !this.cronogramaTicExpandido;
  }

  get esSubmoduloComprasTic(): boolean {
    return this.submoduloActivo === 'actividades'
      || this.submoduloActivo === 'servicios'
      || this.submoduloActivo === 'resumen';
  }

  get esSubmoduloCronogramaTic(): boolean {
    return this.submoduloActivo === 'cronograma-tareas'
      || this.submoduloActivo === 'cronograma-desarrollo';
  }

  get tituloSubmoduloActivo(): string {
    if (this.submoduloActivo === 'home') return 'Home TIC';
    if (this.submoduloActivo === 'servicios') return 'Control de Servicios';
    if (this.submoduloActivo === 'resumen') return 'Resumen TIC';
    if (this.submoduloActivo === 'cronograma-tareas') return 'Cronograma de Tareas';
    if (this.submoduloActivo === 'cronograma-desarrollo') return 'Cronograma de Desarrollo';
    return 'Calendario de Actividades';
  }

  get subtituloSubmoduloActivo(): string {
    if (this.submoduloActivo === 'home') return 'Inicio del Módulo de Tecnologías de la Información y Comunicaciones';
    if (this.submoduloActivo === 'servicios') return 'Matriz consolidada de solicitudes (SS), órdenes (ODS), entradas (ES) y pendientes';
    if (this.submoduloActivo === 'resumen') return 'Indicadores de cumplimiento mensual y alertas de entradas vencidas';
    if (this.submoduloActivo === 'cronograma-tareas') return 'Planificación de tareas operativas TIC con importación y exportación Excel (.xlsx)';
    if (this.submoduloActivo === 'cronograma-desarrollo') return 'Planificación de proyectos y requerimientos de desarrollo con importación y exportación Excel (.xlsx)';
    return 'Vista principal de contratos recurrentes, actividades one-off y validación mensual de ES';
  }

  // ==================== DATOS PRINCIPALES ====================
  actividades: TicActividad[] = [];
  resumen: TicResumen | null = null;
  cargando = false;
  guardando = false;
  error: string | null = null;
  mensajeToast: string | null = null;
  private toastTimer: any = null;
  usuarioActual = '';

  // ==================== FILTROS GLOBALES ====================
  filtroTipo: 'TODOS' | TipoActividadTic = 'TODOS';
  filtroEstadoTabla: 'TODOS' | 'CON_PENDIENTES' | 'AL_DIA' | 'VENCIDAS' = 'TODOS';
  busqueda = '';

  // ==================== CALENDARIO (VENTANA PRINCIPAL) ====================
  vistaCalendario: 'mes' | 'anual' = 'mes';
  anioActual: number;
  mesActual: number; // 1..12
  diasCalendario: DiaCalendarioTic[] = [];
  eventosDelMes: EventoCalendarioTic[] = [];

  readonly diasSemana = ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'];
  readonly meses = [
    { num: 1, nombre: 'Enero', abrev: 'Ene' },
    { num: 2, nombre: 'Febrero', abrev: 'Feb' },
    { num: 3, nombre: 'Marzo', abrev: 'Mar' },
    { num: 4, nombre: 'Abril', abrev: 'Abr' },
    { num: 5, nombre: 'Mayo', abrev: 'May' },
    { num: 6, nombre: 'Junio', abrev: 'Jun' },
    { num: 7, nombre: 'Julio', abrev: 'Jul' },
    { num: 8, nombre: 'Agosto', abrev: 'Ago' },
    { num: 9, nombre: 'Septiembre', abrev: 'Sep' },
    { num: 10, nombre: 'Octubre', abrev: 'Oct' },
    { num: 11, nombre: 'Noviembre', abrev: 'Nov' },
    { num: 12, nombre: 'Diciembre', abrev: 'Dic' }
  ];

  readonly categoriasTic = [
    'Conectividad',
    'Servicios TIC',
    'Licenciamiento',
    'Infraestructura',
    'Soporte y Mantenimiento',
    'Ciberseguridad',
    'Telefonía / Comunicaciones',
    'Hardware / Equipos',
    'Cloud / Hosting',
    'Otro'
  ];

  readonly aniosDisponibles: number[] = [];

  // ==================== MODAL CREAR / EDITAR ACTIVIDAD ====================
  mostrarModalActividad = false;
  modoEdicion = false;
  actividadEditandoId: number | null = null;
  formActividad: TicActividad = this.crearFormularioVacio();
  cantidadesEditadasManual = false;

  // ==================== MODAL VALIDACIÓN DE ENTRADA (ES) ====================
  mostrarModalValidacion = false;
  actividadSeleccionada: TicActividad | null = null;
  entradaSeleccionada: TicActividadEntrada | null = null;
  formValidacion: TicValidarEntradaRequest = {
    validada: true,
    numeroEntrada: '',
    fechaEntrada: '',
    cantidadEntrada: 1,
    observaciones: '',
    usuarioValidacion: ''
  };

  constructor(
    private ticService: TicService,
    private cdr: ChangeDetectorRef,
    private router: Router,
    private route: ActivatedRoute,
    private location: Location,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {
    const hoy = new Date();
    this.anioActual = hoy.getFullYear();
    this.mesActual = hoy.getMonth() + 1;

    for (let y = this.anioActual - 2; y <= this.anioActual + 4; y++) {
      this.aniosDisponibles.push(y);
    }
  }

  ngOnInit(): void {
    this.cargarUsuarioActual();
    this.detectarSubmoduloDesdeRuta();

    this.route.paramMap.pipe(takeUntil(this.destroy$)).subscribe(params => {
      const sub = (params.get('submodulo') || '').toLowerCase();
      this.aplicarSubmoduloDesdeSegmento(sub);
    });

    this.cargarDatos();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    if (this.toastTimer) {
      clearTimeout(this.toastTimer);
    }
  }

  // ==================== INICIALIZACIÓN Y NAVEGACIÓN ====================

  private cargarUsuarioActual(): void {
    if (!isPlatformBrowser(this.platformId)) return;
    try {
      const raw = localStorage.getItem('usuario');
      if (raw) {
        const u = JSON.parse(raw);
        this.usuarioActual = u.usuario || u.nombre || 'TIC';
      }
    } catch {
      this.usuarioActual = 'TIC';
    }
  }

  private detectarSubmoduloDesdeRuta(): void {
    const url = (this.router.url || '').toLowerCase();
    if (url.includes('/tic/actividades') || url.includes('/tic/calendario')) {
      this.submoduloActivo = 'actividades';
    } else if (url.includes('/tic/servicios') || url.includes('/tic/contratos')) {
      this.submoduloActivo = 'servicios';
    } else if (url.includes('/tic/resumen') || url.includes('/tic/indicadores')) {
      this.submoduloActivo = 'resumen';
    } else if (url.includes('/tic/cronograma-tareas')) {
      this.submoduloActivo = 'cronograma-tareas';
    } else if (url.includes('/tic/cronograma-desarrollo')) {
      this.submoduloActivo = 'cronograma-desarrollo';
    } else {
      this.submoduloActivo = 'home';
    }
  }

  private aplicarSubmoduloDesdeSegmento(sub: string): void {
    if (!sub) return;
    if (sub === 'actividades' || sub === 'calendario') {
      this.submoduloActivo = 'actividades';
    } else if (sub === 'servicios' || sub === 'contratos') {
      this.submoduloActivo = 'servicios';
    } else if (sub === 'resumen' || sub === 'indicadores') {
      this.submoduloActivo = 'resumen';
    } else if (sub === 'cronograma-tareas') {
      this.submoduloActivo = 'cronograma-tareas';
    } else if (sub === 'cronograma-desarrollo') {
      this.submoduloActivo = 'cronograma-desarrollo';
    } else {
      this.submoduloActivo = 'home';
    }
    this.cdr.detectChanges();
  }

  cambiarSubmodulo(sub: SubmoduloTic): void {
    this.submoduloActivo = sub;
    if (this.router.url.startsWith('/app/tic')) {
      this.router.navigate(['/app', 'tic', sub], { replaceUrl: true });
    }
    if (sub === 'resumen') {
      this.cargarResumen();
    }
    this.cdr.detectChanges();
  }

  regresar(): void {
    if (isPlatformBrowser(this.platformId) && window.history.length > 1) {
      this.location.back();
    } else {
      this.router.navigate(['/home']);
    }
  }

  // ==================== CARGA DE DATOS ====================

  cargarDatos(): void {
    this.cargando = true;
    this.error = null;

    this.ticService.getActividades().pipe(takeUntil(this.destroy$)).subscribe({
      next: (data) => {
        this.actividades = data || [];
        this.cargando = false;
        this.reconstruirCalendario();
        this.cargarResumen();
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error cargando actividades TIC:', err);
        this.error = err?.error?.error || 'No se pudieron cargar las actividades del módulo TIC. Verifica que el backend esté activo.';
        this.cargando = false;
        this.reconstruirCalendario();
        this.cdr.detectChanges();
      }
    });
  }

  cargarResumen(): void {
    this.ticService.getResumen(this.anioActual, this.mesActual)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (res) => {
          this.resumen = res;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error cargando resumen TIC:', err);
        }
      });
  }

  // ==================== FILTROS Y CONTEOS ====================

  get actividadesFiltradas(): TicActividad[] {
    const q = this.busqueda.trim().toLowerCase();
    return this.actividades.filter(act => {
      if (this.filtroTipo !== 'TODOS' && act.tipoActividad !== this.filtroTipo) {
        return false;
      }
      if (q) {
        const texto = [
          act.consecutivo != null ? String(act.consecutivo) : '',
          act.servicio || '',
          act.solicitud || '',
          act.orden || '',
          act.ultimaEntrada || '',
          act.categoria || '',
          act.observaciones || ''
        ].join(' ').toLowerCase();
        if (!texto.includes(q)) return false;
      }
      return true;
    });
  }

  get actividadesTabla(): TicActividad[] {
    return this.actividadesFiltradas.filter(act => {
      if (this.filtroEstadoTabla === 'CON_PENDIENTES') {
        return (act.cantPendiente ?? 0) > 0;
      }
      if (this.filtroEstadoTabla === 'AL_DIA') {
        return (act.cantPendiente ?? 0) === 0;
      }
      if (this.filtroEstadoTabla === 'VENCIDAS') {
        return (act.entradasVencidas ?? 0) > 0;
      }
      return true;
    });
  }

  get conteoTotal(): number {
    return this.actividades.length;
  }

  get conteoRecurrentes(): number {
    return this.actividades.filter(a => a.tipoActividad === 'RECURRENTE').length;
  }

  get conteoOneOff(): number {
    return this.actividades.filter(a => a.tipoActividad === 'ONE_OFF').length;
  }

  get totalVencidasGlobal(): number {
    return this.actividadesFiltradas.reduce((acc, a) => acc + (a.entradasVencidas || 0), 0);
  }

  get entradasMesStats(): { total: number; validadas: number; pendientes: number; vencidas: number } {
    let validadas = 0;
    let pendientes = 0;
    let vencidas = 0;
    for (const ev of this.eventosDelMes) {
      if (ev.entrada.validada) {
        validadas++;
      } else if (ev.entrada.estadoEntrada === 'VENCIDA') {
        vencidas++;
      } else {
        pendientes++;
      }
    }
    return {
      total: this.eventosDelMes.length,
      validadas,
      pendientes,
      vencidas
    };
  }

  get alertasEntradasAtrasadas(): EventoCalendarioTic[] {
    const lista: EventoCalendarioTic[] = [];
    for (const act of this.actividadesFiltradas) {
      for (const ent of act.entradas || []) {
        if (!ent.validada && (ent.estadoEntrada === 'VENCIDA' || ent.estadoEntrada === 'PENDIENTE')) {
          lista.push({ actividad: act, entrada: ent });
        }
      }
    }
    return lista.sort((a, b) => a.entrada.fechaProgramada.localeCompare(b.entrada.fechaProgramada));
  }

  cambiarFiltroTipo(tipo: 'TODOS' | TipoActividadTic): void {
    this.filtroTipo = tipo;
    this.reconstruirCalendario();
  }

  onBusquedaChange(): void {
    this.reconstruirCalendario();
  }

  // ==================== LÓGICA DEL CALENDARIO ====================

  get nombreMesActual(): string {
    const found = this.meses.find(m => m.num === this.mesActual);
    return found ? found.nombre : '';
  }

  mesAnterior(): void {
    if (this.mesActual === 1) {
      this.mesActual = 12;
      this.anioActual--;
    } else {
      this.mesActual--;
    }
    this.reconstruirCalendario();
    this.cargarResumen();
  }

  mesSiguiente(): void {
    if (this.mesActual === 12) {
      this.mesActual = 1;
      this.anioActual++;
    } else {
      this.mesActual++;
    }
    this.reconstruirCalendario();
    this.cargarResumen();
  }

  irAHoy(): void {
    const hoy = new Date();
    this.anioActual = hoy.getFullYear();
    this.mesActual = hoy.getMonth() + 1;
    this.reconstruirCalendario();
    this.cargarResumen();
  }

  onCambioPeriodoSelect(): void {
    this.reconstruirCalendario();
    this.cargarResumen();
  }

  cambiarAnio(delta: number): void {
    this.anioActual += delta;
    if (!this.aniosDisponibles.includes(this.anioActual)) {
      this.aniosDisponibles.push(this.anioActual);
      this.aniosDisponibles.sort((a, b) => a - b);
    }
    this.reconstruirCalendario();
    this.cargarResumen();
  }

  reconstruirCalendario(): void {
    const eventosPorFecha = new Map<string, EventoCalendarioTic[]>();
    const delMes: EventoCalendarioTic[] = [];

    for (const act of this.actividadesFiltradas) {
      for (const ent of act.entradas || []) {
        if (ent.anio === this.anioActual && ent.mes === this.mesActual) {
          const ev: EventoCalendarioTic = { actividad: act, entrada: ent };
          delMes.push(ev);
          const key = ent.fechaProgramada;
          if (!eventosPorFecha.has(key)) {
            eventosPorFecha.set(key, []);
          }
          eventosPorFecha.get(key)!.push(ev);
        }
      }
    }

    // Ordenar panel lateral: vencidas -> pendientes -> programadas -> validadas
    const pesoEstado = (e: TicActividadEntrada): number => {
      if (e.estadoEntrada === 'VENCIDA') return 1;
      if (e.estadoEntrada === 'PENDIENTE') return 2;
      if (e.estadoEntrada === 'PROGRAMADA') return 3;
      return 4;
    };
    this.eventosDelMes = delMes.sort((a, b) => {
      const diff = pesoEstado(a.entrada) - pesoEstado(b.entrada);
      if (diff !== 0) return diff;
      return a.entrada.fechaProgramada.localeCompare(b.entrada.fechaProgramada);
    });

    // Construir cuadrícula Lunes a Domingo (42 días = 6 semanas)
    const hoyIso = this.toIsoDate(new Date());
    const primerDiaMes = new Date(this.anioActual, this.mesActual - 1, 1);
    const diaSemanaJs = primerDiaMes.getDay(); // 0=Dom, 1=Lun, ...
    const offsetLunes = (diaSemanaJs + 6) % 7; // 0=Lun .. 6=Dom

    const dias: DiaCalendarioTic[] = [];
    const fechaInicioGrid = new Date(this.anioActual, this.mesActual - 1, 1 - offsetLunes);

    for (let i = 0; i < 42; i++) {
      const d = new Date(fechaInicioGrid.getFullYear(), fechaInicioGrid.getMonth(), fechaInicioGrid.getDate() + i);
      const iso = this.toIsoDate(d);
      const esMesActual = (d.getFullYear() === this.anioActual && (d.getMonth() + 1) === this.mesActual);
      dias.push({
        fecha: iso,
        dia: d.getDate(),
        esMesActual,
        esHoy: iso === hoyIso,
        eventos: eventosPorFecha.get(iso) || []
      });
    }

    this.diasCalendario = dias;
  }

  obtenerEntradaMesAnual(act: TicActividad, mes: number): TicActividadEntrada | null {
    if (!act.entradas) return null;
    return act.entradas.find(e => e.anio === this.anioActual && e.mes === mes) || null;
  }

  // ==================== MODAL CREAR / EDITAR ACTIVIDAD ====================

  private crearFormularioVacio(fechaInicial?: string): TicActividad {
    const hoyIso = this.toIsoDate(new Date());
    const fechaBase = fechaInicial || hoyIso;
    const dia = Math.min(parseInt(fechaBase.substring(8, 10), 10) || 5, 28);
    return {
      consecutivo: null,
      servicio: '',
      tipoActividad: 'RECURRENTE',
      categoria: 'Conectividad',
      contratoMeses: 12,
      solicitud: '',
      cantidades: 12,
      fechaSs: hoyIso,
      orden: '',
      fechaInicio: fechaBase,
      diaCorte: dia,
      ultimaEntrada: '',
      fechaUltEs: '',
      observaciones: '',
      estado: 'ACTIVO',
      usuarioCreacion: this.usuarioActual
    };
  }

  abrirModalNuevaActividad(fechaPreseleccionada?: string): void {
    this.modoEdicion = false;
    this.actividadEditandoId = null;
    this.cantidadesEditadasManual = false;
    this.formActividad = this.crearFormularioVacio(fechaPreseleccionada);
    this.mostrarModalActividad = true;
  }

  abrirModalEditarActividad(act: TicActividad): void {
    this.modoEdicion = true;
    this.actividadEditandoId = act.id || null;
    this.cantidadesEditadasManual = true;
    this.formActividad = {
      id: act.id,
      consecutivo: act.consecutivo ?? null,
      servicio: act.servicio,
      tipoActividad: act.tipoActividad,
      categoria: act.categoria || 'Servicios TIC',
      contratoMeses: act.contratoMeses || 1,
      solicitud: act.solicitud || '',
      cantidades: act.cantidades || 1,
      fechaSs: act.fechaSs || '',
      orden: act.orden || '',
      fechaInicio: act.fechaInicio || this.toIsoDate(new Date()),
      diaCorte: act.diaCorte || 5,
      ultimaEntrada: act.ultimaEntrada || '',
      fechaUltEs: act.fechaUltEs || '',
      observaciones: act.observaciones || '',
      estado: act.estado || 'ACTIVO',
      usuarioCreacion: act.usuarioCreacion || this.usuarioActual
    };
    this.mostrarModalActividad = true;
  }

  cerrarModalActividad(): void {
    this.mostrarModalActividad = false;
  }

  seleccionarTipoEnForm(tipo: TipoActividadTic): void {
    this.formActividad.tipoActividad = tipo;
    if (tipo === 'ONE_OFF') {
      this.formActividad.contratoMeses = 1;
      if (!this.cantidadesEditadasManual) {
        this.formActividad.cantidades = 1;
      }
    } else {
      if (!this.formActividad.contratoMeses || this.formActividad.contratoMeses <= 1) {
        this.formActividad.contratoMeses = 12;
      }
      if (!this.cantidadesEditadasManual) {
        this.formActividad.cantidades = this.formActividad.contratoMeses;
      }
    }
  }

  seleccionarDuracionRapida(meses: number): void {
    this.formActividad.contratoMeses = meses;
    if (!this.cantidadesEditadasManual) {
      this.formActividad.cantidades = meses;
    }
  }

  onContratoMesesChange(): void {
    if (!this.cantidadesEditadasManual && this.formActividad.tipoActividad === 'RECURRENTE') {
      this.formActividad.cantidades = this.formActividad.contratoMeses || 1;
    }
  }

  onFechaInicioChange(): void {
    if (this.formActividad.fechaInicio && this.formActividad.fechaInicio.length >= 10) {
      const d = parseInt(this.formActividad.fechaInicio.substring(8, 10), 10);
      if (!isNaN(d) && d >= 1) {
        this.formActividad.diaCorte = Math.min(d, 28);
      }
    }
  }

  cargarEjemploInternet(): void {
    const anio = this.anioActual;
    this.formActividad = {
      consecutivo: 9,
      servicio: 'Internet Principal',
      tipoActividad: 'RECURRENTE',
      categoria: 'Conectividad',
      contratoMeses: 12,
      solicitud: '3807',
      cantidades: 12,
      fechaSs: `${anio - 1}-12-30`,
      orden: 'ODS - 9860',
      fechaInicio: `${anio}-01-08`,
      diaCorte: 8,
      ultimaEntrada: 'ES-15473',
      fechaUltEs: `${anio}-01-08`,
      observaciones: 'Servicio de enlace dedicado de internet principal (contrato 12 meses)',
      estado: 'ACTIVO',
      usuarioCreacion: this.usuarioActual
    };
    this.cantidadesEditadasManual = false;
  }

  guardarActividad(): void {
    if (!this.formActividad.servicio || !this.formActividad.servicio.trim()) {
      Swal.fire({
        title: 'Campo requerido',
        text: 'Por favor ingresa el Nombre del servicio.',
        icon: 'warning',
        confirmButtonColor: '#059669'
      });
      return;
    }

    if (!this.formActividad.cantidades || this.formActividad.cantidades < 1) {
      Swal.fire({
        title: 'Cantidad inválida',
        text: 'Las cantidades deben ser al menos 1.',
        icon: 'warning',
        confirmButtonColor: '#059669'
      });
      return;
    }

    if (!this.formActividad.fechaInicio) {
      this.formActividad.fechaInicio = this.toIsoDate(new Date());
    }

    this.guardando = true;
    const payload: TicActividad = {
      ...this.formActividad,
      servicio: this.formActividad.servicio.trim(),
      fechaSs: this.formActividad.fechaSs || this.toIsoDate(new Date()),
      contratoMeses: this.formActividad.tipoActividad === 'ONE_OFF' ? 1 : (this.formActividad.contratoMeses || 12),
      usuarioCreacion: this.usuarioActual
    };

    const obs$ = (this.modoEdicion && this.actividadEditandoId)
      ? this.ticService.actualizarActividad(this.actividadEditandoId, payload)
      : this.ticService.crearActividad(payload);

    obs$.pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.guardando = false;
        this.mostrarModalActividad = false;
        this.mostrarToast(
          this.modoEdicion
            ? 'Actividad actualizada correctamente'
            : `Actividad "${payload.servicio}" agregada al calendario`
        );
        this.cargarDatos();
      },
      error: (err) => {
        this.guardando = false;
        const msg = err?.error?.error || 'No se pudo guardar la actividad TIC.';
        Swal.fire({
          title: 'Error',
          text: msg,
          icon: 'error',
          confirmButtonColor: '#059669'
        });
        this.cdr.detectChanges();
      }
    });
  }

  eliminarActividad(act: TicActividad): void {
    if (!act.id) return;
    Swal.fire({
      title: '¿Eliminar actividad?',
      html: `Se eliminará <strong>${act.servicio}</strong> y su programación mensual del calendario.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Sí, eliminar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#dc2626',
      cancelButtonColor: '#64748b'
    }).then(result => {
      if (result.isConfirmed && act.id) {
        this.ticService.eliminarActividad(act.id).pipe(takeUntil(this.destroy$)).subscribe({
          next: () => {
            if (this.actividadSeleccionada?.id === act.id) {
              this.cerrarModalValidacion();
            }
            this.mostrarToast(`Actividad "${act.servicio}" eliminada`);
            this.cargarDatos();
          },
          error: (err) => {
            Swal.fire({
              title: 'Error',
              text: err?.error?.error || 'No se pudo eliminar la actividad.',
              icon: 'error',
              confirmButtonColor: '#059669'
            });
          }
        });
      }
    });
  }

  // ==================== MODAL VALIDACIÓN DE ENTRADAS MENSUALES (ES) ====================

  abrirValidacion(act: TicActividad, entrada?: TicActividadEntrada | null): void {
    this.actividadSeleccionada = act;
    const entradas = act.entradas || [];
    let target: TicActividadEntrada | null = entrada || null;

    if (!target && entradas.length > 0) {
      // Buscar el mes actual, si no la primera pendiente, si no la última
      target =
        entradas.find(e => e.anio === this.anioActual && e.mes === this.mesActual) ||
        entradas.find(e => !e.validada) ||
        entradas[entradas.length - 1];
    }

    if (!target) {
      Swal.fire({
        title: 'Sin períodos programados',
        text: 'Esta actividad no tiene períodos generados aún.',
        icon: 'info',
        confirmButtonColor: '#059669'
      });
      return;
    }

    this.seleccionarEntradaEnModal(target);
    this.mostrarModalValidacion = true;
  }

  seleccionarEntradaEnModal(ent: TicActividadEntrada): void {
    this.entradaSeleccionada = ent;
    this.formValidacion = {
      validada: ent.validada ? true : true,
      numeroEntrada: ent.numeroEntrada || '',
      fechaEntrada: ent.fechaEntrada || this.toIsoDate(new Date()),
      cantidadEntrada: ent.cantidadEntrada || 1,
      observaciones: ent.observaciones || '',
      usuarioValidacion: this.usuarioActual
    };
  }

  cerrarModalValidacion(): void {
    this.mostrarModalValidacion = false;
    this.actividadSeleccionada = null;
    this.entradaSeleccionada = null;
  }

  guardarValidacionEntrada(): void {
    if (!this.entradaSeleccionada) return;

    if (this.formValidacion.validada && (!this.formValidacion.numeroEntrada || !this.formValidacion.numeroEntrada.trim())) {
      Swal.fire({
        title: 'Número de entrada requerido',
        text: 'Ingresa el número de Entrada de Servicio (ej. ES-15473) para validar este mes.',
        icon: 'warning',
        confirmButtonColor: '#059669'
      });
      return;
    }

    this.guardando = true;
    const payload: TicValidarEntradaRequest = {
      ...this.formValidacion,
      numeroEntrada: this.formValidacion.validada ? (this.formValidacion.numeroEntrada || '').trim() : null,
      fechaEntrada: this.formValidacion.validada ? (this.formValidacion.fechaEntrada || this.toIsoDate(new Date())) : null,
      cantidadEntrada: this.formValidacion.cantidadEntrada || 1,
      usuarioValidacion: this.usuarioActual
    };

    const entradaIdActual = this.entradaSeleccionada.id;

    this.ticService.validarEntrada(entradaIdActual, payload)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (actividadActualizada) => {
          this.guardando = false;
          // Actualizar en memoria la actividad y el modal
          const idx = this.actividades.findIndex(a => a.id === actividadActualizada.id);
          if (idx >= 0) {
            this.actividades[idx] = actividadActualizada;
          }
          this.actividadSeleccionada = actividadActualizada;
          const nuevaEnt = (actividadActualizada.entradas || []).find(e => e.id === entradaIdActual) || null;
          if (nuevaEnt) {
            this.entradaSeleccionada = nuevaEnt;
          }
          this.reconstruirCalendario();
          this.cargarResumen();

          this.mostrarToast(
            payload.validada
              ? `Entrada ${payload.numeroEntrada} validada correctamente`
              : 'Validación revertida a pendiente'
          );
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.guardando = false;
          Swal.fire({
            title: 'Error al validar',
            text: err?.error?.error || 'No se pudo guardar la validación de entrada.',
            icon: 'error',
            confirmButtonColor: '#059669'
          });
          this.cdr.detectChanges();
        }
      });
  }

  revertirValidacion(): void {
    if (!this.entradaSeleccionada) return;
    this.formValidacion.validada = false;
    this.guardarValidacionEntrada();
  }

  // ==================== EXPORTACIÓN CSV (EXCEL) ====================

  exportarCsv(): void {
    if (!isPlatformBrowser(this.platformId)) return;
    const filas = this.actividadesTabla;
    if (filas.length === 0) return;

    const headers = [
      '#',
      'Servicio',
      'Tipo',
      'Categoría',
      'Contrato (Meses)',
      'Solicitud',
      'Cantidades',
      'Fecha SS',
      'Orden',
      'Última entrada',
      'Fecha ult ES',
      'Cant. pendiente',
      'Avance (%)',
      'Observaciones'
    ];

    const escapeCsv = (val: any): string => {
      const s = val == null ? '' : String(val);
      return `"${s.replace(/"/g, '""')}"`;
    };

    const lines = [
      headers.map(escapeCsv).join(';'),
      ...filas.map(a => [
        a.consecutivo ?? a.id ?? '',
        a.servicio,
        a.tipoActividad === 'ONE_OFF' ? 'One-off' : 'Recurrente',
        a.categoria || '',
        a.contratoMeses,
        a.solicitud || '',
        a.cantidades,
        this.formatearFechaCorta(a.fechaSs),
        a.orden || '',
        a.ultimaEntrada || '',
        this.formatearFechaCorta(a.fechaUltEs),
        a.cantPendiente ?? 0,
        `${a.porcentajeAvance ?? 0}%`,
        a.observaciones || ''
      ].map(escapeCsv).join(';'))
    ];

    const blob = new Blob(['\uFEFF' + lines.join('\r\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `TIC_Control_Servicios_${this.toIsoDate(new Date())}.csv`;
    link.click();
    URL.revokeObjectURL(url);
    this.mostrarToast('Archivo CSV exportado para Excel');
  }

  // ==================== HELPERS DE FORMATO ====================

  formatearFechaCorta(iso?: string | null): string {
    if (!iso || iso.length < 10) return '—';
    const parts = iso.substring(0, 10).split('-');
    if (parts.length !== 3) return iso;
    const dia = parts[2];
    const mesIdx = parseInt(parts[1], 10);
    const abrev = this.meses.find(m => m.num === mesIdx)?.abrev?.toLowerCase() || parts[1];
    return `${dia}-${abrev}`;
  }

  formatearFechaCompleta(iso?: string | null): string {
    if (!iso || iso.length < 10) return '—';
    const parts = iso.substring(0, 10).split('-');
    if (parts.length !== 3) return iso;
    const dia = parts[2];
    const mesIdx = parseInt(parts[1], 10);
    const abrev = this.meses.find(m => m.num === mesIdx)?.abrev || parts[1];
    return `${dia} ${abrev} ${parts[0]}`;
  }

  nombreCortoMes(mes: number): string {
    return this.meses.find(m => m.num === mes)?.abrev || String(mes);
  }

  nombreCompletoMes(mes: number): string {
    return this.meses.find(m => m.num === mes)?.nombre || String(mes);
  }

  private toIsoDate(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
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
