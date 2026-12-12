
"use client";

import { useEffect, useState } from "react";
import {
    Users,
    UserCheck,
    UserX,
    Briefcase,
    FileSpreadsheet,
    Download,
    RefreshCw,
    FileText,
} from "lucide-react";
import DashboardShell from "@/components/layout/DashboardShell";
import ProtectedRoute from "@/components/layout/ProtectedRoute";
import adminReportService from "@/services/adminReportService";
import toast from "react-hot-toast";

function StatCard({ title, value, icon: Icon, color }) {
    return (
        <div className="rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-5">
            <div className={`mb-4 flex h-11 w-11 items-center justify-center rounded-xl ${color}`}>
                <Icon size={22} />
            </div>
            <p className="text-sm text-[var(--muted)]">{title}</p>
            <h2 className="mt-2 text-2xl font-bold text-[var(--foreground)]">
                {value ?? 0}
            </h2>
        </div>
    );
}

function ExportButtons({ type, onDownload, downloading }) {
    return (
        <div className="flex flex-wrap gap-2">
            {["csv", "xlsx", "pdf"].map((format) => (
                <button
                    key={format}
                    disabled={!!downloading}
                    onClick={() => onDownload(type, format)}
                    className="inline-flex items-center gap-2 rounded-lg border border-[var(--border)] px-3 py-2 text-xs font-semibold text-[var(--foreground)] transition hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-50 dark:hover:bg-white/5"
                >
                    <Download size={14} />
                    {downloading === `${type}-${format}`
                        ? "Downloading..."
                        : format.toUpperCase()}
                </button>
            ))}
        </div>
    );
}

function ReportTable({ title, description, children, type, onDownload, downloading }) {
    return (
        <section className="overflow-hidden rounded-2xl border border-[var(--border)] bg-[var(--surface)]">
            <div className="flex flex-wrap items-center justify-between gap-4 border-b border-[var(--border)] p-5">
                <div>
                    <h2 className="font-bold text-[var(--foreground)]">{title}</h2>
                    <p className="mt-1 text-sm text-[var(--muted)]">{description}</p>
                </div>

                <ExportButtons
                    type={type}
                    onDownload={onDownload}
                    downloading={downloading}
                />
            </div>

            {children}
        </section>
    );
}

function formatDate(value) {
    if (!value) return "—";

    return new Date(value).toLocaleDateString("en-IN");
}

export default function AdminReportsPage() {
    const [summary, setSummary] = useState(null);
    const [applications, setApplications] = useState([]);
    const [drives, setDrives] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [downloading, setDownloading] = useState("");

    async function loadReports() {
        try {
            setLoading(true);
            setError("");

            const [summaryData, applicationData, driveData] =
                await Promise.all([
                    adminReportService.getPlacementSummary(),
                    adminReportService.getApplications(),
                    adminReportService.getDrives(),
                ]);

            setSummary(summaryData);
            setApplications(Array.isArray(applicationData) ? applicationData : []);
            setDrives(Array.isArray(driveData) ? driveData : []);
        } catch (err) {
            console.error("Failed to load reports:", err);
            setError(err.message || "Could not load reports.");
        } finally {
            setLoading(false);
        }
    }

    useEffect(() => {
        loadReports();
    }, []);

    async function handleDownload(type, format) {
        const key = `${type}-${format}`;

        try {
            setDownloading(key);

            const response = await adminReportService.downloadReport(
                type,
                format
            );

            const blob = new Blob([response.data], {
                type: response.headers["content-type"],
            });

            const url = window.URL.createObjectURL(blob);
            const link = document.createElement("a");

            link.href = url;
            link.download = `${type}-report.${format === "xlsx" ? "xlsx" : format}`;
            document.body.appendChild(link);
            link.click();
            link.remove();

            window.URL.revokeObjectURL(url);

            toast.success(`${type} report downloaded`);
        } catch (err) {
            console.error("Report download failed:", err);
            toast.error(err.message || "Could not download report");
        } finally {
            setDownloading("");
        }
    }

    if (loading) {
        return (
            <ProtectedRoute requiredRole="ADMIN">
                <DashboardShell title="Admin Reports">
                    <div className="flex min-h-64 items-center justify-center gap-3 text-[var(--muted)]">
                        <RefreshCw className="animate-spin" size={20} />
                        Loading reports...
                    </div>
                </DashboardShell>
            </ProtectedRoute>
        );
    }

    return (
        <ProtectedRoute requiredRole="ADMIN">
            <DashboardShell title="Admin Reports">
                <main className="space-y-6 pb-8">

                    <div className="flex flex-wrap items-center justify-between gap-4">
                        <div>
                            <h1 className="text-2xl font-bold text-[var(--foreground)]">
                                Reports & Data Export
                            </h1>
                            <p className="mt-1 text-sm text-[var(--muted)]">
                                View placement reports and export your data.
                            </p>
                        </div>

                        <button
                            onClick={loadReports}
                            className="inline-flex items-center gap-2 rounded-xl border border-[var(--border)] px-4 py-2.5 text-sm font-semibold text-[var(--foreground)] hover:bg-slate-100 dark:hover:bg-white/5"
                        >
                            <RefreshCw size={16} />
                            Refresh
                        </button>
                    </div>

                    {error && (
                        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                            {error}
                            <button
                                onClick={loadReports}
                                className="ml-3 font-bold underline"
                            >
                                Retry
                            </button>
                        </div>
                    )}

                    {summary && (
                        <>
                            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">
                                <StatCard
                                    title="Total Students"
                                    value={summary.totalStudents}
                                    icon={Users}
                                    color="bg-blue-100 text-blue-700"
                                />
                                <StatCard
                                    title="Placed Students"
                                    value={summary.placedStudents}
                                    icon={UserCheck}
                                    color="bg-emerald-100 text-emerald-700"
                                />
                                <StatCard
                                    title="Unplaced Students"
                                    value={summary.unplacedStudents}
                                    icon={UserX}
                                    color="bg-rose-100 text-rose-700"
                                />
                                <StatCard
                                    title="Placement Percentage"
                                    value={`${summary.placementPercentage ?? 0}%`}
                                    icon={FileSpreadsheet}
                                    color="bg-violet-100 text-violet-700"
                                />
                                <StatCard
                                    title="Total Applications"
                                    value={summary.totalApplications}
                                    icon={FileText}
                                    color="bg-amber-100 text-amber-700"
                                />
                                <StatCard
                                    title="Total Drives"
                                    value={summary.totalDrives}
                                    icon={Briefcase}
                                    color="bg-cyan-100 text-cyan-700"
                                />
                            </div>

                            <ReportTable
                                title="Placement Summary"
                                description="Overall placement statistics"
                                type="placements"
                                onDownload={handleDownload}
                                downloading={downloading}
                            >
                                <div className="p-5 text-sm text-[var(--muted)]">
                                    Download the complete placement summary in CSV, Excel or PDF format.
                                </div>
                            </ReportTable>
                        </>
                    )}

                    <ReportTable
                        title={`Application Report (${applications.length})`}
                        description="Student applications and their current statuses"
                        type="applications"
                        onDownload={handleDownload}
                        downloading={downloading}
                    >
                        <div className="overflow-x-auto">
                            <table className="w-full min-w-[900px] text-left text-sm">
                                <thead className="bg-slate-50 text-xs uppercase text-slate-500 dark:bg-white/[0.03]">
                                <tr>
                                    <th className="px-4 py-3">Student</th>
                                    <th className="px-4 py-3">Roll Number</th>
                                    <th className="px-4 py-3">Company</th>
                                    <th className="px-4 py-3">Role</th>
                                    <th className="px-4 py-3">Branch</th>
                                    <th className="px-4 py-3">Status</th>
                                    <th className="px-4 py-3">Applied At</th>
                                </tr>
                                </thead>

                                <tbody className="divide-y divide-[var(--border)]">
                                {applications.map((app) => (
                                    <tr key={app.applicationId}>
                                        <td className="px-4 py-3 font-medium text-[var(--foreground)]">
                                            {app.studentName || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {app.rollNumber || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {app.companyName || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {app.role || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {app.branch || "—"}
                                        </td>
                                        <td className="px-4 py-3">
                                                <span className="rounded-full bg-blue-50 px-2.5 py-1 text-xs font-semibold text-blue-700">
                                                    {app.status}
                                                </span>
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {formatDate(app.appliedAt)}
                                        </td>
                                    </tr>
                                ))}

                                {applications.length === 0 && (
                                    <tr>
                                        <td colSpan={7} className="p-6 text-center text-[var(--muted)]">
                                            No applications available.
                                        </td>
                                    </tr>
                                )}
                                </tbody>
                            </table>
                        </div>
                    </ReportTable>

                    <ReportTable
                        title={`Drive Report (${drives.length})`}
                        description="Placement drives and application counts"
                        type="drives"
                        onDownload={handleDownload}
                        downloading={downloading}
                    >
                        <div className="overflow-x-auto">
                            <table className="w-full min-w-[850px] text-left text-sm">
                                <thead className="bg-slate-50 text-xs uppercase text-slate-500 dark:bg-white/[0.03]">
                                <tr>
                                    <th className="px-4 py-3">Company</th>
                                    <th className="px-4 py-3">Role</th>
                                    <th className="px-4 py-3">Package</th>
                                    <th className="px-4 py-3">Location</th>
                                    <th className="px-4 py-3">Deadline</th>
                                    <th className="px-4 py-3">Applications</th>
                                </tr>
                                </thead>

                                <tbody className="divide-y divide-[var(--border)]">
                                {drives.map((drive) => (
                                    <tr key={drive.driveId}>
                                        <td className="px-4 py-3 font-medium text-[var(--foreground)]">
                                            {drive.companyName || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {drive.role || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {drive.jobPackage || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {drive.jobLocation || "—"}
                                        </td>
                                        <td className="px-4 py-3 text-[var(--muted)]">
                                            {formatDate(drive.deadline)}
                                        </td>
                                        <td className="px-4 py-3 font-semibold text-[var(--foreground)]">
                                            {drive.totalApplications ?? 0}
                                        </td>
                                    </tr>
                                ))}

                                {drives.length === 0 && (
                                    <tr>
                                        <td colSpan={6} className="p-6 text-center text-[var(--muted)]">
                                            No drives available.
                                        </td>
                                    </tr>
                                )}
                                </tbody>
                            </table>
                        </div>
                    </ReportTable>
                </main>
            </DashboardShell>
        </ProtectedRoute>
    );
}
