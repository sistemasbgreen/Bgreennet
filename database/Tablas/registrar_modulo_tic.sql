-- =========================================================================
-- Script: Registro del Módulo "TIC" y sus Submódulos en BgreenNet
-- Descripción : Registra el módulo "TIC" y sus submódulos iniciales
--               (Calendario Actividades, Control de Servicios, Resumen TIC)
--               para el menú lateral y acceso directo desde el Home.
-- =========================================================================

USE [BgreenNet_Dev];
GO

-- 1. Insertar Módulo "TIC" si no existe
DECLARE @id_modulo_tic INT;

SELECT TOP 1 @id_modulo_tic = id_modulo
FROM [dbo].[Modulo]
WHERE LOWER(nombre) = 'tic' OR LOWER(ruta) = 'tic';

IF @id_modulo_tic IS NULL
BEGIN
    INSERT INTO [dbo].[Modulo] ([nombre], [date_create], [date_Modify], [iconos], [activo], [ruta])
    VALUES ('TIC', GETDATE(), GETDATE(), 'bi bi-pc-display-horizontal', 1, 'tic');

    SET @id_modulo_tic = SCOPE_IDENTITY();
    PRINT 'Módulo "TIC" creado exitosamente con ID: ' + CAST(@id_modulo_tic AS VARCHAR(10));
END
ELSE
BEGIN
    PRINT 'El módulo "TIC" ya existe con ID: ' + CAST(@id_modulo_tic AS VARCHAR(10));
END

-- 2. Insertar Submódulos de TIC
DECLARE @id_sub_home         INT;
DECLARE @id_sub_actividades  INT;
DECLARE @id_sub_servicios    INT;
DECLARE @id_sub_resumen      INT;
DECLARE @id_sub_cron_tareas  INT;
DECLARE @id_sub_cron_desarr  INT;

-- 2.0 Submódulo: Home TIC
SELECT TOP 1 @id_sub_home = id_sub_modulo
FROM [dbo].[Sub_Modulo]
WHERE id_modulo_fk = @id_modulo_tic AND LOWER(ruta) = 'home';

IF @id_sub_home IS NULL
BEGIN
    INSERT INTO [dbo].[Sub_Modulo] ([submodulo], [activo], [iconos], [id_modulo_fk], [date_create], [date_Modify], [ruta])
    VALUES ('Home TIC', 1, 'bi bi-house-door', @id_modulo_tic, GETDATE(), GETDATE(), 'home');
    SET @id_sub_home = SCOPE_IDENTITY();
END

-- 2.1 Submódulo: Calendario de Actividades (Compras TIC)
SELECT TOP 1 @id_sub_actividades = id_sub_modulo
FROM [dbo].[Sub_Modulo]
WHERE id_modulo_fk = @id_modulo_tic AND LOWER(ruta) = 'actividades';

IF @id_sub_actividades IS NULL
BEGIN
    INSERT INTO [dbo].[Sub_Modulo] ([submodulo], [activo], [iconos], [id_modulo_fk], [date_create], [date_Modify], [ruta])
    VALUES ('Calendario Actividades', 1, 'bi bi-calendar3', @id_modulo_tic, GETDATE(), GETDATE(), 'actividades');
    SET @id_sub_actividades = SCOPE_IDENTITY();
    PRINT 'Submódulo "Calendario Actividades" creado con ID: ' + CAST(@id_sub_actividades AS VARCHAR(10));
END

-- 2.2 Submódulo: Control de Servicios y Entradas
SELECT TOP 1 @id_sub_servicios = id_sub_modulo
FROM [dbo].[Sub_Modulo]
WHERE id_modulo_fk = @id_modulo_tic AND LOWER(ruta) = 'servicios';

IF @id_sub_servicios IS NULL
BEGIN
    INSERT INTO [dbo].[Sub_Modulo] ([submodulo], [activo], [iconos], [id_modulo_fk], [date_create], [date_Modify], [ruta])
    VALUES ('Control de Servicios', 1, 'bi bi-table', @id_modulo_tic, GETDATE(), GETDATE(), 'servicios');
    SET @id_sub_servicios = SCOPE_IDENTITY();
    PRINT 'Submódulo "Control de Servicios" creado con ID: ' + CAST(@id_sub_servicios AS VARCHAR(10));
END

-- 2.3 Submódulo: Resumen e Indicadores TIC
SELECT TOP 1 @id_sub_resumen = id_sub_modulo
FROM [dbo].[Sub_Modulo]
WHERE id_modulo_fk = @id_modulo_tic AND LOWER(ruta) = 'resumen';

IF @id_sub_resumen IS NULL
BEGIN
    INSERT INTO [dbo].[Sub_Modulo] ([submodulo], [activo], [iconos], [id_modulo_fk], [date_create], [date_Modify], [ruta])
    VALUES ('Resumen TIC', 1, 'bi bi-bar-chart-line', @id_modulo_tic, GETDATE(), GETDATE(), 'resumen');
    SET @id_sub_resumen = SCOPE_IDENTITY();
    PRINT 'Submódulo "Resumen TIC" creado con ID: ' + CAST(@id_sub_resumen AS VARCHAR(10));
END

-- 2.4 Submódulo: Cronograma de Tareas (Cronograma TIC)
SELECT TOP 1 @id_sub_cron_tareas = id_sub_modulo
FROM [dbo].[Sub_Modulo]
WHERE id_modulo_fk = @id_modulo_tic AND LOWER(ruta) = 'cronograma-tareas';

IF @id_sub_cron_tareas IS NULL
BEGIN
    INSERT INTO [dbo].[Sub_Modulo] ([submodulo], [activo], [iconos], [id_modulo_fk], [date_create], [date_Modify], [ruta])
    VALUES ('Cronograma de Tareas', 1, 'bi bi-list-task', @id_modulo_tic, GETDATE(), GETDATE(), 'cronograma-tareas');
    SET @id_sub_cron_tareas = SCOPE_IDENTITY();
END

-- 2.5 Submódulo: Cronograma de Desarrollo (Cronograma TIC)
SELECT TOP 1 @id_sub_cron_desarr = id_sub_modulo
FROM [dbo].[Sub_Modulo]
WHERE id_modulo_fk = @id_modulo_tic AND LOWER(ruta) = 'cronograma-desarrollo';

IF @id_sub_cron_desarr IS NULL
BEGIN
    INSERT INTO [dbo].[Sub_Modulo] ([submodulo], [activo], [iconos], [id_modulo_fk], [date_create], [date_Modify], [ruta])
    VALUES ('Cronograma de Desarrollo', 1, 'bi bi-code-slash', @id_modulo_tic, GETDATE(), GETDATE(), 'cronograma-desarrollo');
    SET @id_sub_cron_desarr = SCOPE_IDENTITY();
END

-- 3. Asignar permisos al Perfil 1 (Administrador)
IF OBJECT_ID(N'[dbo].[PermisoSubModulo]', N'U') IS NOT NULL
BEGIN
    DECLARE @sub_ids TABLE (id_sub INT);
    INSERT INTO @sub_ids VALUES (@id_sub_home), (@id_sub_actividades), (@id_sub_servicios), (@id_sub_resumen), (@id_sub_cron_tareas), (@id_sub_cron_desarr);

    DECLARE @cur_sub INT;
    DECLARE cur CURSOR FOR SELECT id_sub FROM @sub_ids WHERE id_sub IS NOT NULL;
    OPEN cur;
    FETCH NEXT FROM cur INTO @cur_sub;
    WHILE @@FETCH_STATUS = 0
    BEGIN
        IF NOT EXISTS (SELECT 1 FROM [dbo].[PermisoSubModulo] WHERE id_submodulo_fk = @cur_sub AND id_perfil_fk = 1)
        BEGIN
            INSERT INTO [dbo].[PermisoSubModulo] ([id_perfil_fk], [id_submodulo_fk], [activo])
            VALUES (1, @cur_sub, 1);
        END
        ELSE
        BEGIN
            UPDATE [dbo].[PermisoSubModulo]
            SET [activo] = 1
            WHERE id_submodulo_fk = @cur_sub AND id_perfil_fk = 1;
        END
        FETCH NEXT FROM cur INTO @cur_sub;
    END
    CLOSE cur;
    DEALLOCATE cur;
    PRINT 'Permisos asignados al Perfil 1 (Administrador).';
END

-- 4. Registrar acceso directo en SistemaInformacion para la pantalla Home
IF OBJECT_ID(N'[dbo].[SistemaInformacion]', N'U') IS NOT NULL
BEGIN
    IF NOT EXISTS (SELECT 1 FROM [dbo].[SistemaInformacion] WHERE LOWER(url) LIKE '%/tic%')
    BEGIN
        DECLARE @tipo_sistema INT = 1;
        IF EXISTS (SELECT 1 FROM [dbo].[tipo_sistema] WHERE id_tipo_sistema = 1)
            SET @tipo_sistema = 1;
        ELSE
            SELECT TOP 1 @tipo_sistema = id_tipo_sistema FROM [dbo].[tipo_sistema];

        INSERT INTO [dbo].[SistemaInformacion] ([nombre], [url], [imagen_url], [activo], [FK_tipo_sistema])
        VALUES (
            'Gestión TIC',
            '/app/tic/actividades',
            'https://cdn-icons-png.flaticon.com/512/2920/2920277.png',
            1,
            @tipo_sistema
        );
        PRINT 'Acceso directo "Gestión TIC" agregado en SistemaInformacion.';
    END
END

PRINT 'Configuración de base de datos para el Módulo TIC finalizada con éxito.';
GO
