import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home.component';
import { BeneficiosComponent } from './pages/beneficios/beneficios.component';
import { TransferenciasComponent } from './pages/transferencias/transferencias.component';
import { EjbTransacaoComponent } from './pages/ejb-transacao/ejb-transacao.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'beneficios', component: BeneficiosComponent },
  { path: 'transferencias', component: TransferenciasComponent },
  { path: 'ejb', component: EjbTransacaoComponent },
  { path: '**', redirectTo: '' } // Redirect unknown paths to home
];
