
"use client";

import { useEffect, useState, useCallback } from "react";
import { Bookmark, RotateCcw } from "lucide-react";
import DashboardShell from "@/components/layout/DashboardShell";
import EmptyState from "@/components/ui/EmptyState";
import ErrorState from "@/components/ui/ErrorState";
import { CardSkeleton } from "@/components/ui/Skeleton";
import DriveCard from "@/features/drives/DriveCard";
import { driveService } from "@/services/driveService";

export default function SavedDrivesPage() {
    const [drives, setDrives] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(false);

    const fetchSavedDrives = useCallback(async () => {
        setIsLoading(true);
        setError(false);

        try {
            const response = await driveService.getSavedDrives();
            const data = response.data;

            const savedItems = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : Array.isArray(data?.data)
                        ? data.data
                        : Array.isArray(data?.savedDrives)
                            ? data.savedDrives
                            : Array.isArray(data?.items)
                                ? data.items
                                : [];

            const normalizedDrives = savedItems
                .map((item) => {
                    const drive =
                        item.drive ||
                        item.placementDrive ||
                        item;

                    return {
                        ...drive,

                        // Use the actual placement drive ID.
                        id: item.driveId ?? drive.id,

                        companyName:
                            item.companyName ??
                            drive.companyName ??
                            drive.company?.name ??
                            "Company",

                        role: item.role ?? drive.role ?? "Position",

                        driveDescription:
                            item.description ??
                            drive.driveDescription ??
                            drive.description ??
                            "",

                        deadline:
                            item.deadline ??
                            drive.deadline ??
                            null,

                        isSaved: true,
                    };
                })
                .filter((drive) => drive.id != null);

            setDrives(normalizedDrives);
        } catch (err) {
            console.error(
                "Failed to load saved drives:",
                err.response?.data || err.message
            );

            setError(true);
        } finally {
            setIsLoading(false);
        }
    }, []);

    useEffect(() => {
        fetchSavedDrives();
    }, [fetchSavedDrives]);

    const handleSavedChange = (driveId, isSaved) => {
        if (!isSaved) {
            setDrives((previous) =>
                previous.filter(
                    (drive) => String(drive.id) !== String(driveId)
                )
            );
        }
    };

    return (
        <DashboardShell title="Saved Drives">
            <div className="mb-6 flex items-center justify-between gap-4">
                <div>
                    <h2 className="text-xl font-semibold">
                        Your bookmarked opportunities
                    </h2>

                    <p className="mt-1 text-sm text-[var(--muted)]">
                        {isLoading
                            ? "Loading saved drives..."
                            : `${drives.length} saved drive${drives.length === 1 ? "" : "s"}`}
                    </p>
                </div>

                <button
                    type="button"
                    onClick={fetchSavedDrives}
                    disabled={isLoading}
                    className="flex items-center gap-2 rounded-xl border border-[var(--border)] px-3 py-2 text-sm transition-colors hover:border-[var(--primary)] disabled:opacity-50"
                >
                    <RotateCcw size={15} />
                    Refresh
                </button>
            </div>

            {isLoading && (
                <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
                    {Array.from({ length: 3 }).map((_, index) => (
                        <CardSkeleton key={index} />
                    ))}
                </div>
            )}

            {!isLoading && error && (
                <ErrorState onRetry={fetchSavedDrives} />
            )}

            {!isLoading && !error && drives.length === 0 && (
                <EmptyState
                    icon={Bookmark}
                    title="No saved drives yet"
                    description="Save interesting placement opportunities to find them here later."
                />
            )}

            {!isLoading && !error && drives.length > 0 && (
                <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
                    {drives.map((drive, index) => (
                        <DriveCard
                            key={drive.id}
                            drive={drive}
                            delay={index * 0.04}
                            onSavedChange={handleSavedChange}
                        />
                    ))}
                </div>
            )}
        </DashboardShell>
    );
}
