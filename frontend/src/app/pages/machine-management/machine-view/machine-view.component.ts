import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MachineService } from '../../../services/machine.service';
import { Machine } from '../../../models/machine.model';

@Component({
  selector: 'app-machine-view',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './machine-view.component.html',
  styleUrls: ['./machine-view.component.css'],
})
export class MachineViewComponent implements OnInit {
  machine: Machine | null = null;
  loading = true;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private machineService: MachineService,
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.loading = false;
      return;
    }
    this.machineService.getById(+id).subscribe({
      next: (m) => {
        this.machine = m;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Machine not found';
        this.loading = false;
      },
    });
  }
}
