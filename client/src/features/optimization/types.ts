/** Decision state of an optimization run. SUPERSEDED: replaced by a newer calculation before anyone decided. */
export type RunStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'SUPERSEDED';

/** One line of the plan: which warehouse supplies which order. Always the whole order. */
export interface Assignment {
    orderId: string;
    storeName: string;
    warehouseId: number;
    warehouseName: string;
    distanceKm: number;
    /** Total weight of the order in kg. */
    weightKg: number;
    /** Distance × cost per km, paid whatever the load. */
    distanceCost: number;
    /** Distance × weight in tonnes × cost per tonne-km. */
    weightCost: number;
    /** Distance cost plus weight cost. */
    transportCost: number;
}

/** An order that no warehouse can supply in this run. It stays pending for the next wave. */
export interface UnmetOrder {
    orderId: string;
    storeName: string;
    reason: string;
}

/** One optimization run over a wave of orders, waiting for a manager decision. */
export interface OptimizationRun {
    /** Readable run id shown on the page, e.g. "RUN-20261230-210418-193". */
    id: string;
    /** Database id, used in the URLs to accept or reject the plan. */
    planId: number;
    strategy: 'BASELINE' | 'MILP';
    baselineCost: number;
    optimizedCost: number;
    /** Rates the transport costs were calculated with, in euros per km and per tonne-km. */
    costPerKm: number;
    costPerTonneKm: number;
    status: RunStatus;
    createdBy: string;
    decidedAt: string | null;
    decidedBy: string | null;
    rejectionReason: string | null;
    assignments: Assignment[];
    unmetOrders: UnmetOrder[];
}