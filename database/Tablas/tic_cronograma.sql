/***************************
Project      : BgreenNet
Created By   : BgreenNet TIC
Description  : Tabla del Módulo Cronograma TIC (Cronograma de Tareas y Cronograma de Desarrollo)
***************************/

USE [BgreenNet_Dev];
GO

IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[tic_cronograma_items]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[tic_cronograma_items] (
        [id]                 INT IDENTITY(1,1) PRIMARY KEY,
        [tipo_cronograma]    NVARCHAR(30)  NOT NULL DEFAULT 'TAREAS', -- 'TAREAS' | 'DESARROLLO'
        [codigo]             NVARCHAR(50)  NULL,
        [titulo]             NVARCHAR(250) NOT NULL,
        [fase_modulo]        NVARCHAR(120) NULL,
        [responsable]        NVARCHAR(120) NULL,
        [prioridad]          NVARCHAR(30)  NOT NULL DEFAULT 'MEDIA',  -- 'BAJA' | 'MEDIA' | 'ALTA' | 'CRITICA'
        [estado]             NVARCHAR(30)  NOT NULL DEFAULT 'PENDIENTE', -- 'PENDIENTE' | 'EN_PROGRESO' | 'EN_REVISION' | 'COMPLETADO' | 'BLOQUEADO'
        [fecha_inicio]       DATE          NULL,
        [fecha_fin]          DATE          NULL,
        [avance]             INT           NOT NULL DEFAULT 0,        -- 0..100
        [observaciones]      NVARCHAR(MAX) NULL,
        [activo]             BIT           NOT NULL DEFAULT 1,
        [usuario_creacion]   NVARCHAR(100) NULL,
        [fecha_creacion]     DATETIME      NOT NULL DEFAULT GETDATE(),
        [fecha_modificacion] DATETIME      NOT NULL DEFAULT GETDATE()
    );

    CREATE INDEX [IX_tic_cronograma_tipo] ON [dbo].[tic_cronograma_items] ([tipo_cronograma], [activo]);
    PRINT 'Tabla [dbo].[tic_cronograma_items] creada exitosamente.';
END
ELSE
BEGIN
    PRINT 'La tabla [dbo].[tic_cronograma_items] ya existe.';
END
GO
