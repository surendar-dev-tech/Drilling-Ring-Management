import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RigService } from '../../../services/rig.service';
import { Rig } from '../../../models/rig.model';

@Component({
  selector: 'app-rig-view',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './rig-view.component.html',
  styleUrls: ['./rig-view.component.css'],
})
export class RigViewComponent implements OnInit {
  rig: Rig | null = null;
  loading = true;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private rigService: RigService,
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.loading = false;
      return;
    }
    this.rigService.getById(+id).subscribe({
      next: (r) => {
        this.rig = r;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Rig not found';
        this.loading = false;
      },
    });
  }
}
