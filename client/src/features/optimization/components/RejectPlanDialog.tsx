import { useState } from 'react';
import Modal from '../../../components/ui/Modal';
import Button from '../../../components/ui/Button';
import TextField from '../../../components/ui/TextField';
import DetailList from '../../../components/ui/DetailList';
import type { OptimizationRun } from '../types';
import styles from './PlanDialogs.module.css';

/** Same limit as the reject_reason column in the database. */
const MAX_REASON_LENGTH = 500;

interface RejectPlanDialogProps {
    /** The run to reject. */
    run: OptimizationRun;
    /** Whether the dialog is shown. */
    open: boolean;
    /** True while the request is running; disables the buttons. */
    saving: boolean;
    /** Error message from the backend if the last attempt failed. */
    error: string | null;
    onCancel: () => void;
    onConfirm: (reason: string) => void;
}

/**
 * Asks for a reason before a plan is rejected (US 6.3, designed by Ceyda).
 * The page only renders it while it is open, so every time it opens the reason starts empty.
 */
export default function RejectPlanDialog({ run, open, saving, error, onCancel, onConfirm }: RejectPlanDialogProps) {
    const [reason, setReason] = useState('');
    const [reasonError, setReasonError] = useState('');

    const handleReject = () => {
        if (reason.trim() === '') {
            setReasonError('Please enter a reason for the rejection.');
            return;
        }
        setReasonError('');
        onConfirm(reason.trim());
    };

    return (
        <Modal
            open={open}
            onClose={onCancel}
            title="Reject optimization plan?"
            description="The proposed warehouse assignments will not be applied. The orders stay pending, so you can rerun the optimization."
            actions={
                <>
                    <Button variant="secondary" onClick={onCancel} disabled={saving}>
                        Go Back
                    </Button>
                    <Button variant="danger" onClick={handleReject} disabled={saving}>
                        {saving ? 'Rejecting…' : 'Reject Plan'}
                    </Button>
                </>
            }
        >
            <DetailList
                items={[
                    { label: 'Optimization Run', value: run.id },
                    { label: 'Decision', value: 'Rejected' },
                    { label: 'Suggested Next Action', value: 'Edit wave / rerun' },
                ]}
            />

            <div className={styles.field}>
                <TextField
                    label="Reason"
                    required
                    value={reason}
                    maxLength={MAX_REASON_LENGTH}
                    onChange={(event) => setReason(event.target.value)}
                    error={reasonError || undefined}
                    placeholder="Why is this plan rejected?"
                />
            </div>

            {error && (
                <p className={styles.error} role="alert">
                    {error}
                </p>
            )}
        </Modal>
    );
}