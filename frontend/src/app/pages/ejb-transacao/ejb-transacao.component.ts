import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { FormsModule } from '@angular/forms';
import { BeneficioService } from '../../services/beneficio.service';
import { EjbService } from '../../services/ejb.service';
import {Beneficio} from '../../model/beneficio.mode';

@Component({
  selector: 'app-ejb-transacao',
  standalone: true,
  imports: [
    CommonModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule,
    MatCardModule,
    FormsModule
  ],
  templateUrl: './ejb-transacao.component.html',
  styleUrl: './ejb-transacao.component.scss'
})
export class EjbTransacaoComponent implements OnInit {
  beneficios: Beneficio[] = [];
  selectedOrigem?: number;
  selectedDestino?: number;
  valor?: number;
  message: string = '';

  constructor(
    private beneficioService: BeneficioService,
    private ejbService: EjbService
  ) {}

  ngOnInit() {
    this.beneficioService.findAll().subscribe(data => this.beneficios = data);
  }

  processar() {
    if (!this.selectedOrigem || !this.selectedDestino || !this.valor) return;

    const payload = {
      origemId: this.selectedOrigem,
      destinoId: this.selectedDestino,
      valor: this.valor
    };

    this.message = 'Enviando para EJB...';
    this.ejbService.createTransferencia(payload).subscribe({
      next: (res) => this.message = 'Sucesso! Transferência processada pelo EJB.',
      error: (err) => this.message = 'Erro ao processar: ' + (err.error?.message || err.message)
    });
  }
}
