
"use client";

import { useCallback, useEffect, useState } from "react";
import {
    FileText,
    Upload,
    RefreshCw,
    ExternalLink,
    CalendarDays,
    Building2,
    IndianRupee,
    CheckCircle2,
} from "lucide-react";
import DashboardShell from "@/components/layout/DashboardShell";
import { offerLetterService } from "@/services/offerLetterService";

const money = (value) =>
    value == null
        ? "—"
        : new Intl.NumberFormat("en-IN", {
            style: "currency",
            currency: "INR",
            maximumFractionDigits: 0,
        }).format(value);

const statusStyle = {
    PENDING: "bg-amber-100 text-amber-800",
    VERIFIED: "bg-emerald-100 text-emerald-800",
    REJECTED: "bg-red-100 text-red-800",
};

export default function OffersPage() {
    const [offers, setOffers] = useState([]);
    const [companyId, setCompanyId] = useState("");
    const [salary, setSalary] = useState("");
    const [joiningDate, setJoiningDate] = useState("");
    const [file, setFile] = useState(null);
    const [loading, setLoading] = useState(true);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const loadOffers = useCallback(async () => {
        setLoading(true);
        setError("");

        try {
            const { data } = await offerLetterService.getMyOffers();
            setOffers(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message || "Could not load your offers.");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadOffers();
    }, [loadOffers]);

    async function handleSubmit(event) {
        event.preventDefault();
        setError("");
        setSuccess("");

        if (!file || file.type !== "application/pdf") {
            setError("Please select a PDF offer letter.");
            return;
        }

        if (file.size > 5 * 1024 * 1024) {
            setError("The PDF must be 5 MB or smaller.");
            return;
        }

        const formData = new FormData();
        formData.append("companyId", companyId);
        formData.append("salary", salary);
        formData.append("joiningDate", joiningDate);
        formData.append("file", file);

        setSubmitting(true);

        try {
            await offerLetterService.submit(formData);
            setSuccess("Offer letter submitted successfully.");
            setCompanyId("");
            setSalary("");
            setJoiningDate("");
            setFile(null);
            event.target.reset();
            await loadOffers();
        } catch (err) {
            setError(err.message || "Could not submit the offer letter.");
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <DashboardShell title="My Offers">
            <div className="grid gap-6 xl:grid-cols-[minmax(0,0.9fr)_minmax(0,1.1fr)]">
                {/* Submit offer */}
                <section className="h-fit rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-5 sm:p-6">
                    <div className="mb-7 flex items-center gap-3">
                        <div className="rounded-xl bg-blue-100 p-3 text-blue-700">
                            <Upload className="h-5 w-5" />
                        </div>
                        <div>
                            <h2 className="font-semibold">
                                Submit offer letter
                            </h2>
                            <p className="mt-1 text-sm text-[var(--muted)]">
                                Upload your official offer as a PDF.
                            </p>
                        </div>
                    </div>

                    <form onSubmit={handleSubmit} className="space-y-6">
                        {/* Company */}
                        <div className="space-y-2">
                            <label
                                htmlFor="companyId"
                                className="flex items-center gap-2 text-sm font-medium"
                            >
                                <Building2 className="h-4 w-4 text-[var(--muted)]" />
                                Company ID
                            </label>
                            <input
                                id="companyId"
                                type="number"
                                min="1"
                                required
                                value={companyId}
                                onChange={(e) => setCompanyId(e.target.value)}
                                className="w-full rounded-xl border border-[var(--border)] bg-transparent px-4 py-3 outline-none transition focus:border-[var(--primary)] focus:ring-2 focus:ring-blue-500/20"
                                placeholder="Enter company ID"
                            />
                        </div>

                        {/* Salary */}
                        <div className="space-y-2">
                            <label
                                htmlFor="salary"
                                className="flex items-center gap-2 text-sm font-medium"
                            >
                                <IndianRupee className="h-4 w-4 text-[var(--muted)]" />
                                Annual salary (INR)
                            </label>
                            <input
                                id="salary"
                                type="number"
                                min="0.01"
                                step="0.01"
                                required
                                value={salary}
                                onChange={(e) => setSalary(e.target.value)}
                                className="w-full rounded-xl border border-[var(--border)] bg-transparent px-4 py-3 outline-none transition focus:border-[var(--primary)] focus:ring-2 focus:ring-blue-500/20"
                                placeholder="e.g. 850000"
                            />
                        </div>

                        {/* Joining date */}
                        <div className="space-y-2">
                            <label
                                htmlFor="joiningDate"
                                className="flex items-center gap-2 text-sm font-medium"
                            >
                                <CalendarDays className="h-4 w-4 text-[var(--muted)]" />
                                Joining date
                            </label>
                            <input
                                id="joiningDate"
                                type="date"
                                required
                                value={joiningDate}
                                onChange={(e) =>
                                    setJoiningDate(e.target.value)
                                }
                                className="w-full rounded-xl border border-[var(--border)] bg-transparent px-4 py-3 outline-none transition focus:border-[var(--primary)] focus:ring-2 focus:ring-blue-500/20"
                            />
                        </div>

                        {/* PDF upload */}
                        <div className="space-y-2">
                            <label
                                htmlFor="offerPdf"
                                className="block text-sm font-medium"
                            >
                                Offer letter PDF
                            </label>
                            <p className="text-xs text-[var(--muted)]">
                                PDF format only · Maximum size 5 MB
                            </p>

                            <label
                                htmlFor="offerPdf"
                                className="flex cursor-pointer flex-col items-center justify-center gap-3 rounded-xl border-2 border-dashed border-[var(--border)] px-4 py-6 text-center transition hover:border-[var(--primary)] hover:bg-blue-500/5"
                            >
                                <div className="rounded-full bg-blue-500/10 p-3 text-[var(--primary)]">
                                    <Upload className="h-5 w-5" />
                                </div>
                                <div>
                                    <p className="text-sm font-medium">
                                        {file
                                            ? file.name
                                            : "Click to choose your PDF"}
                                    </p>
                                    <p className="mt-1 text-xs text-[var(--muted)]">
                                        {file
                                            ? `${(file.size / (1024 * 1024)).toFixed(2)} MB`
                                            : "Select the official offer letter from your device"}
                                    </p>
                                </div>
                            </label>

                            <input
                                id="offerPdf"
                                type="file"
                                accept=".pdf,application/pdf"
                                required
                                onChange={(e) =>
                                    setFile(e.target.files?.[0] || null)
                                }
                                className="sr-only"
                            />
                        </div>

                        {/* Feedback */}
                        {error && (
                            <p
                                role="alert"
                                className="rounded-xl border border-red-500/20 bg-red-500/10 p-3 text-sm text-red-600"
                            >
                                {error}
                            </p>
                        )}

                        {success && (
                            <p
                                role="status"
                                className="flex items-center gap-2 rounded-xl border border-emerald-500/20 bg-emerald-500/10 p-3 text-sm text-emerald-600"
                            >
                                <CheckCircle2 className="h-4 w-4 shrink-0" />
                                {success}
                            </p>
                        )}

                        <button
                            type="submit"
                            disabled={submitting}
                            className="flex w-full items-center justify-center gap-2 rounded-xl bg-[var(--primary)] px-4 py-3 font-medium text-white transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-60"
                        >
                            <Upload className="h-4 w-4" />
                            {submitting ? "Submitting..." : "Submit offer"}
                        </button>
                    </form>
                </section>

                {/* Submitted offers */}
                <section className="min-w-0 rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-5 sm:p-6">
                    <div className="mb-6 flex items-center justify-between gap-3">
                        <div>
                            <h2 className="font-semibold">
                                Submitted offers
                            </h2>
                            <p className="mt-1 text-sm text-[var(--muted)]">
                                Track your offer verification status.
                            </p>
                        </div>

                        <button
                            type="button"
                            onClick={loadOffers}
                            disabled={loading}
                            aria-label="Refresh offers"
                            className="rounded-lg border border-[var(--border)] p-2 transition hover:bg-[var(--border)] disabled:opacity-50"
                        >
                            <RefreshCw
                                className={`h-4 w-4 ${loading ? "animate-spin" : ""}`}
                            />
                        </button>
                    </div>

                    {loading ? (
                        <p className="py-8 text-center text-sm text-[var(--muted)]">
                            Loading offers...
                        </p>
                    ) : error && offers.length === 0 ? (
                        <p className="text-sm text-red-600">{error}</p>
                    ) : offers.length === 0 ? (
                        <div className="py-10 text-center">
                            <FileText className="mx-auto mb-3 h-10 w-10 text-[var(--muted)]" />
                            <p className="font-medium">
                                No offers submitted yet
                            </p>
                            <p className="mt-1 text-sm text-[var(--muted)]">
                                Your submitted offer letters will appear here.
                            </p>
                        </div>
                    ) : (
                        <div className="space-y-4">
                            {offers.map((offer) => (
                                <article
                                    key={offer.id}
                                    className="rounded-xl border border-[var(--border)] p-4 transition hover:border-[var(--primary)]/40"
                                >
                                    <div className="flex flex-wrap items-start justify-between gap-3">
                                        <div className="min-w-0">
                                            <h3 className="break-words font-semibold">
                                                {offer.companyName ||
                                                    `Company #${offer.companyId}`}
                                            </h3>
                                            <p className="mt-2 text-sm text-[var(--muted)]">
                                                Annual salary:{" "}
                                                {money(offer.salary)}
                                            </p>
                                            <p className="mt-1 text-sm text-[var(--muted)]">
                                                Joining:{" "}
                                                {offer.joiningDate || "—"}
                                            </p>
                                        </div>

                                        <span
                                            className={`shrink-0 rounded-full px-3 py-1 text-xs font-semibold ${
                                                statusStyle[offer.status] ||
                                                "bg-gray-100 text-gray-700"
                                            }`}
                                        >
                                            {offer.status}
                                        </span>
                                    </div>

                                    {offer.adminRemarks && (
                                        <p className="mt-4 rounded-lg bg-black/5 p-3 text-sm dark:bg-white/5">
                                            <span className="font-medium">
                                                Admin remarks:{" "}
                                            </span>
                                            {offer.adminRemarks}
                                        </p>
                                    )}

                                    {offer.offerLetterUrl && (
                                        <a
                                            href={offer.offerLetterUrl}
                                            target="_blank"
                                            rel="noreferrer"
                                            className="mt-4 inline-flex items-center gap-2 text-sm font-medium text-[var(--primary)] hover:underline"
                                        >
                                            View offer PDF
                                            <ExternalLink className="h-3.5 w-3.5" />
                                        </a>
                                    )}
                                </article>
                            ))}
                        </div>
                    )}
                </section>
            </div>
        </DashboardShell>
    );
}
