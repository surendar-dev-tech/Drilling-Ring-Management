export interface CumulativeReport {
  id: number;
  rigId: number;
  reportDate: string;
  previousUmMeter?: number;
  todayMeter?: number;
  umMeter?: number;
  previousObMeter?: number;
  todayOb?: number;
  obMeter?: number;
  previousCoalMeter?: number;
  todayCoal?: number;
  coalMeter?: number;
  previousCumHsd?: number;
  todayHsd?: number;
  cumHsd?: number;
}
