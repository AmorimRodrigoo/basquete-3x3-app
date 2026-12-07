import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';
import { Equipe } from '../../models/equipe.model';
import { EquipeService } from '../../services/equipe.service';

@Component({
  selector: 'app-equipe-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './equipe-form.component.html',
  styleUrl: './equipe-form.component.scss',
})
export class EquipeFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly equipeService = inject(EquipeService);

  @Output() equipeCadastrada = new EventEmitter<Equipe>();
  @Output() equipeAtualizada = new EventEmitter<Equipe>();
  @Output() edicaoCancelada = new EventEmitter<void>();

  private _equipeEmEdicao: Equipe | null = null;

  @Input()
  set equipeEmEdicao(equipe: Equipe | null) {
    if (equipe === null && this._equipeEmEdicao === null) {
      return;
    }

    this._equipeEmEdicao = equipe;
    this.mensagemSucesso = '';
    this.mensagemErro = '';

    if (equipe) {
      this.form.setValue({
        nomeTime: equipe.nomeTime,
        capitao: equipe.capitao,
        cidade: equipe.cidade,
      });
      this.form.markAsPristine();
      this.form.markAsUntouched();
    } else {
      this.form.reset();
    }
  }

  get equipeEditando(): Equipe | null {
    return this._equipeEmEdicao;
  }

  get modoEdicao(): boolean {
    return this._equipeEmEdicao !== null;
  }

  readonly form = this.fb.nonNullable.group({
    nomeTime: ['', [Validators.required, Validators.maxLength(120)]],
    capitao: ['', [Validators.required, Validators.maxLength(120)]],
    cidade: ['', [Validators.required, Validators.maxLength(120)]],
  });

  enviando = false;
  mensagemSucesso = '';
  mensagemErro = '';

  onSubmit(): void {
    this.mensagemSucesso = '';
    this.mensagemErro = '';

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const payload = {
      nomeTime: raw.nomeTime.trim(),
      capitao: raw.capitao.trim(),
      cidade: raw.cidade.trim(),
    };

    if (!payload.nomeTime || !payload.capitao || !payload.cidade) {
      this.mensagemErro = 'Preencha todos os campos com valores válidos.';
      return;
    }

    this.enviando = true;
    const equipeEditando = this._equipeEmEdicao;
    const requisicao$ = equipeEditando
      ? this.equipeService.atualizarEquipe(equipeEditando.id, payload)
      : this.equipeService.criarEquipe(payload);

    requisicao$
      .pipe(finalize(() => (this.enviando = false)))
      .subscribe({
        next: (equipeSalva) => {
          if (equipeEditando) {
            this.mensagemSucesso = `Equipe "${equipeSalva.nomeTime}" atualizada com sucesso!`;
            this._equipeEmEdicao = null;
            this.form.reset();
            this.equipeAtualizada.emit(equipeSalva);
          } else {
            this.mensagemSucesso = `Equipe "${equipeSalva.nomeTime}" inscrita com sucesso!`;
            this.form.reset();
            this.equipeCadastrada.emit(equipeSalva);
          }
        },
        error: (err: HttpErrorResponse) => {
          const campos = err.error?.campos as Record<string, string> | undefined;
          if (campos && Object.keys(campos).length > 0) {
            this.mensagemErro = Object.values(campos).join(' ');
          } else if (err.error?.message) {
            this.mensagemErro = err.error.message;
          } else {
            this.mensagemErro = equipeEditando
              ? 'Não foi possível atualizar a equipe. Verifique se a API está disponível.'
              : 'Não foi possível cadastrar a equipe. Verifique se a API está disponível.';
          }
        },
      });
  }

  cancelarEdicao(): void {
    this._equipeEmEdicao = null;
    this.form.reset();
    this.mensagemSucesso = '';
    this.mensagemErro = '';
    this.edicaoCancelada.emit();
  }

  campoInvalido(campo: 'nomeTime' | 'capitao' | 'cidade'): boolean {
    const control = this.form.controls[campo];
    return control.invalid && (control.dirty || control.touched);
  }
}
