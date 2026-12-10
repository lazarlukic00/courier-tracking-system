import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ShipmentService } from '../shipment.service';
import { ShipmentSummaryResponse } from '../../../core/models/shipment.models';
import { StatusBadge } from '../../../shared/status-badge/status-badge';

@Component({
  selector: 'app-shipment-list',
  imports: [DatePipe, RouterLink, StatusBadge],
  templateUrl: './shipment-list.html',
  styleUrl: './shipment-list.scss',
})
export class ShipmentList implements OnInit {
  private readonly shipmentService = inject(ShipmentService);

  protected readonly shipments = signal<ShipmentSummaryResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.shipmentService.getMyShipments().subscribe({
      next: (shipments) => {
        this.shipments.set(shipments);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Could not load your shipments. Please try again.');
        this.loading.set(false);
      },
    });
  }
}