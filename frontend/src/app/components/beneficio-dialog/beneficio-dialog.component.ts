import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { BeneficioService } from '../../services/beneficio.service';
import {Beneficio} from '../../model/beneficio.mode';

@Component({
  selector: 'app-beneficio-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule
  ],
  templateUrl: './beneficio-dialog.component.html',
  styleUrls: ['./beneficio-dialog.component.scss']
})
export class BeneficioDialogComponent {
  form: FormGroup;
  isEdit: boolean;

  constructor(
    private fb: FormBuilder,
    private service: BeneficioService,
    private dialogRef: MatDialogRef<BeneficioDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: Beneficio | null
  ) {
    this.isEdit = !!data; // If data exists, we are editing

    this.form = this.fb.group({
      id: [data?.id || null],
      nome: [data?.nome || '', Validators.required],
      descricao: [data?.descricao || ''],
      valor: [data?.valor || '', [Validators.required, Validators.min(0)]],
      ativo: [data?.ativo !== undefined ? data.ativo : true, Validators.required]
    });
  }

  save() {
    if (this.form.valid) {
      const beneficio = this.form.value;

      if (this.isEdit && beneficio.id) {
        this.service.update(beneficio.id, beneficio).subscribe({
          next: () => this.dialogRef.close(true), // Close and signal success
          error: (err) => console.error('Error updating', err)
        });
      } else {
        this.service.create(beneficio).subscribe({
          next: () => this.dialogRef.close(true),
          error: (err) => console.error('Error creating', err)
        });
      }
    }
  }

  close() {
    this.dialogRef.close(false);
  }
}
