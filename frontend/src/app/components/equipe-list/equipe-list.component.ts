import { Component, EventEmitter, Input, OnInit, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { Equipe } from '../../models/equipe.model';
import { EquipeService } from '../../services/equipe.service';

@Component({
  selector: 'app-equipe-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './equipe-list.component.html',
  styleUrl: './equipe-list.component.scss',
})
export class EquipeListComponent implements OnInit {
  private readonly equipeService = inject(EquipeService);

  @Input() equipeSelecionadaId: number | null = null;
  @Output() equipesAtualizadas = new EventEmitter<Equipe[]>();
  @Output() editarEquipe = new EventEmitter<Equipe>();
  @Output() equipeExcluida = new EventEmitter<number>();

  equipes: Equipe[] = [];
  filtro = '';
  carregando = false;
  excluindoId: number | null = null;
  mensagemErro = '';

  ngOnInit(): void {
    this.carregarEquipes();
  }

  carregarEquipes(): void {
    this.carregando = true;
    this.mensagemErro = '';

    this.equipeService
      .listarEquipes()
      .pipe(finalize(() => (this.carregando = false)))
      .subscribe({
        next: (dados) => {
          this.equipes = dados;
          this.equipesAtualizadas.emit(this.equipes);
        },
        error: () => {
          this.mensagemErro =
            'Não foi possível carregar as equipes. Verifique a conexão com o servidor.';
        },
      });
  }

  adicionarEquipe(equipe: Equipe): void {
    this.equipes = [equipe, ...this.equipes];
    this.equipesAtualizadas.emit(this.equipes);
  }

  atualizarEquipe(equipeAtualizada: Equipe): void {
    this.equipes = this.equipes.map((equipe) =>
      equipe.id === equipeAtualizada.id ? equipeAtualizada : equipe
    );
    this.equipesAtualizadas.emit(this.equipes);
  }

  onExcluir(equipe: Equipe): void {
    const confirmado = window.confirm(
      `Deseja realmente excluir a equipe "${equipe.nomeTime}" (#${equipe.id})?`
    );
    if (!confirmado) {
      return;
    }

    this.excluindoId = equipe.id;
    this.mensagemErro = '';

    this.equipeService
      .excluirEquipe(equipe.id)
      .pipe(finalize(() => (this.excluindoId = null)))
      .subscribe({
        next: () => {
          this.equipes = this.equipes.filter((item) => item.id !== equipe.id);
          this.equipesAtualizadas.emit(this.equipes);
          this.equipeExcluida.emit(equipe.id);
        },
        error: () => {
          this.mensagemErro =
            'Não foi possível excluir a equipe. Verifique a conexão com o servidor.';
        },
      });
  }

  get equipesFiltradas(): Equipe[] {
    const termo = this.filtro.trim().toLowerCase();
    if (!termo) {
      return this.equipes;
    }

    return this.equipes.filter(
      (equipe) =>
        equipe.nomeTime.toLowerCase().includes(termo) ||
        equipe.capitao.toLowerCase().includes(termo) ||
        equipe.cidade.toLowerCase().includes(termo)
    );
  }
}
