import { Routes } from '@angular/router';
import { Main } from './main/main';
import { Home } from '../home/home/home';
import { Cmiplanta } from '../home/cmiplanta/cmiplanta';

export const layoutRoutes: Routes = [
  {
    path: '',
    redirectTo: 'home',
    pathMatch: 'full'
  },
  {
    path: 'home/orden-produccion',
    loadComponent: () =>
      import('../modulos/orden-produccion/orden-produccion')
        .then(o => o.OrdenProduccion)
  },
    {
    path: 'home/modulologistico',
    loadComponent: () =>
      import('../modulos/modulologistico/modulologistico')
        .then(o => o.Modulologistico)
  },
    {
    path: 'home/seguimiento-variable',
    loadComponent: () =>
      import('../home/seguimiento-variable/seguimiento-variable')
        .then(o => o.SeguimientoVariable)
  },
  {
    path: 'home',
    component: Home,
    pathMatch: 'full'
  },
  {
    path: 'cmiplanta',
    component: Cmiplanta
  },
  {
    path: 'perfil',
    loadComponent: () => import('../modulos/perfil/perfil').then(m => m.Perfil)
  },
  {
    path: 'nomina',
    loadComponent: () => import('../modulos/nomina/nomina').then(m => m.Nomina)
  },
  {
    path: 'items',
    loadComponent: () => import('../modulos/items/items').then(m => m.Items)
  },
  {
    path: 'home/items',
    loadComponent: () => import('../modulos/items/items').then(m => m.Items)
  },
  {
    path: 'tic',
    loadComponent: () => import('../modulos/tic/tic').then(m => m.Tic)
  },
  {
    path: 'home/tic',
    loadComponent: () => import('../modulos/tic/tic').then(m => m.Tic)
  },
  {
    path: 'home/nomina',
    loadComponent: () => import('../modulos/nomina/nomina').then(m => m.Nomina)
  },
  {
    path: 'prueba',
    loadComponent: () => import('../modulos/nomina/nomina').then(m => m.Nomina)
  },
  {
    path: 'home/prueba',
    loadComponent: () => import('../modulos/nomina/nomina').then(m => m.Nomina)
  },
  {
    path: 'liquidacion-2',
    loadComponent: () => import('../modulos/nomina/nomina').then(m => m.Nomina)
  },
  {
    path: 'home/liquidacion-2',
    loadComponent: () => import('../modulos/nomina/nomina').then(m => m.Nomina)
  },
  {
    path: 'app',
    component: Main,
    children: [
      {
        path: 'configuracion',
        children: [
          {
            path: '',
            redirectTo: 'usuarios',
            pathMatch: 'full'
          },
          {
            path: 'usuarios',
            loadComponent: () => import('../modulos/configuracion/usuarios/usuarios').then(c => c.Usuarios)
          },
          {
            path: 'sistemasinformacion',
            loadComponent: () => import('../modulos/configuracion/sistemasinformacion/sistemasinformacion').then(c => c.Sistemasinformacion)
          },
          {
            path: 'pulsos',
            loadComponent: () => import('../modulos/configuracion/pulsos/pulsos').then(c => c.Pulsos)
          },
          {
            path: 'homeconfig',
            loadComponent: () => import('../modulos/configuracion/homeconfig/homeconfig').then(c => c.Homeconfig)
          },
          {
            path: 'metas',
            loadComponent: () => import('../modulos/configuracion/metas-cmi/metas-cmi').then(c => c.MetasCMI)
          },
          {
            path: 'metas-cmi',
            loadComponent: () => import('../modulos/configuracion/metas-cmi/metas-cmi').then(c => c.MetasCMI)
          },
          {
            path: 'maestro-configuracion',
            loadComponent: () => import('../modulos/configuracion/maestro-configuracion/maestro-configuracion').then(c => c.MaestroConfiguracion)
          },
          {
            path: 'seguimiento-variable',
            loadComponent: () => import('../modulos/configuracion/variables-plc/variables-plc').then(c => c.VariablesPlc)
          },
          {
            path: 'logistica-config',
            loadComponent: () => import('../modulos/configuracion/logistico-config/logistico-config').then(c => c.LogisticoConfig)
          },
          {
            path: 'logisticaconfig',
            loadComponent: () => import('../modulos/configuracion/logistico-config/logistico-config').then(c => c.LogisticoConfig)
          },
          {
            path: 'logistica_config',
            loadComponent: () => import('../modulos/configuracion/logistico-config/logistico-config').then(c => c.LogisticoConfig)
          },
          {
            path: 'logistico-config',
            loadComponent: () => import('../modulos/configuracion/logistico-config/logistico-config').then(c => c.LogisticoConfig)
          }
        ]
      },
      {
        path: 'cmi',
        children: [
          {
            path: 'home',
            loadComponent: () => import('../modulos/CMI/cmi-home/cmi-home').then(c => c.CmiHome)
          },
          {
            path: '',
            redirectTo: 'home',
            pathMatch: 'full'
          }
        ]
      },
      {
        path: 'perfil',
        loadComponent: () => import('../modulos/perfil/perfil').then(c => c.Perfil)
      },
      {
        path: 'nomina',
        loadComponent: () => import('../modulos/nomina/nomina').then(c => c.Nomina)
      },
      {
        path: 'items',
        loadComponent: () => import('../modulos/items/items').then(c => c.Items)
      },
      {
        path: 'items/existencias',
        loadComponent: () => import('../modulos/items/items').then(c => c.Items)
      },
      {
        path: 'tic',
        redirectTo: 'tic/home',
        pathMatch: 'full'
      },
      {
        path: 'tic/home',
        loadComponent: () => import('../modulos/tic/tic').then(c => c.Tic)
      },
      {
        path: 'tic/actividades',
        loadComponent: () => import('../modulos/tic/tic').then(c => c.Tic)
      },
      {
        path: 'tic/servicios',
        loadComponent: () => import('../modulos/tic/tic').then(c => c.Tic)
      },
      {
        path: 'tic/resumen',
        loadComponent: () => import('../modulos/tic/tic').then(c => c.Tic)
      },
      {
        path: 'tic/cronograma-tareas',
        loadComponent: () => import('../modulos/tic/tic').then(c => c.Tic)
      },
      {
        path: 'tic/cronograma-desarrollo',
        loadComponent: () => import('../modulos/tic/tic').then(c => c.Tic)
      },
      // 👇 NUEVA: Ruta comodín para cargar componentes dinámicamente
      {
        path: ':modulo/:submodulo',
        loadComponent: () => import('../modulos/dynamic-loader').then(c => c.DynamicLoader)
      }
    ]
  }
];