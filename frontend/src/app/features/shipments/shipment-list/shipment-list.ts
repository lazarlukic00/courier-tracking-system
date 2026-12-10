import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ShipmentService } from '../shipment.service';
import { ShipmentSummaryResponse } from '../../../core/models/shipment.models';
import { ApiError } from '../../../core/models/api-error.models';
import { StatusBadge } from '../../../shared/status-badge/status-badge';

@Component({
  selector: 'app-shipment-list',
  imports: [DatePipe, RouterLink, ReactiveFormsModule, StatusBadge],
  templateUrl: './shipment-list.html',
  styleUrl: './shipment-list.scss',
})
export class ShipmentList implements OnInit {
  private readonly shipmentService = inject(ShipmentService);
  private readonly fb = inject(FormBuilder);

  protected readonly shipments = signal<ShipmentSummaryResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly filterError = signal<string | null>(null);

  protected readonly filterForm = this.fb.nonNullable.group({
    from: '',
    to: '',
  });

  ngOnInit(): void {
    this.load();
  }

  applyFilter(): void {
    const { from, to } = this.filterForm.getRawValue();

    if (from && to && from > to) {
      this.filterError.set('"From" date must be before "to" date.');
      return;
    }

    this.filterError.set(null);
    this.load();
  }

  clearFilter(): void {
    this.filterForm.reset();
    this.filterError.set(null);
    this.load();
  }

  load(): void {
    const { from, to } = this.filterForm.getRawValue();
    this.loading.set(true);
    this.errorMessage.set(null);

    this.shipmentService.getMyShipments(from || undefined, to || undefined).subscribe({
      next: (shipments) => {
        this.shipments.set(shipments);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        const apiError = err.error as ApiError | null;
        this.errorMessage.set(apiError?.message ?? 'Could not load your shipments. Please try again.');
        this.loading.set(false);
      },
    });
  }
}