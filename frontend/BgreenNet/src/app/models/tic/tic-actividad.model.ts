export type TipoActividadTic = 'RECURRENTE' | 'ONE_OFF';

export type EstadoEntradaTic = 'VALIDADA' | 'PENDIENTE' | 'VENCIDA' | 'PROGRAMADA';

export type SubmoduloTic =
  | 'home'
  | 'actividades'
  | 'servicios'
  | 'resumen'
  | 'cronograma-tareas'
  | 'cronograma-desarrollo';

export type TipoCronogramaTic = 'TAREAS' | 'DESARROLLO';
export type PrioridadCronogramaTic = 'BAJA' | 'MEDIA' | 'ALTA' | 'CRITICA';
export type EstadoCronogramaTic = 'PENDIENTE' | 'EN_PROGRESO' | 'EN_REVISION' | 'COMPLETADO' | 'BLOQUEADO';

export interface TicCronogramaItem {
  id?: number;
  tipoCronograma: TipoCronogramaTic;
  codigo?: string | null;
  titulo: string;
  faseModulo?: string | null;
  responsable?: string | null;
  prioridad: PrioridadCronogramaTic;
  estado: EstadoCronogramaTic;
  fechaInicio?: string | null;   // YYYY-MM-DD
  fechaFin?: string | null;      // YYYY-MM-DD
  avance: number;                // 0..100
  observaciones?: string | null;
  activo?: boolean;
  usuarioCreacion?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
  duracionDias?: number | null;
}

export interface TicCronogramaImportResponse {
  importados: number;
  totalActual: number;
  items: TicCronogramaItem[];
}

export interface TicActividadEntrada {
  id: number;
  idActividad: number;
  numeroMes: number;
  anio: number;
  mes: number;
  fechaProgramada: string;       // YYYY-MM-DD
  validada: boolean;
  numeroEntrada: string | null;  // Ej: ES-15473
  fechaEntrada: string | null;   // YYYY-MM-DD
  cantidadEntrada: number;
  observaciones: string | null;
  usuarioValidacion?: string | null;
  fechaValidacion?: string | null;
  estadoEntrada: EstadoEntradaTic;

  // Contexto de la actividad padre
  servicio?: string;
  tipoActividad?: TipoActividadTic;
  orden?: string | null;
  solicitud?: string | null;
  contratoMeses?: number;
}

export interface TicActividad {
  id?: number;
  consecutivo?: number | null;
  servicio: string;
  tipoActividad: TipoActividadTic;
  categoria?: string | null;
  contratoMeses: number;
  solicitud?: string | null;
  cantidades: number;
  fechaSs?: string | null;       // YYYY-MM-DD
  orden?: string | null;
  fechaInicio: string;           // YYYY-MM-DD
  diaCorte: number;
  ultimaEntrada?: string | null;
  fechaUltEs?: string | null;    // YYYY-MM-DD
  cantPendiente?: number;
  observaciones?: string | null;
  estado?: string;
  activo?: boolean;
  usuarioCreacion?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;

  // Métricas calculadas
  entradasValidadas?: number;
  entradasPendientes?: number;
  entradasVencidas?: number;
  porcentajeAvance?: number;

  entradas?: TicActividadEntrada[];
}

export interface TicValidarEntradaRequest {
  validada: boolean;
  numeroEntrada: string | null;
  fechaEntrada: string | null;
  cantidadEntrada: number;
  observaciones: string | null;
  usuarioValidacion?: string | null;
}

export interface TicCumplimientoMes {
  mes: number;
  nombre: string;
  abrev: string;
  programadas: number;
  validadas: number;
  pendientes: number;
  porcentaje: number;
}

export interface TicResumen {
  totalActividades: number;
  totalRecurrentes: number;
  totalOneOff: number;
  actividadesCompletadas: number;
  actividadesActivas: number;
  entradasMesProgramadas: number;
  entradasMesValidadas: number;
  entradasMesPendientes: number;
  entradasVencidasTotal: number;
  totalCantidadPendiente: number;
  porcentajeCumplimientoMes: number;
  cumplimientoMensual: TicCumplimientoMes[];
}

export interface DiaCalendarioTic {
  fecha: string;                 // YYYY-MM-DD
  dia: number;
  esMesActual: boolean;
  esHoy: boolean;
  eventos: EventoCalendarioTic[];
}

export interface EventoCalendarioTic {
  actividad: TicActividad;
  entrada: TicActividadEntrada;
}
