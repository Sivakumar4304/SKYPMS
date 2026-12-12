"use client";

import { CalendarDays, Video, MapPin, Clock } from "lucide-react";

export default function InterviewCard({ interview }) {
    const {
        companyName,
        role,
        date,
        meetingLink,
        mode,
        status,
    } = interview;

    const formattedDate = new Date(date).toLocaleString("en-IN", {
        dateStyle: "medium",
        timeStyle: "short",
    });

    return (
        <div className="rounded-2xl border border-[var(--border)] bg-[var(--surface)] p-5 shadow-sm">
            <div className="mb-4 flex items-start justify-between gap-4">
                <div>
                    <h3 className="text-lg font-semibold">{companyName}</h3>
                    <p className="text-sm text-[var(--muted)]">{role}</p>
                </div>

                <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium dark:bg-white/10">
          {status}
        </span>
            </div>

            <div className="space-y-3 text-sm">
                <div className="flex items-center gap-3">
                    <CalendarDays className="h-4 w-4 text-[var(--muted)]" />
                    <span>{formattedDate}</span>
                </div>

                <div className="flex items-center gap-3">
                    {mode === "ONLINE" ? (
                        <Video className="h-4 w-4 text-[var(--muted)]" />
                    ) : (
                        <MapPin className="h-4 w-4 text-[var(--muted)]" />
                    )}
                    <span>{mode}</span>
                </div>

                {mode === "ONLINE" && meetingLink && status !== "CANCELLED" && (
                    <a
                        href={meetingLink}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="inline-flex items-center gap-2 text-sm font-medium text-[var(--primary)] hover:underline"
                    >
                        <Video className="h-4 w-4" />
                        Join Interview
                    </a>
                )}
            </div>
        </div>
    );
}