
"use client";

import { useCallback, useEffect, useState } from "react";
import { FileText, RefreshCw, ExternalLink, CheckCircle, XCircle } from "lucide-react";
import DashboardShell from "@/components/layout/DashboardShell";
import { offerLetterService } from "@/services/offerLetterService";

const statusStyles = {
    PENDING: "bg-amber-100 text-amber-800",
    VERIFIED: "bg-emerald-100 text-emerald-800",
    REJECTED: "bg-red-100 text-red-800",
};

export default function AdminOffersPage() {
    const [offers, setOffers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [remarks, setRemarks] = useState({});
    const [busyId, setBusyId] = useState(null);

    const loadOffers = useCallback(async () => {
        setLoading(true);
        setError("");

        try {
            const { data } = await offerLetterService.getAll();
            setOffers(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message || "Could not load offers.");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadOffers();
    }, [loadOffers]);

    async function reviewOffer(id, status) {
        setError("");
        setMessage("");

        const adminRemarks = (remarks[id] || "").trim();

        if (status === "REJECTED" && !adminRemarks) {
            setError("Please enter remarks before rejecting an offer.");
            return;
        }

        const confirmed = window.confirm(
            `Are you sure you want to ${status.toLowerCase()} this offer?`
        );

        if (!confirmed) return;

        setBusyId(id);

        try {
            await offerLetterService.review(id, { status, adminRemarks });
            setMessage(`Offer #${id} marked ${status.toLowerCase()}.`);
            await loadOffers();
        } catch (err) {
            setError(err.message || "Could not review this offer.");
        } finally {
            setBusyId(null);
        }
    }

    return (
        <DashboardShell title="Offer Management">
            <div className="rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-6">
                <div className="mb-6 flex items-center justify-between gap-3">
                    <div>
                        <h2 className="font-semibold">Submitted offer letters</h2>
                        <p className="mt-1 text-sm text-[var(--muted)]">
                            Review student offers and update verification status.
                        </p>
                    </div>

                    <button
                        onClick={loadOffers}
                        disabled={loading}
                        aria-label="Refresh offers"
                        className="rounded-lg border border-[var(--border)] p-2"
                    >
                        <RefreshCw className="h-4 w-4" />
                    </button>
                </div>

                {error && (
                    <p role="alert" className="mb-4 text-sm text-red-600">
                        {error}
                    </p>
                )}
                {message && (
                    <p role="status" className="mb-4 text-sm text-emerald-600">
                        {message}
                    </p>
                )}

                {loading ? (
                    <p className="text-sm text-[var(--muted)]">Loading offers...</p>
                ) : offers.length === 0 ? (
                    <div className="py-12 text-center">
                        <FileText className="mx-auto mb-3 h-10 w-10 text-[var(--muted)]" />
                        <p className="font-medium">No offer letters submitted</p>
                    </div>
                ) : (
                    <div className="space-y-4">
                        {offers.map((offer) => (
                            <article
                                key={offer.id}
                                className="rounded-xl border border-[var(--border)] p-5"
                            >
                                <div className="flex flex-wrap items-start justify-between gap-3">
                                    <div>
                                        <h3 className="font-semibold">
                                            {offer.studentName || `Student #${offer.studentId}`}
                                        </h3>
                                        <p className="text-sm text-[var(--muted)]">
                                            Roll number: {offer.rollNumber || "—"}
                                        </p>
                                        <p className="mt-2 text-sm">
                                            Company: <strong>{offer.companyName || `Company #${offer.companyId}`}</strong>
                                        </p>
                                        <p className="text-sm">
                                            Salary: {offer.salary == null ? "—" : `₹${Number(offer.salary).toLocaleString("en-IN")}`}
                                        </p>
                                        <p className="text-sm">
                                            Joining date: {offer.joiningDate || "—"}
                                        </p>
                                    </div>

                                    <span
                                        className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyles[offer.status] || "bg-gray-100 text-gray-700"}`}
                                    >
                                        {offer.status}
                                    </span>
                                </div>

                                {offer.offerLetterUrl && (
                                    <a
                                        href={offer.offerLetterUrl}
                                        target="_blank"
                                        rel="noreferrer"
                                        className="mt-3 inline-flex items-center gap-2 text-sm font-medium text-[var(--primary)] hover:underline"
                                    >
                                        View offer PDF
                                        <ExternalLink className="h-4 w-4" />
                                    </a>
                                )}

                                {offer.adminRemarks && (
                                    <p className="mt-2 text-sm text-[var(--muted)]">
                                        Admin remarks: {offer.adminRemarks}
                                    </p>
                                )}

                                {offer.status === "PENDING" && (
                                    <div className="mt-4 border-t border-[var(--border)] pt-4">
                                        <label className="block text-sm font-medium">
                                            Review remarks
                                            <textarea
                                                rows={2}
                                                value={remarks[offer.id] || ""}
                                                onChange={(e) =>
                                                    setRemarks((previous) => ({
                                                        ...previous,
                                                        [offer.id]: e.target.value,
                                                    }))
                                                }
                                                maxLength={1000}
                                                placeholder="Optional for verification; required for rejection"
                                                className="mt-2 w-full rounded-xl border border-[var(--border)] bg-transparent px-3 py-2"
                                            />
                                        </label>

                                        <div className="mt-3 flex flex-wrap gap-3">
                                            <button
                                                onClick={() => reviewOffer(offer.id, "VERIFIED")}
                                                disabled={busyId === offer.id}
                                                className="inline-flex items-center gap-2 rounded-xl bg-emerald-600 px-4 py-2 text-sm font-medium text-white disabled:opacity-50"
                                            >
                                                <CheckCircle className="h-4 w-4" />
                                                {busyId === offer.id ? "Saving..." : "Verify"}
                                            </button>

                                            <button
                                                onClick={() => reviewOffer(offer.id, "REJECTED")}
                                                disabled={busyId === offer.id}
                                                className="inline-flex items-center gap-2 rounded-xl bg-red-600 px-4 py-2 text-sm font-medium text-white disabled:opacity-50"
                                            >
                                                <XCircle className="h-4 w-4" />
                                                Reject
                                            </button>
                                        </div>
                                    </div>
                                )}
                            </article>
                        ))}
                    </div>
                )}
            </div>
        </DashboardShell>
    );
}
