import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

// Material Imports
import { MatTableModule, MatTableDataSource } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

// Service Import (Adjust path as needed)
import { TransferenciaService } from '../../services/transferencia.service';

@Component({
  selector: 'app-transferencias',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatInputModule,
    MatFormFieldModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule
  ],
  templateUrl: './transferencias.component.html',
  styleUrl: './transferencias.component.scss'
})
export class TransferenciasComponent implements OnInit {

  // Columns: ID, Date, Origin, Destination, Value
  displayedColumns: string[] = ['id', 'dataHora', 'origem', 'destino', 'valor'];
  dataSource = new MatTableDataSource<any>([]);

  // Filters
  filterId: number | null = null;
  filterOrigem: string = '';
  filterDestino: string = '';

  constructor(private service: TransferenciaService) {}

  ngOnInit() {
    this.loadTransferencias();
  }

  loadTransferencias() {
    // Pass filters if your backend supports filtering, otherwise just fetch all
    this.service.findAll().subscribe(data => {
      // Optional: Client-side filtering if backend doesn't support it yet
      this.dataSource.data = data;
    });
  }

  clearFilters() {
    this.filterId = null;
    this.filterOrigem = '';
    this.filterDestino = '';
    this.loadTransferencias();
  }
}
