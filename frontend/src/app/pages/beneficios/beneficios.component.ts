import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule, MatTableDataSource } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select'; // Ensure this is imported
import { FormsModule } from '@angular/forms';
import { BeneficioService } from '../../services/beneficio.service';
import { BeneficioDialogComponent } from '../../components/beneficio-dialog/beneficio-dialog.component';
import { Beneficio } from '../../model/beneficio.mode';

@Component({
  selector: 'app-beneficios',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatInputModule,
    MatFormFieldModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatSelectModule // <--- Added MatSelectModule here
  ],
  templateUrl: './beneficios.component.html',
  styleUrl: './beneficios.component.scss'
})
export class BeneficiosComponent implements OnInit {
  displayedColumns: string[] = ['id', 'nome', 'descricao', 'valor', 'ativo', 'actions'];
  dataSource = new MatTableDataSource<Beneficio>([]);

  // Filter Models
  filterId: number | null = null; // <--- Added filterId
  filterNome = '';
  filterDescricao = '';
  filterValor: number | null = null;
  filterAtivo: boolean | null = null;

  constructor(
    private service: BeneficioService,
    private dialog: MatDialog
  ) {}

  ngOnInit() {
    this.loadBeneficios();
  }

  loadBeneficios() {
    const filters = {
      id: this.filterId, // <--- Pass ID to service
      nome: this.filterNome,
      descricao: this.filterDescricao,
      valor: this.filterValor || undefined,
      ativo: this.filterAtivo
    };

    this.service.findAll(filters).subscribe(data => {
      this.dataSource.data = data;
    });
  }

  clearFilters() {
    this.filterId = null; // <--- Clear ID
    this.filterNome = '';
    this.filterDescricao = '';
    this.filterValor = null;
    this.filterAtivo = null;
    this.loadBeneficios();
  }

  openDialog(beneficio?: Beneficio) {
    const dialogRef = this.dialog.open(BeneficioDialogComponent, {
      width: '400px',
      data: beneficio || null
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result === true) {
        this.loadBeneficios();
      }
    });
  }
}
