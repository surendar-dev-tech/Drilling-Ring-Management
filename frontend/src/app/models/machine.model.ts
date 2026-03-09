export interface Machine {
  id: number;
  machineName: string;
  rigId: number;
  /** Rig number for display (from API when available) */
  rigNumber?: string;
  /** HSD consumption factor: diesel_used = running_hours × rpm (e.g. 8 for Hitachi, 40 for Doosan) */
  rpm?: number;
  createdAt?: string;
}
