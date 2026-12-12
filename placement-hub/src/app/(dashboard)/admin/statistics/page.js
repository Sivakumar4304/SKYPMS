
"use client";

import { useEffect, useState } from "react";
import {
    ResponsiveContainer,
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    Legend,
    PieChart,
    Pie,
    Cell,
} from "recharts";
import {
    TrendingUp,
    Users,
    Trophy,
    BriefcaseBusiness,
    RefreshCw,
} from "lucide-react";
import placementStatisticsService from "@/services/placementStatisticsService";

const COLORS = [
    "#6366f1",
    "#06b6d4",
    "#10b981",
    "#f59e0b",
    "#ec4899",
    "#8b5cf6",
    "#f97316",
    "#14b8a6",
];

const formatLPA = (value) =>
    `₹${(Number(value || 0) / 100000).toFixed(2)} LPA`;

const formatRupees = (value) =>
    `₹${Number(value || 0).toLocaleString("en-IN")}`;

function StatCard({ title, value, subtitle, icon: Icon, accent }) {
    return (
        <div className="relative overflow-hidden rounded-2xl border border-slate-200 bg-white p-5 shadow-sm transition hover:-translate-y-1 hover:shadow-lg">
            <div
                className={`mb-4 flex h-11 w-11 items-center justify-center rounded-xl ${accent}`}
            >
                <Icon size={22} />
            </div>
            <p className="text-sm font-medium text-slate-500">{title}</p>
            <h2 className="mt-2 text-2xl font-bold tracking-tight text-slate-900">
                {value}
            </h2>
            <p className="mt-2 text-xs text-slate-500">{subtitle}</p>
        </div>
    );
}

function ChartCard({ title, subtitle, children }) {
    return (
        <section className="min-w-0 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <h3 className="text-base font-bold text-slate-900">{title}</h3>
            <p className="mt-1 text-sm text-slate-500">{subtitle}</p>
            <div className="mt-5 h-72 w-full">{children}</div>
        </section>
    );
}

export default function PlacementStatisticsPage() {
    const [stats, setStats] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    async function loadStatistics() {
        try {
            setLoading(true);
            setError("");
            const data = await placementStatisticsService.getStatistics();
            setStats(data);
        } catch (err) {
            console.error("Failed to load placement statistics:", err);
            setError(
                err?.response?.data?.message ||
                "Could not load placement statistics. Check the backend and login session."
            );
        } finally {
            setLoading(false);
        }
    }

    useEffect(() => {
        loadStatistics();
    }, []);

    if (loading) {
        return (
            <div className="flex min-h-80 items-center justify-center text-slate-500">
                <RefreshCw className="mr-3 animate-spin" size={20} />
                Loading placement analytics...
            </div>
        );
    }

    if (error) {
        return (
            <div className="rounded-2xl border border-red-200 bg-red-50 p-6">
                <h2 className="font-bold text-red-700">Unable to load analytics</h2>
                <p className="mt-2 text-sm text-red-600">{error}</p>
                <button
                    onClick={loadStatistics}
                    className="mt-4 rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700"
                >
                    Try again
                </button>
            </div>
        );
    }

    const branches = (stats?.branchWisePlacements || []).map((item) => ({
        name: item.branch,
        students: Number(item.placedStudents || 0),
    }));

    const companies = (stats?.companyWiseHiring || []).map((item) => ({
        name: item.companyName,
        offers: Number(item.verifiedOffers || 0),
        totalSalary: Number(item.totalSalary || 0),
        averagePackage:
            Number(item.verifiedOffers || 0) > 0
                ? Number(item.totalSalary || 0) / Number(item.verifiedOffers)
                : 0,
    }));

    const studentOffers = stats?.offersPerStudent || [];

    return (
        <main className="space-y-6 pb-8">
            {/* Header */}
            <div className="flex flex-wrap items-center justify-between gap-4">
                <div>
                    <p className="text-sm font-semibold uppercase tracking-[0.18em] text-indigo-600">
                        PlacementHub Analytics
                    </p>
                    <h1 className="mt-2 text-2xl font-bold tracking-tight text-white sm:text-3xl">
                        Placement Statistics
                    </h1>
                    <p className="mt-2 text-sm text-slate-300">
                        A visual overview of verified placement offers and packages.
                    </p>
                </div>

                <button
                    onClick={loadStatistics}
                    className="inline-flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 shadow-sm transition hover:bg-slate-50"
                >
                    <RefreshCw size={16} />
                    Refresh data
                </button>
            </div>

            {/* KPI cards */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
                <StatCard
                    title="Highest Package"
                    value={formatLPA(stats?.highestPackage)}
                    subtitle="Highest verified offer"
                    icon={Trophy}
                    accent="bg-amber-100 text-amber-700"
                />
                <StatCard
                    title="Average Package"
                    value={formatLPA(stats?.averagePackage)}
                    subtitle="Average of verified offers"
                    icon={TrendingUp}
                    accent="bg-indigo-100 text-indigo-700"
                />
                <StatCard
                    title="Verified Offers"
                    value={Number(stats?.totalVerifiedOffers || 0).toLocaleString("en-IN")}
                    subtitle="Offers approved by admin"
                    icon={BriefcaseBusiness}
                    accent="bg-cyan-100 text-cyan-700"
                />
                <StatCard
                    title="Students Placed"
                    value={Number(stats?.totalPlacedStudents || 0).toLocaleString("en-IN")}
                    subtitle="Unique students with verified offers"
                    icon={Users}
                    accent="bg-emerald-100 text-emerald-700"
                />
            </div>

            {/* Charts */}
            <div className="grid grid-cols-1 gap-5 xl:grid-cols-2">
                <ChartCard
                    title="Branch-wise Placements"
                    subtitle="Number of unique placed students in each branch"
                >
                    {branches.length ? (
                        <ResponsiveContainer width="100%" height="100%">
                            <BarChart
                                data={branches}
                                margin={{ top: 8, right: 12, left: -18, bottom: 4 }}
                            >
                                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                                <XAxis
                                    dataKey="name"
                                    tick={{ fill: "#64748b", fontSize: 12 }}
                                    axisLine={false}
                                    tickLine={false}
                                />
                                <YAxis
                                    allowDecimals={false}
                                    tick={{ fill: "#64748b", fontSize: 12 }}
                                    axisLine={false}
                                    tickLine={false}
                                />
                                <Tooltip
                                    cursor={{ fill: "#eef2ff" }}
                                    formatter={(value) => [value, "Students"]}
                                />
                                <Bar
                                    dataKey="students"
                                    name="Placed Students"
                                    fill="#6366f1"
                                    radius={[7, 7, 0, 0]}
                                    maxBarSize={72}
                                />
                            </BarChart>
                        </ResponsiveContainer>
                    ) : (
                        <EmptyChart />
                    )}
                </ChartCard>

                <ChartCard
                    title="Company-wise Hiring"
                    subtitle="Share of verified offers by company"
                >
                    {companies.length ? (
                        <ResponsiveContainer width="100%" height="100%">
                            <PieChart>
                                <Pie
                                    data={companies}
                                    dataKey="offers"
                                    nameKey="name"
                                    cx="50%"
                                    cy="46%"
                                    innerRadius={62}
                                    outerRadius={100}
                                    paddingAngle={3}
                                    cornerRadius={5}
                                >
                                    {companies.map((company, index) => (
                                        <Cell
                                            key={company.name}
                                            fill={COLORS[index % COLORS.length]}
                                            stroke="#ffffff"
                                            strokeWidth={2}
                                        />
                                    ))}
                                </Pie>
                                <Tooltip formatter={(value) => [value, "Verified offers"]} />
                                <Legend
                                    verticalAlign="bottom"
                                    height={40}
                                    wrapperStyle={{ fontSize: 11 }}
                                />
                            </PieChart>
                        </ResponsiveContainer>
                    ) : (
                        <EmptyChart />
                    )}
                </ChartCard>

                <div className="xl:col-span-2">
                    <ChartCard
                        title="Average Package by Company"
                        subtitle="Average verified offer value per company, in LPA"
                    >
                        {companies.length ? (
                            <ResponsiveContainer width="100%" height="100%">
                                <BarChart
                                    data={companies.map((company) => ({
                                        ...company,
                                        packageLPA: Number(
                                            (company.averagePackage / 100000).toFixed(2)
                                        ),
                                    }))}
                                    margin={{ top: 8, right: 16, left: 4, bottom: 35 }}
                                >
                                    <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                                    <XAxis
                                        dataKey="name"
                                        interval={0}
                                        angle={-20}
                                        textAnchor="end"
                                        height={55}
                                        tick={{ fill: "#64748b", fontSize: 11 }}
                                        axisLine={false}
                                        tickLine={false}
                                    />
                                    <YAxis
                                        tickFormatter={(value) => `₹${value}`}
                                        tick={{ fill: "#64748b", fontSize: 12 }}
                                        axisLine={false}
                                        tickLine={false}
                                    />
                                    <Tooltip
                                        formatter={(value) => [`₹${value} LPA`, "Average package"]}
                                    />
                                    <Bar
                                        dataKey="packageLPA"
                                        name="Average Package"
                                        fill="#06b6d4"
                                        radius={[7, 7, 0, 0]}
                                        maxBarSize={55}
                                    />
                                </BarChart>
                            </ResponsiveContainer>
                        ) : (
                            <EmptyChart />
                        )}
                    </ChartCard>
                </div>
            </div>

            {/* Offers table */}
            <section className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
                <div className="border-b border-slate-100 p-5">
                    <h3 className="font-bold text-slate-900">Offers per Student</h3>
                    <p className="mt-1 text-sm text-slate-500">
                        Verified offers received by each student
                    </p>
                </div>

                {studentOffers.length ? (
                    <div className="overflow-x-auto">
                        <table className="w-full min-w-[600px] text-left text-sm">
                            <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
                            <tr>
                                <th className="px-5 py-4 font-semibold">Student</th>
                                <th className="px-5 py-4 font-semibold">Branch</th>
                                <th className="px-5 py-4 text-right font-semibold">
                                    Verified Offers
                                </th>
                                <th className="px-5 py-4 font-semibold">Distribution</th>
                            </tr>
                            </thead>
                            <tbody className="divide-y divide-slate-100">
                            {studentOffers.map((student) => {
                                const count = Number(student.verifiedOffers || 0);
                                const maxOffers = Math.max(
                                    ...studentOffers.map((item) =>
                                        Number(item.verifiedOffers || 0)
                                    ),
                                    1
                                );

                                return (
                                    <tr
                                        key={student.studentId}
                                        className="transition hover:bg-slate-50"
                                    >
                                        <td className="px-5 py-4 font-semibold text-slate-800">
                                            {student.rollNumber || `Student #${student.studentId}`}
                                        </td>
                                        <td className="px-5 py-4">
                        <span className="rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700">
                          {student.branch || "N/A"}
                        </span>
                                        </td>
                                        <td className="px-5 py-4 text-right font-bold text-slate-900">
                                            {count}
                                        </td>
                                        <td className="px-5 py-4">
                                            <div className="h-2 w-full max-w-48 overflow-hidden rounded-full bg-slate-100">
                                                <div
                                                    className="h-full rounded-full bg-indigo-500"
                                                    style={{
                                                        width: `${(count / maxOffers) * 100}%`,
                                                    }}
                                                />
                                            </div>
                                        </td>
                                    </tr>
                                );
                            })}
                            </tbody>
                        </table>
                    </div>
                ) : (
                    <p className="p-6 text-sm text-slate-500">
                        No verified student offers available.
                    </p>
                )}
            </section>

            <p className="text-center text-xs text-slate-400">
                Analytics are calculated from verified offer records.
            </p>
        </main>
    );
}

function EmptyChart() {
    return (
        <div className="flex h-full items-center justify-center text-sm text-slate-400">
            No data available for this chart.
        </div>
    );
}
