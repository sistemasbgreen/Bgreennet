import * as fflate from 'fflate';
import {
  EstadoCronogramaTic,
  PrioridadCronogramaTic,
  TicCronogramaItem,
  TipoCronogramaTic
} from '../models/tic/tic-actividad.model';

export interface ExcelColumnSpec {
  header: string;
  width: number;
}

/**
 * Utilidad ligera y nativa (sin dependencias extra, basada en fflate)
 * para exportar e importar archivos reales de Excel (.xlsx) y CSV (.csv)
 * en el Módulo Cronograma TIC (Tareas y Desarrollo).
 */
export class TicExcelUtil {
  private static readonly MONTHS_ES: Record<string, number> = {
    ene: 1, enero: 1, jan: 1,
    feb: 2, febrero: 2,
    mar: 3, marzo: 3,
    abr: 4, abril: 4, apr: 4,
    may: 5, mayo: 5,
    jun: 6, junio: 6,
    jul: 7, julio: 7,
    ago: 8, agosto: 8, aug: 8,
    sep: 9, sept: 9, septiembre: 9, set: 9,
    oct: 10, octubre: 10,
    nov: 11, noviembre: 11,
    dic: 12, diciembre: 12, dec: 12
  };

  // =========================================================================
  // EXPORTAR A EXCEL REAL (.XLSX)
  // =========================================================================

  static exportarCronogramaXlsx(
    tipo: TipoCronogramaTic,
    items: TicCronogramaItem[],
    fileName?: string
  ): void {
    const esDesarrollo = tipo === 'DESARROLLO';
    const sheetName = esDesarrollo ? 'Cronograma Desarrollo' : 'Cronograma Tareas';

    const columns: ExcelColumnSpec[] = [
      { header: 'Código', width: 14 },
      { header: esDesarrollo ? 'Requerimiento / Desarrollo' : 'Tarea / Actividad', width: 38 },
      { header: esDesarrollo ? 'Módulo / Sprint' : 'Área / Fase', width: 22 },
      { header: 'Responsable', width: 22 },
      { header: 'Prioridad', width: 13 },
      { header: 'Estado', width: 16 },
      { header: 'Fecha Inicio', width: 15 },
      { header: 'Fecha Fin', width: 15 },
      { header: 'Avance (%)', width: 13 },
      { header: 'Observaciones', width: 38 }
    ];

    const rows: (string | number)[][] = items.map(it => [
      it.codigo || '',
      it.titulo || '',
      it.faseModulo || '',
      it.responsable || '',
      this.etiquetaPrioridad(it.prioridad),
      this.etiquetaEstado(it.estado),
      it.fechaInicio || '',
      it.fechaFin || '',
      Number(it.avance ?? 0),
      it.observaciones || ''
    ]);

    const blob = this.generarWorkbookXlsx(sheetName, columns, rows);
    const hoy = new Date().toISOString().substring(0, 10);
    const defaultName = esDesarrollo
      ? `Cronograma_Desarrollo_TIC_${hoy}.xlsx`
      : `Cronograma_Tareas_TIC_${hoy}.xlsx`;
    this.descargarBlob(blob, fileName || defaultName);
  }

  static descargarPlantillaXlsx(tipo: TipoCronogramaTic): void {
    const hoy = new Date();
    const y = hoy.getFullYear();
    const m = String(hoy.getMonth() + 1).padStart(2, '0');

    const ejemplos: TicCronogramaItem[] = tipo === 'DESARROLLO'
      ? [
          {
            tipoCronograma: 'DESARROLLO',
            codigo: 'DEV-001',
            titulo: 'Módulo de Cronograma TIC e Importación Excel',
            faseModulo: 'BgreenNet - Sprint 1',
            responsable: 'Equipo Desarrollo TIC',
            prioridad: 'ALTA',
            estado: 'EN_PROGRESO',
            fechaInicio: `${y}-${m}-01`,
            fechaFin: `${y}-${m}-15`,
            avance: 60,
            observaciones: 'Incluye exportación e importación de archivos .xlsx'
          },
          {
            tipoCronograma: 'DESARROLLO',
            codigo: 'DEV-002',
            titulo: 'Integración API reportes automáticos Siesa',
            faseModulo: 'Integraciones - Sprint 2',
            responsable: 'Desarrollador Backend',
            prioridad: 'MEDIA',
            estado: 'PENDIENTE',
            fechaInicio: `${y}-${m}-16`,
            fechaFin: `${y}-${m}-28`,
            avance: 0,
            observaciones: 'Validar credenciales y pruebas en ambiente Dev'
          }
        ]
      : [
          {
            tipoCronograma: 'TAREAS',
            codigo: 'TAR-001',
            titulo: 'Mantenimiento preventivo switches de red planta',
            faseModulo: 'Infraestructura',
            responsable: 'Soporte TIC',
            prioridad: 'ALTA',
            estado: 'EN_PROGRESO',
            fechaInicio: `${y}-${m}-02`,
            fechaFin: `${y}-${m}-10`,
            avance: 50,
            observaciones: 'Coordinar ventana de mantenimiento con producción'
          },
          {
            tipoCronograma: 'TAREAS',
            codigo: 'TAR-002',
            titulo: 'Revisión de respaldos y políticas de backup',
            faseModulo: 'Seguridad',
            responsable: 'Administrador TIC',
            prioridad: 'CRITICA',
            estado: 'PENDIENTE',
            fechaInicio: `${y}-${m}-12`,
            fechaFin: `${y}-${m}-20`,
            avance: 0,
            observaciones: 'Verificar restauración de bases de datos críticas'
          }
        ];

    const nombre = tipo === 'DESARROLLO'
      ? 'Plantilla_Cronograma_Desarrollo_TIC.xlsx'
      : 'Plantilla_Cronograma_Tareas_TIC.xlsx';

    this.exportarCronogramaXlsx(tipo, ejemplos, nombre);
  }

  private static generarWorkbookXlsx(
    sheetName: string,
    columns: ExcelColumnSpec[],
    rows: (string | number)[][]
  ): Blob {
    const safeSheetName = sheetName.replace(/[\\/?*[\]:]/g, '').substring(0, 31) || 'Cronograma';
    const lastCol = this.colIndexToLetter(columns.length - 1);
    const totalRows = rows.length + 1;

    const colsXml = columns
      .map((c, idx) => `<col min="${idx + 1}" max="${idx + 1}" width="${c.width}" customWidth="1"/>`)
      .join('');

    const headerCellsXml = columns
      .map((c, idx) => {
        const ref = `${this.colIndexToLetter(idx)}1`;
        return `<c r="${ref}" s="1" t="inlineStr"><is><t>${this.escapeXml(c.header)}</t></is></c>`;
      })
      .join('');

    const dataRowsXml = rows
      .map((row, rIdx) => {
        const rowNum = rIdx + 2;
        const cells = columns.map((_, cIdx) => {
          const ref = `${this.colIndexToLetter(cIdx)}${rowNum}`;
          const val = row[cIdx];
          if (typeof val === 'number' && !isNaN(val)) {
            return `<c r="${ref}" s="2"><v>${val}</v></c>`;
          }
          const strVal = val == null ? '' : String(val);
          return `<c r="${ref}" s="2" t="inlineStr"><is><t xml:space="preserve">${this.escapeXml(strVal)}</t></is></c>`;
        }).join('');
        return `<row r="${rowNum}" ht="20" customHeight="1">${cells}</row>`;
      })
      .join('');

    const sheetXml =
      `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>` +
      `<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">` +
      `<sheetViews><sheetView workbookViewId="0"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>` +
      `<sheetFormatPr defaultRowHeight="20"/>` +
      `<cols>${colsXml}</cols>` +
      `<sheetData>` +
      `<row r="1" ht="26" customHeight="1">${headerCellsXml}</row>` +
      `${dataRowsXml}` +
      `</sheetData>` +
      `<autoFilter ref="A1:${lastCol}${totalRows}"/>` +
      `</worksheet>`;

    const stylesXml =
      `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>` +
      `<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">` +
      `<fonts count="2">` +
      `  <font><sz val="10"/><color rgb="FF1E293B"/><name val="Calibri"/></font>` +
      `  <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>` +
      `</fonts>` +
      `<fills count="3">` +
      `  <fill><patternFill patternType="none"/></fill>` +
      `  <fill><patternFill patternType="gray125"/></fill>` +
      `  <fill><patternFill patternType="solid"><fgColor rgb="FF065F46"/><bgColor indexed="64"/></patternFill></fill>` +
      `</fills>` +
      `<borders count="2">` +
      `  <border><left/><right/><top/><bottom/><diagonal/></border>` +
      `  <border>` +
      `    <left style="thin"><color rgb="FFE2E8F0"/></left>` +
      `    <right style="thin"><color rgb="FFE2E8F0"/></right>` +
      `    <top style="thin"><color rgb="FFE2E8F0"/></top>` +
      `    <bottom style="thin"><color rgb="FFE2E8F0"/></bottom>` +
      `    <diagonal/>` +
      `  </border>` +
      `</borders>` +
      `<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>` +
      `<cellXfs count="3">` +
      `  <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>` +
      `  <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>` +
      `  <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment vertical="center" wrapText="1"/></xf>` +
      `</cellXfs>` +
      `</styleSheet>`;

    const workbookXml =
      `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>` +
      `<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">` +
      `<sheets><sheet name="${this.escapeXml(safeSheetName)}" sheetId="1" r:id="rId1"/></sheets>` +
      `</workbook>`;

    const workbookRelsXml =
      `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>` +
      `<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">` +
      `<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>` +
      `<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>` +
      `</Relationships>`;

    const rootRelsXml =
      `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>` +
      `<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">` +
      `<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>` +
      `</Relationships>`;

    const contentTypesXml =
      `<?xml version="1.0" encoding="UTF-8" standalone="yes"?>` +
      `<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">` +
      `<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>` +
      `<Default Extension="xml" ContentType="application/xml"/>` +
      `<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>` +
      `<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>` +
      `<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>` +
      `</Types>`;

    const zipped = fflate.zipSync({
      '[Content_Types].xml': fflate.strToU8(contentTypesXml),
      '_rels/.rels': fflate.strToU8(rootRelsXml),
      'xl/workbook.xml': fflate.strToU8(workbookXml),
      'xl/_rels/workbook.xml.rels': fflate.strToU8(workbookRelsXml),
      'xl/styles.xml': fflate.strToU8(stylesXml),
      'xl/worksheets/sheet1.xml': fflate.strToU8(sheetXml)
    });

    const bytes = new Uint8Array(zipped.length);
    bytes.set(zipped);
    return new Blob([bytes], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    });
  }

  // =========================================================================
  // IMPORTAR DESDE EXCEL (.XLSX) O CSV (.CSV)
  // =========================================================================

  static async parsearArchivoCronograma(
    file: File,
    tipo: TipoCronogramaTic
  ): Promise<TicCronogramaItem[]> {
    const ext = (file.name.split('.').pop() || '').toLowerCase();
    let matrix: string[][];

    if (ext === 'csv' || ext === 'txt') {
      const text = await file.text();
      matrix = this.parseCsv(text);
    } else if (ext === 'xlsx') {
      const buffer = await file.arrayBuffer();
      matrix = this.parseXlsx(buffer);
    } else {
      throw new Error('Formato no soportado. Usa un archivo Excel (.xlsx) o CSV (.csv).');
    }

    // Eliminar filas totalmente vacías
    const nonEmpty = matrix.filter(row => row.some(cell => (cell || '').trim().length > 0));
    if (nonEmpty.length < 2) {
      throw new Error('El archivo debe contener al menos una fila de encabezados y una fila de datos.');
    }

    const headers = nonEmpty[0].map(h => this.normalizarHeader(h));
    const idx = this.detectarIndicesColumnas(headers);

    const items: TicCronogramaItem[] = [];
    for (let r = 1; r < nonEmpty.length; r++) {
      const row = nonEmpty[r];
      const getVal = (col: number): string => (col >= 0 && col < row.length ? (row[col] || '').trim() : '');

      const titulo = getVal(idx.titulo);
      if (!titulo) continue;

      const estado = this.normalizarEstado(getVal(idx.estado));
      const prioridad = this.normalizarPrioridad(getVal(idx.prioridad));
      const avanceRaw = getVal(idx.avance).replace('%', '').replace(',', '.').trim();
      let avance = avanceRaw !== '' && !isNaN(Number(avanceRaw)) ? Math.round(Number(avanceRaw)) : (estado === 'COMPLETADO' ? 100 : 0);
      // Si el Excel guarda porcentaje en formato decimal (0.6 = 60%)
      if (avanceRaw !== '' && !isNaN(Number(avanceRaw)) && Number(avanceRaw) > 0 && Number(avanceRaw) <= 1 && !getVal(idx.avance).includes('%') && avanceRaw.includes('.')) {
        avance = Math.round(Number(avanceRaw) * 100);
      }
      avance = Math.max(0, Math.min(100, avance));

      const fechaInicio = this.parsearFechaFlexible(getVal(idx.fechaInicio));
      const fechaFin = this.parsearFechaFlexible(getVal(idx.fechaFin));

      items.push({
        tipoCronograma: tipo,
        codigo: getVal(idx.codigo) || null,
        titulo,
        faseModulo: getVal(idx.faseModulo) || null,
        responsable: getVal(idx.responsable) || null,
        prioridad,
        estado: avance === 100 ? 'COMPLETADO' : estado,
        fechaInicio,
        fechaFin,
        avance,
        observaciones: getVal(idx.observaciones) || null
      });
    }

    if (items.length === 0) {
      throw new Error('No se encontraron filas válidas con título/actividad en el archivo.');
    }

    return items;
  }

  private static parseXlsx(buffer: ArrayBuffer): string[][] {
    const unzipped = fflate.unzipSync(new Uint8Array(buffer));

    // 1. Leer sharedStrings si existe
    const sharedStrings: string[] = [];
    const ssEntry = unzipped['xl/sharedStrings.xml'];
    if (ssEntry) {
      const ssXml = fflate.strFromU8(ssEntry);
      const ssDoc = new DOMParser().parseFromString(ssXml, 'application/xml');
      const siNodes = Array.from(ssDoc.getElementsByTagName('si'));
      for (const si of siNodes) {
        const tNodes = Array.from(si.getElementsByTagName('t'));
        sharedStrings.push(tNodes.map(t => t.textContent || '').join(''));
      }
    }

    // 2. Localizar la primera hoja de cálculo
    let sheetBytes: Uint8Array | undefined = unzipped['xl/worksheets/sheet1.xml'];
    if (!sheetBytes) {
      const firstSheetKey = Object.keys(unzipped).find(k => /^xl\/worksheets\/sheet\d+\.xml$/i.test(k));
      if (firstSheetKey) {
        sheetBytes = unzipped[firstSheetKey];
      }
    }
    if (!sheetBytes) {
      throw new Error('No se encontró ninguna hoja de cálculo dentro del archivo .xlsx.');
    }

    const sheetXml = fflate.strFromU8(sheetBytes);
    const doc = new DOMParser().parseFromString(sheetXml, 'application/xml');
    const rowNodes = Array.from(doc.getElementsByTagName('row'));

    const matrix: string[][] = [];
    for (const rowNode of rowNodes) {
      const rowData: string[] = [];
      const cellNodes = Array.from(rowNode.getElementsByTagName('c'));

      for (const cell of cellNodes) {
        const ref = cell.getAttribute('r') || '';
        const colIdx = ref ? this.cellRefToColIndex(ref) : rowData.length;
        const type = cell.getAttribute('t') || '';

        let val = '';
        if (type === 's') {
          const vNode = cell.getElementsByTagName('v')[0];
          const sIdx = vNode ? parseInt(vNode.textContent || '-1', 10) : -1;
          val = sIdx >= 0 && sIdx < sharedStrings.length ? sharedStrings[sIdx] : '';
        } else if (type === 'inlineStr') {
          const tNodes = Array.from(cell.getElementsByTagName('t'));
          val = tNodes.map(t => t.textContent || '').join('');
        } else {
          const vNode = cell.getElementsByTagName('v')[0];
          val = vNode ? (vNode.textContent || '') : '';
        }

        while (rowData.length <= colIdx) {
          rowData.push('');
        }
        rowData[colIdx] = val;
      }

      matrix.push(rowData);
    }

    return matrix;
  }

  private static parseCsv(text: string): string[][] {
    const clean = text.replace(/^\uFEFF/, '');
    const firstLine = clean.split(/\r?\n/)[0] || '';
    const semiCount = (firstLine.match(/;/g) || []).length;
    const commaCount = (firstLine.match(/,/g) || []).length;
    const tabCount = (firstLine.match(/\t/g) || []).length;
    const delimiter = tabCount > semiCount && tabCount > commaCount ? '\t' : (semiCount >= commaCount ? ';' : ',');

    const rows: string[][] = [];
    let currentRow: string[] = [];
    let currentCell = '';
    let inQuotes = false;

    for (let i = 0; i < clean.length; i++) {
      const ch = clean[i];
      if (inQuotes) {
        if (ch === '"' && clean[i + 1] === '"') {
          currentCell += '"';
          i++;
        } else if (ch === '"') {
          inQuotes = false;
        } else {
          currentCell += ch;
        }
      } else {
        if (ch === '"') {
          inQuotes = true;
        } else if (ch === delimiter) {
          currentRow.push(currentCell);
          currentCell = '';
        } else if (ch === '\r') {
          // ignore
        } else if (ch === '\n') {
          currentRow.push(currentCell);
          rows.push(currentRow);
          currentRow = [];
          currentCell = '';
        } else {
          currentCell += ch;
        }
      }
    }
    if (currentCell.length > 0 || currentRow.length > 0) {
      currentRow.push(currentCell);
      rows.push(currentRow);
    }
    return rows;
  }

  // =========================================================================
  // MAPEO FLEXIBLE DE COLUMNAS Y FECHAS
  // =========================================================================

  private static detectarIndicesColumnas(headers: string[]): {
    codigo: number;
    titulo: number;
    faseModulo: number;
    responsable: number;
    prioridad: number;
    estado: number;
    fechaInicio: number;
    fechaFin: number;
    avance: number;
    observaciones: number;
  } {
    const find = (patterns: string[]): number =>
      headers.findIndex(h => patterns.some(p => h === p || h.includes(p)));

    const codigo = find(['codigo', 'cod', 'id', '#']);
    let titulo = find([
      'requerimiento', 'desarrollo', 'tarea', 'actividad', 'titulo',
      'nombre', 'proyecto', 'entregable', 'descripcion'
    ]);
    const faseModulo = find(['modulo', 'sprint', 'fase', 'area', 'categoria', 'etapa', 'componente']);
    const responsable = find(['responsable', 'encargado', 'asignado', 'owner', 'lider', 'desarrollador']);
    const prioridad = find(['prioridad', 'urgencia', 'impacto']);
    const estado = find(['estado', 'estatus', 'status', 'situacion']);
    const fechaInicio = find(['fecha inicio', 'inicio', 'f inicio', 'desde', 'start']);
    const fechaFin = find(['fecha fin', 'fin', 'fecha entrega', 'entrega', 'hasta', 'vencimiento', 'end']);
    const avance = find(['avance', 'progreso', '%', 'porcentaje', 'cumplimiento']);
    const observaciones = find(['observacion', 'nota', 'comentario', 'detalle']);

    // Fallback: si no reconoció el encabezado de título, usar la primera columna no-código
    if (titulo < 0) {
      titulo = codigo === 0 && headers.length > 1 ? 1 : 0;
    }

    return {
      codigo,
      titulo,
      faseModulo,
      responsable,
      prioridad,
      estado,
      fechaInicio,
      fechaFin,
      avance,
      observaciones
    };
  }

  private static parsearFechaFlexible(raw: string): string | null {
    if (!raw) return null;
    const s = raw.trim();
    if (!s) return null;

    // 1. Número serial de Excel (ej: 46023 -> 2026-01-01)
    if (/^\d{5}(\.\d+)?$/.test(s)) {
      const serial = Math.floor(Number(s));
      if (serial > 20000 && serial < 90000) {
        const utcMs = Date.UTC(1899, 11, 30) + serial * 86400000;
        const d = new Date(utcMs);
        return `${d.getUTCFullYear()}-${String(d.getUTCMonth() + 1).padStart(2, '0')}-${String(d.getUTCDate()).padStart(2, '0')}`;
      }
    }

    // 2. ISO YYYY-MM-DD (o YYYY/MM/DD)
    const isoMatch = s.match(/^(\d{4})[-/](\d{1,2})[-/](\d{1,2})/);
    if (isoMatch) {
      return `${isoMatch[1]}-${isoMatch[2].padStart(2, '0')}-${isoMatch[3].padStart(2, '0')}`;
    }

    // 3. DD/MM/YYYY o DD-MM-YYYY
    const dmyMatch = s.match(/^(\d{1,2})[-/](\d{1,2})[-/](\d{2,4})/);
    if (dmyMatch) {
      let year = parseInt(dmyMatch[3], 10);
      if (year < 100) year += 2000;
      const month = dmyMatch[2].padStart(2, '0');
      const day = dmyMatch[1].padStart(2, '0');
      return `${year}-${month}-${day}`;
    }

    // 4. DD-mes-YYYY o DD-mes (ej. 08-ene-2026 o 08-ene)
    const esMatch = s.toLowerCase().match(/^(\d{1,2})[-\s]+([a-záéíóú]+)(?:[-\s]+(\d{2,4}))?/);
    if (esMatch) {
      const mNum = this.MONTHS_ES[esMatch[2].normalize('NFD').replace(/[\u0300-\u036f]/g, '')];
      if (mNum) {
        let year = esMatch[3] ? parseInt(esMatch[3], 10) : new Date().getFullYear();
        if (year < 100) year += 2000;
        return `${year}-${String(mNum).padStart(2, '0')}-${esMatch[1].padStart(2, '0')}`;
      }
    }

    return null;
  }

  private static normalizarHeader(h: string): string {
    return (h || '')
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .replace(/[^a-z0-9%#\s]/g, ' ')
      .replace(/\s+/g, ' ')
      .trim();
  }

  private static normalizarPrioridad(v: string): PrioridadCronogramaTic {
    const n = (v || '').toUpperCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    if (n.includes('CRIT')) return 'CRITICA';
    if (n.includes('ALT')) return 'ALTA';
    if (n.includes('BAJ')) return 'BAJA';
    return 'MEDIA';
  }

  private static normalizarEstado(v: string): EstadoCronogramaTic {
    const n = (v || '').toUpperCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    if (n.includes('COMPLET') || n.includes('FINALIZ') || n.includes('TERMIN') || n.includes('HECH') || n.includes('CERRAD')) {
      return 'COMPLETADO';
    }
    if (n.includes('PROGRES') || n.includes('CURSO') || n.includes('EJECUC') || n.includes('DESARR')) {
      return 'EN_PROGRESO';
    }
    if (n.includes('REVIS') || n.includes('PRUEB') || n.includes('QA')) {
      return 'EN_REVISION';
    }
    if (n.includes('BLOQ') || n.includes('PAUS') || n.includes('DETEN')) {
      return 'BLOQUEADO';
    }
    return 'PENDIENTE';
  }

  static etiquetaEstado(estado: EstadoCronogramaTic): string {
    switch (estado) {
      case 'EN_PROGRESO': return 'En Progreso';
      case 'EN_REVISION': return 'En Revisión';
      case 'COMPLETADO': return 'Completado';
      case 'BLOQUEADO': return 'Bloqueado';
      default: return 'Pendiente';
    }
  }

  static etiquetaPrioridad(p: PrioridadCronogramaTic): string {
    switch (p) {
      case 'CRITICA': return 'Crítica';
      case 'ALTA': return 'Alta';
      case 'BAJA': return 'Baja';
      default: return 'Media';
    }
  }

  private static colIndexToLetter(index: number): string {
    let col = '';
    let n = index + 1;
    while (n > 0) {
      const rem = (n - 1) % 26;
      col = String.fromCharCode(65 + rem) + col;
      n = Math.floor((n - 1) / 26);
    }
    return col;
  }

  private static cellRefToColIndex(ref: string): number {
    const letters = ref.replace(/\d+/g, '').toUpperCase();
    let idx = 0;
    for (let i = 0; i < letters.length; i++) {
      idx = idx * 26 + (letters.charCodeAt(i) - 64);
    }
    return Math.max(0, idx - 1);
  }

  private static escapeXml(str: string): string {
    return str
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&apos;');
  }

  private static descargarBlob(blob: Blob, fileName: string): void {
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = fileName;
    a.click();
    URL.revokeObjectURL(url);
  }
}
