
"use client";

import { useState } from "react";
import { Briefcase, Filter, RotateCcw } from "lucide-react";
import DashboardShell from "@/components/layout/DashboardShell";
import SearchInput from "@/components/ui/SearchInput";
import Pagination from "@/components/ui/Pagination";
import { CardSkeleton } from "@/components/ui/Skeleton";
import EmptyState from "@/components/ui/EmptyState";
import ErrorState from "@/components/ui/ErrorState";
import DriveCard from "@/features/drives/DriveCard";
import { useDrives } from "@/hooks/useDrives";

const initialFilters = {
  role: "",
  location: "",
  packageText: "",
  deadlineBefore: "",
  deadlineAfter: "",
  graduationYear: "",
  branch: "",
};

const branches = [
  "AIML", "CSE", "AIDS", "CSBS", "IT",
  "ECE", "EEE", "CIVIL", "MECH",
];

export default function DrivesPage() {
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(1);
  const [filters, setFilters] = useState(initialFilters);

  const { drives, totalPages, isLoading, error, refetch } = useDrives({
    page,
    search,
    ...filters,
  });

  function updateFilter(key, value) {
    setFilters((current) => ({ ...current, [key]: value }));
    setPage(1);
  }

  function clearFilters() {
    setSearch("");
    setFilters(initialFilters);
    setPage(1);
  }

  const hasFilters =
      search ||
      Object.values(filters).some((value) => value !== "");

  return (
      <DashboardShell title="Placement Drives">
        <div className="mb-6 space-y-5">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h2 className="text-xl font-semibold">Find your next opportunity</h2>
              <p className="mt-1 text-sm text-[var(--muted)]">
                {isLoading
                    ? "Loading drives..."
                    : `${drives.length} drive${drives.length === 1 ? "" : "s"} on this page`}
              </p>
            </div>

            <SearchInput
                value={search}
                onChange={(value) => {
                  setSearch(value);
                  setPage(1);
                }}
                placeholder="Search by company..."
            />
          </div>

          <div className="rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-4 sm:p-5">
            <div className="mb-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-2 font-semibold">
                <Filter size={18} />
                Search filters
              </div>

              {hasFilters && (
                  <button
                      type="button"
                      onClick={clearFilters}
                      className="flex items-center gap-2 text-sm text-[var(--muted)] hover:text-[var(--foreground)]"
                  >
                    <RotateCcw size={14} />
                    Clear all
                  </button>
              )}
            </div>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
              <FilterField label="Job role">
                <input
                    value={filters.role}
                    onChange={(e) => updateFilter("role", e.target.value)}
                    placeholder="e.g. Software Engineer"
                    className="filter-input"
                />
              </FilterField>

              <FilterField label="Location">
                <input
                    value={filters.location}
                    onChange={(e) => updateFilter("location", e.target.value)}
                    placeholder="e.g. Hyderabad"
                    className="filter-input"
                />
              </FilterField>

              <FilterField label="Package">
                <input
                    value={filters.packageText}
                    onChange={(e) => updateFilter("packageText", e.target.value)}
                    placeholder="e.g. 8 LPA"
                    className="filter-input"
                />
              </FilterField>

              <FilterField label="Eligible branch">
                <select
                    value={filters.branch}
                    onChange={(e) => updateFilter("branch", e.target.value)}
                    className="filter-input"
                >
                  <option value="">All branches</option>
                  {branches.map((branch) => (
                      <option key={branch} value={branch}>{branch}</option>
                  ))}
                </select>
              </FilterField>

              <FilterField label="Graduation year">
                <select
                    value={filters.graduationYear}
                    onChange={(e) => updateFilter("graduationYear", e.target.value)}
                    className="filter-input"
                >
                  <option value="">All years</option>
                  {[2026, 2027, 2028, 2029, 2030].map((year) => (
                      <option key={year} value={year}>{year}</option>
                  ))}
                </select>
              </FilterField>

              <FilterField label="Deadline before">
                <input
                    type="date"
                    value={filters.deadlineBefore}
                    onChange={(e) => updateFilter("deadlineBefore", e.target.value)}
                    className="filter-input"
                />
              </FilterField>

              <FilterField label="Deadline after">
                <input
                    type="date"
                    value={filters.deadlineAfter}
                    onChange={(e) => updateFilter("deadlineAfter", e.target.value)}
                    className="filter-input"
                />
              </FilterField>
            </div>

            <p className="mt-3 text-xs text-[var(--muted)]">
              Filters apply automatically. Combine multiple filters to narrow your search.
            </p>
          </div>
        </div>

        {isLoading && (
            <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
              {Array.from({ length: 6 }).map((_, i) => (
                  <CardSkeleton key={i} />
              ))}
            </div>
        )}

        {!isLoading && error && <ErrorState onRetry={refetch} />}

        {!isLoading && !error && drives.length === 0 && (
            <EmptyState
                icon={Briefcase}
                title="No drives found"
                description="Try changing your search filters."
            />
        )}

        {!isLoading && !error && drives.length > 0 && (
            <>
              <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
                {drives.map((drive, index) => (
                    <DriveCard key={drive.id} drive={drive} delay={index * 0.04} />
                ))}
              </div>

              <div className="mt-8">
                <Pagination
                    page={page}
                    totalPages={totalPages}
                    onChange={setPage}
                />
              </div>
            </>
        )}

        <style jsx>{`
        .filter-input {
          width: 100%;
          min-height: 42px;
          padding: 9px 12px;
          border: 1px solid var(--border);
          border-radius: 10px;
          background: var(--background);
          color: var(--foreground);
          outline: none;
        }

        .filter-input:focus {
          border-color: var(--primary);
          box-shadow: 0 0 0 2px color-mix(in srgb, var(--primary) 15%, transparent);
        }
      `}</style>
      </DashboardShell>
  );
}

function FilterField({ label, children }) {
  return (
      <label className="block space-y-1.5">
        <span className="text-sm font-medium">{label}</span>
        {children}
      </label>
  );
}
