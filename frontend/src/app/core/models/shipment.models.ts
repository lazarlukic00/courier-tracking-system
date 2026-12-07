export type ShipmentStatus =
  | 'CREATED'
  | 'ASSIGNED'
  | 'PICKED_UP'
  | 'OUT_FOR_DELIVERY'
  | 'DELIVERED'
  | 'RETURNED'
  | 'CANCELLED';

export interface CreateShipmentRequest {
  recipientName: string;
  recipientPhone: string;
  recipientAddress: string;
  recipientLat: number;
  recipientLng: number;
  weightKg: number;
  note: string | null;
}

export interface ShipmentEventResponse {
  status: ShipmentStatus;
  description: string;
  occurredAt: string;
}

export interface ShipmentResponse {
  id: number;
  trackingNumber: string;
  recipientName: string;
  recipientPhone: string;
  recipientAddress: string;
  recipientLat: number;
  recipientLng: number;
  weightKg: number;
  note: string | null;
  status: ShipmentStatus;
  deliveryAttempts: number;
  createdAt: string;
  history: ShipmentEventResponse[];
}

export interface ShipmentSummaryResponse {
  id: number;
  trackingNumber: string;
  recipientName: string;
  status: ShipmentStatus;
  createdAt: string;
}

export interface TrackingResponse {
  trackingNumber: string;
  status: ShipmentStatus;
  history: ShipmentEventResponse[];
}