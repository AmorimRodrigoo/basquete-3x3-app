import { Component, Input, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';
import { Chaveamento, RodadaPlayoff } from '../../models/chaveamento.model';
import { ChaveamentoService } from '../../services/chaveamento.service';

@Component({
  selector: 'app-chaveamento',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './chaveamento.component.html',
  styleUrl: './chaveamento.component.scss',
})
export class ChaveamentoComponent implements OnInit {
  private readonly chaveamentoService = inject(ChaveamentoService);

  @Input() totalEquipes = 0;

  chaveamento: Chaveamento | null = null;
  carregando = false;
  sorteando = false;
  mensagemSucesso = '';
  mensagemErro = '';

  ngOnInit(): void {
    this.recarregarChaveamento();
  }

  recarregarChaveamento(): void {
    this.carregando = true;
    this.mensagemErro = '';

    this.chaveamentoService
      .obterChaveamento()
      .pipe(finalize(() => (this.carregando = false)))
      .subscribe({
        next: (dados) => {
          this.chaveamento = dados;
        },
        error: () => {
          this.mensagemErro =
            'Não foi possível carregar o chaveamento. Verifique se a API está disponível.';
        },
      });
  }

  sortear(): void {
    this.sorteando = true;
    this.mensagemSucesso = '';
    this.mensagemErro = '';

    this.chaveamentoService
      .sortearChaveamento()
      .pipe(finalize(() => (this.sorteando = false)))
      .subscribe({
        next: (dados) => {
          this.chaveamento = dados;
          this.mensagemSucesso = `Chaveamento de playoffs gerado para ${dados.totalEquipes} equipes!`;
        },
        error: (err: HttpErrorResponse) => {
          this.mensagemErro =
            err.error?.message ||
            'Não foi possível sortear o chaveamento. Cadastre pelo menos 2 equipes.';
        },
      });
  }

  get chaveBInvertida(): RodadaPlayoff[] {
    if (!this.chaveamento?.chaveB) {
      return [];
    }
    return [...this.chaveamento.chaveB].reverse();
  }

  get equipesDisponiveis(): number {
    return this.totalEquipes > 0
      ? this.totalEquipes
      : (this.chaveamento?.totalEquipesAtuais ?? 0);
  }

  get podeSortear(): boolean {
    return this.equipesDisponiveis >= 2 && !this.sorteando;
  }
}
