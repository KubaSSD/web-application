import { Routes } from '@angular/router';
import { Housing } from './components/housing/housing';
import { Login } from './components/login/login';
import { Register } from './components/register/register';
import { Menu } from './components/menu/menu';
import { UserMenu } from './components/user-menu/user-menu';
import { HousingAdd } from './components/housing-add/housing-add';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { StorageService } from './shared/services/storage';
import { HousingInfo } from './components/housing-info/housing-info';
import { HousingTenantInfo } from './components/housing-tenant-info/housing-tenant-info';
import { Advertisements } from './components/advertisements/advertisements';
import { Dossier } from './components/dossier/dossier';
import { Gallery } from './components/gallery/gallery';
import { GroupStats } from './components/group-stats/group-stats';

export const authGuard: CanActivateFn = () => {
  const router = inject(Router);
  const storageService = inject(StorageService);

  if (!storageService.isLoggedIn()) {
    router.navigate(['/login']);
    return false;
  }

  return true;
};

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'housing', component: Housing, canActivate: [authGuard] },
  { path: 'register', component: Register },
  { path: 'login', component: Login },
  { path: 'settings', component: UserMenu, canActivate: [authGuard] },
  { path: 'housing/add', component: HousingAdd, canActivate: [authGuard] },
  { path: 'advertisements', component: Advertisements, canActivate: [authGuard] },
  { path: 'housing/info', component: HousingInfo, canActivate: [authGuard] },
  { path: 'housing/tenant-info', component: HousingTenantInfo, canActivate: [authGuard] },
  { path: 'housing/dossier', component: Dossier, canActivate: [authGuard] },
  { path: 'housing/stats', component: GroupStats, canActivate: [authGuard] },
  { path: 'housing/gallery', component: Gallery, canActivate: [authGuard] },
];
