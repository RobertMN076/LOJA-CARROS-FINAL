import { Routes } from '@angular/router';
import { adminGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', title: 'Início | Vértice Motors', loadComponent: () => import('./pages/home.component').then(m => m.HomeComponent) },
  { path: 'veiculos', title: 'Nosso estoque | Vértice Motors', loadComponent: () => import('./pages/catalog.component').then(m => m.CatalogComponent) },
  { path: 'veiculos/:id', title: 'Detalhes do veículo | Vértice Motors', loadComponent: () => import('./pages/vehicle-detail.component').then(m => m.VehicleDetailComponent) },
  { path: 'login', title: 'Entrar | Vértice Motors', loadComponent: () => import('./pages/login.component').then(m => m.LoginComponent) },
  { path: 'cadastro', title: 'Criar conta | Vértice Motors', loadComponent: () => import('./pages/register.component').then(m => m.RegisterComponent) },
  { path: 'admin', canActivate: [adminGuard], title: 'Painel | Vértice Motors', loadComponent: () => import('./pages/admin-dashboard.component').then(m => m.AdminDashboardComponent) },
  { path: 'admin/veiculos', canActivate: [adminGuard], title: 'Gerenciar veículos | Vértice Motors', loadComponent: () => import('./pages/admin-vehicles.component').then(m => m.AdminVehiclesComponent) },
  { path: 'admin/veiculos/novo', canActivate: [adminGuard], title: 'Novo veículo | Vértice Motors', loadComponent: () => import('./pages/admin-vehicle-form.component').then(m => m.AdminVehicleFormComponent) },
  { path: 'admin/veiculos/:id/editar', canActivate: [adminGuard], title: 'Editar veículo | Vértice Motors', loadComponent: () => import('./pages/admin-vehicle-form.component').then(m => m.AdminVehicleFormComponent) },
  { path: 'acesso-negado', title: 'Acesso negado | Vértice Motors', loadComponent: () => import('./pages/info.component').then(m => m.ForbiddenComponent) },
  { path: '**', title: 'Página não encontrada | Vértice Motors', loadComponent: () => import('./pages/info.component').then(m => m.NotFoundComponent) }
];
