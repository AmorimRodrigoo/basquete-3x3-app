import { Component, ViewChild } from '@angular/core';
import { Equipe } from './models/equipe.model';
import { EquipeFormComponent } from './components/equipe-form/equipe-form.component';
import { EquipeListComponent } from './components/equipe-list/equipe-list.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [EquipeFormComponent, EquipeListComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent {
  @ViewChild(EquipeListComponent) equipeList?: EquipeListComponent;

  totalEquipes = 0;
  totalCidades = 0;
  equipeEmEdicao: Equipe | null = null;

  onEquipeCadastrada(equipe: Equipe): void {
    this.equipeList?.adicionarEquipe(equipe);
  }

  onSelecionarEdicao(equipe: Equipe): void {
    this.equipeEmEdicao = { ...equipe };
  }

  onEquipeAtualizada(equipe: Equipe): void {
    this.equipeList?.atualizarEquipe(equipe);
    this.equipeEmEdicao = null;
  }

  onEdicaoCancelada(): void {
    this.equipeEmEdicao = null;
  }

  onEquipesAtualizadas(equipes: Equipe[]): void {
    this.totalEquipes = equipes.length;
    this.totalCidades = new Set(
      equipes.map((e) => e.cidade.trim().toLowerCase()).filter(Boolean)
    ).size;
  }
}
