"use client";

import { useCallback, useEffect, useState } from "react";
import { CalendarDays } from "lucide-react";
import DashboardShell from "@/components/layout/DashboardShell";
import EmptyState from "@/components/ui/EmptyState";
import ErrorState from "@/components/ui/ErrorState";
import { Skeleton } from "@/components/ui/Skeleton";
import { useAuth } from "@/context/AuthContext";
import { useProfile } from "@/hooks/useProfile";
import { interviewService } from "@/services/interviewService";
import InterviewCard from "@/features/interviews/InterviewCard";

export default function InterviewsPage() {
    const { user } = useAuth();
    const { profile } = useProfile();

    const studentId =
        profile?.id || profile?.studentId || user?.studentId;

    const [interviews, setInterviews] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    const fetchInterviews = useCallback(async () => {
        if (!studentId) return;

        setIsLoading(true);
        setError(null);

        try {
            const { data } = await interviewService.getByStudent(studentId);
            setInterviews(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message || "Could not load interviews");
        } finally {
            setIsLoading(false);
        }
    }, [studentId]);

    useEffect(() => {
        fetchInterviews();
    }, [fetchInterviews]);

    return (
        <DashboardShell title="My Interviews">
            {isLoading && (
                <div className="space-y-4">
                    <Skeleton className="h-40 w-full rounded-2xl" />
                    <Skeleton className="h-40 w-full rounded-2xl" />
                </div>
            )}

            {!isLoading && error && (
                <ErrorState onRetry={fetchInterviews} />
            )}

            {!isLoading && !error && interviews.length === 0 && (
                <EmptyState
                    icon={CalendarDays}
                    title="No interviews scheduled"
                    description="Your scheduled interviews will appear here."
                />
            )}

            {!isLoading && !error && interviews.length > 0 && (
                <div className="grid gap-4 md:grid-cols-2">
                    {interviews.map((interview) => (
                        <InterviewCard
                            key={interview.id}
                            interview={interview}
                        />
                    ))}
                </div>
            )}
        </DashboardShell>
    );
}