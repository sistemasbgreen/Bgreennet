/***************************
Project      : BgreenNet
Created By   : BgreenNet TIC
Description  : Tablas del Módulo TIC (Actividades Recurrentes / One-off y Validación Mensual de Entradas de Servicio)
***************************/

USE [BgreenNet_Dev];
GO

-- =========================================================================
-- 1. Tabla principal de actividades / servicios TIC
-- =========================================================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[tic_actividades]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[tic_actividades] (
        [id]                 INT IDENTITY(1,1) PRIMARY KEY,
        [consecutivo]        INT NULL,
        [servicio]           NVARCHAR(200) NOT NULL,
        [tipo_actividad]     NVARCHAR(30)  NOT NULL DEFAULT 'RECURRENTE', -- 'RECURRENTE' | 'ONE_OFF'
        [categoria]          NVARCHAR(100) NULL DEFAULT 'Servicios TIC',
        [contrato_meses]     INT           NOT NULL DEFAULT 1,
        [solicitud]          NVARCHAR(100) NULL,
        [cantidades]         INT           NOT NULL DEFAULT 1,
        [fecha_ss]           DATE          NULL,
        [orden]              NVARCHAR(100) NULL,
        [fecha_inicio]       DATE          NOT NULL,
        [dia_corte]          INT           NOT NULL DEFAULT 5,
        [ultima_entrada]     NVARCHAR(100) NULL,
        [fecha_ult_es]       DATE          NULL,
        [cant_pendiente]     INT           NOT NULL DEFAULT 0,
        [observaciones]      NVARCHAR(MAX) NULL,
        [estado]             NVARCHAR(30)  NOT NULL DEFAULT 'ACTIVO', -- 'ACTIVO' | 'COMPLETADO' | 'PAUSADO' | 'CANCELADO'
        [activo]             BIT           NOT NULL DEFAULT 1,
        [usuario_creacion]   NVARCHAR(100) NULL,
        [fecha_creacion]     DATETIME      NOT NULL DEFAULT GETDATE(),
        [fecha_modificacion] DATETIME      NOT NULL DEFAULT GETDATE()
    );

    PRINT 'Tabla [dbo].[tic_actividades] creada exitosamente.';
END
ELSE
BEGIN
    PRINT 'La tabla [dbo].[tic_actividades] ya existe.';
END
GO

-- =========================================================================
-- 2. Tabla de validación mensual de Entradas de Servicio (ES)
-- =========================================================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[tic_actividad_entradas]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[tic_actividad_entradas] (
        [id]                 INT IDENTITY(1,1) PRIMARY KEY,
        [id_actividad]       INT           NOT NULL,
        [numero_mes]         INT           NOT NULL DEFAULT 1,
        [anio]               INT           NOT NULL,
        [mes]                INT           NOT NULL,
        [fecha_programada]   DATE          NOT NULL,
        [validada]           BIT           NOT NULL DEFAULT 0,
        [numero_entrada]     NVARCHAR(100) NULL,
        [fecha_entrada]      DATE          NULL,
        [cantidad_entrada]   INT           NOT NULL DEFAULT 1,
        [observaciones]      NVARCHAR(500) NULL,
        [usuario_validacion] NVARCHAR(100) NULL,
        [fecha_validacion]   DATETIME      NULL,
        CONSTRAINT [FK_tic_entradas_actividad] FOREIGN KEY ([id_actividad])
            REFERENCES [dbo].[tic_actividades]([id]) ON DELETE CASCADE,
        CONSTRAINT [UQ_tic_actividad_periodo] UNIQUE ([id_actividad], [anio], [mes])
    );

    CREATE INDEX [IX_tic_entradas_anio_mes] ON [dbo].[tic_actividad_entradas] ([anio], [mes]);
    CREATE INDEX [IX_tic_entradas_actividad] ON [dbo].[tic_actividad_entradas] ([id_actividad]);

    PRINT 'Tabla [dbo].[tic_actividad_entradas] creada exitosamente.';
END
ELSE
BEGIN
    PRINT 'La tabla [dbo].[tic_actividad_entradas] ya existe.';
END
GO
