import type { OptimizationRun, RunStatus } from '../types';
import { apiFetch } from '../../../api/apiFetch';

/**
 * Thrown when the backend refuses a decision: the plan was already decided, replaced,
 * or the orders or stock changed since it was calculated. The message is meant for the user.
 */
export class PlanDecisionError extends Error {}

/** Thrown when a plan should be calculated, but no order waits for a warehouse. The message is meant for the user. */
export class NoPendingOrdersError extends Error {}

/** The plan as the backend returns it. */
interface PlanResponse {
    id: number;
    runId: string;
    strategy: 'BASELINE' | 'MILP';
    status: RunStatus;
    baselineCost: number;
    optimizedCost: number;
    costPerKm: number;
    costPerTonneKm: number;
    createdAt: string;
    createdBy: string;
    decidedAt: string | null;
    decidedBy: string | null;
    rejectReason: string | null;
    assignments: {
        orderId: number;
        storeName: string;
        warehouseId: number;
        warehouseName: string;
        distanceKm: number;
        weightKg: number;
        distanceCost: number;
        weightCost: number;
        transportCost: number;
    }[];
    unmetOrders: { orderId: number; storeName: string; reason: string }[];
}

function formatOrderId(id: number): string {
    return `#${id}`;
}

function toRun(plan: PlanResponse): OptimizationRun {
    return {
        id: plan.runId,
        planId: plan.id,
        strategy: plan.strategy,
        baselineCost: plan.baselineCost,
        optimizedCost: plan.optimizedCost,
        costPerKm: plan.costPerKm,
        costPerTonneKm: plan.costPerTonneKm,
        status: plan.status,
        createdBy: plan.createdBy,
        decidedAt: plan.decidedAt,
        decidedBy: plan.decidedBy,
        rejectionReason: plan.rejectReason,
        assignments: plan.assignments.map((assignment) => ({
            ...assignment,
            orderId: formatOrderId(assignment.orderId),
        })),
        unmetOrders: plan.unmetOrders.map((unmet) => ({ ...unmet, orderId: formatOrderId(unmet.orderId) })),
    };
}

/** Reads {"message": "..."} from an error response, or uses the fallback if there is none. */
async function readErrorMessage(response: Response, fallback: string): Promise<string> {
    try {
        const body = await response.json();
        return typeof body?.message === 'string' ? body.message : fallback;
    } catch {
        return fallback;
    }
}

/** Calculates and stores a new plan for all orders that wait for a warehouse (US 5.1). */
export async function createOptimizationPlan(): Promise<OptimizationRun> {
    const response = await apiFetch('/api/optimization/plan', { method: 'POST' });

    // 409: no pending orders, nothing was stored and the current plan stays
    if (response.status === 409) {
        throw new NoPendingOrdersError(
            await readErrorMessage(response, 'There are no pending orders to plan right now.'),
        );
    }
    if (!response.ok) {
        throw new Error(`Failed to calculate the plan (${response.status})`);
    }

    return toRun(await response.json());
}

/** The latest calculated plan, or null if none was calculated yet. Survives a page reload. */
export async function getLatestOptimizationRun(): Promise<OptimizationRun | null> {
    const response = await apiFetch('/api/optimization/plans/latest');

    if (response.status === 204) {
        return null;
    }
    if (!response.ok) {
        throw new Error(`Failed to load the plan (${response.status})`);
    }

    return toRun(await response.json());
}

async function decide(url: string, body: object | undefined, fallback: string): Promise<OptimizationRun> {
    const response = await apiFetch(url, {
        method: 'POST',
        headers: body ? { 'Content-Type': 'application/json' } : undefined,
        body: body ? JSON.stringify(body) : undefined,
    });

    // 400: invalid reason, 404: unknown plan, 409: already decided or outdated
    if (response.status === 400 || response.status === 404 || response.status === 409) {
        throw new PlanDecisionError(await readErrorMessage(response, fallback));
    }
    if (!response.ok) {
        throw new Error(`${fallback} (${response.status})`);
    }

    return toRun(await response.json());
}

/** Accepts the plan: stock is reserved and the orders start processing (US 6.2). */
export function acceptOptimizationRun(planId: number): Promise<OptimizationRun> {
    return decide(`/api/optimization/plans/${planId}/accept`, undefined, 'The plan could not be accepted.');
}

/** Rejects the plan with a reason; the orders stay pending (US 6.3). */
export function rejectOptimizationRun(planId: number, reason: string): Promise<OptimizationRun> {
    return decide(`/api/optimization/plans/${planId}/reject`, { reason }, 'The plan could not be rejected.');
}