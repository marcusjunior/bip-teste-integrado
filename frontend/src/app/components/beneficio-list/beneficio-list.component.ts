import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BeneficioService } from '../../services/beneficio.service';
import { Beneficio, Transferencia } from '../../models/beneficio.model';

@Component({
  selector: 'app-beneficio-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './beneficio-list.component.html',
  styleUrls: ['./beneficio-list.component.css']
})
export class BeneficioListComponent implements OnInit {
  beneficios: Beneficio[] = [];
  loading = false;
  error: string | null = null;
  success: string | null = null;

  showCreateModal = false;
  showEditModal = false;
  showTransferModal = false;

  newBeneficio: Beneficio = {
    nome: '',
    descricao: '',
    valor: 0,
    ativo: true
  };

  editingBeneficio: Beneficio = {
    nome: '',
    descricao: '',
    valor: 0,
    ativo: true
  };

  transferencia: Transferencia = {
    origemId: 0,
    destinoId: 0,
    valor: 0
  };

  constructor(private beneficioService: BeneficioService) {
    console.log('BeneficioListComponent inicializado');
  }

  ngOnInit(): void {
    this.loadBeneficios();
  }

  loadBeneficios(): void {
    this.loading = true;
    this.error = null;
    console.log('Carregando lista de benefícios');

    this.beneficioService.getAll().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.loading = false;
        console.log('Benefícios carregados:', data.length);
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
        console.error('Erro ao carregar benefícios:', err);
      }
    });
  }

  openCreateModal(): void {
    this.newBeneficio = {
      nome: '',
      descricao: '',
      valor: 0,
      ativo: true
    };
    this.showCreateModal = true;
    console.log('Modal de criação aberto');
  }

  closeCreateModal(): void {
    this.showCreateModal = false;
  }

  createBeneficio(): void {
    if (!this.newBeneficio.nome || this.newBeneficio.valor <= 0) {
      this.error = 'Por favor, preencha todos os campos obrigatórios';
      return;
    }

    this.loading = true;
    console.log('Criando novo benefício:', this.newBeneficio);

    this.beneficioService.create(this.newBeneficio).subscribe({
      next: (created) => {
        this.success = 'Benefício criado com sucesso!';
        this.loading = false;
        this.closeCreateModal();
        this.loadBeneficios();
        console.log('Benefício criado:', created);
        setTimeout(() => this.success = null, 3000);
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
        console.error('Erro ao criar benefício:', err);
      }
    });
  }

  openEditModal(beneficio: Beneficio): void {
    this.editingBeneficio = { ...beneficio };
    this.showEditModal = true;
    console.log('Modal de edição aberto para:', beneficio.id);
  }

  closeEditModal(): void {
    this.showEditModal = false;
  }

  updateBeneficio(): void {
    if (!this.editingBeneficio.id) return;

    this.loading = true;
    console.log('Atualizando benefício:', this.editingBeneficio.id);

    this.beneficioService.update(this.editingBeneficio.id, this.editingBeneficio).subscribe({
      next: () => {
        this.success = 'Benefício atualizado com sucesso!';
        this.loading = false;
        this.closeEditModal();
        this.loadBeneficios();
        console.log('Benefício atualizado');
        setTimeout(() => this.success = null, 3000);
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
        console.error('Erro ao atualizar benefício:', err);
      }
    });
  }

  deleteBeneficio(id: number | undefined): void {
    if (!id) return;

    if (!confirm('Tem certeza que deseja excluir este benefício?')) {
      return;
    }

    this.loading = true;
    console.log('Removendo benefício:', id);

    this.beneficioService.delete(id).subscribe({
      next: () => {
        this.success = 'Benefício removido com sucesso!';
        this.loading = false;
        this.loadBeneficios();
        console.log('Benefício removido');
        setTimeout(() => this.success = null, 3000);
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
        console.error('Erro ao remover benefício:', err);
      }
    });
  }

  openTransferModal(): void {
    this.transferencia = {
      origemId: 0,
      destinoId: 0,
      valor: 0
    };
    this.showTransferModal = true;
    console.log('Modal de transferência aberto');
  }

  closeTransferModal(): void {
    this.showTransferModal = false;
  }

  realizarTransferencia(): void {
    if (!this.transferencia.origemId || !this.transferencia.destinoId || this.transferencia.valor <= 0) {
      this.error = 'Por favor, preencha todos os campos da transferência';
      return;
    }

    if (this.transferencia.origemId === this.transferencia.destinoId) {
      this.error = 'Origem e destino não podem ser iguais';
      return;
    }

    this.loading = true;
    console.log('Realizando transferência:', this.transferencia);

    this.beneficioService.transfer(this.transferencia).subscribe({
      next: () => {
        this.success = 'Transferência realizada com sucesso!';
        this.loading = false;
        this.closeTransferModal();
        this.loadBeneficios();
        console.log('Transferência concluída');
        setTimeout(() => this.success = null, 3000);
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
        console.error('Erro ao realizar transferência:', err);
      }
    });
  }

  clearMessages(): void {
    this.error = null;
    this.success = null;
  }
}

