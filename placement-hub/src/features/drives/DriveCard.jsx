"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { motion } from "framer-motion";
import {
  Building2,
  MapPin,
  Wallet,
  CalendarClock,
  Bookmark,
} from "lucide-react";
import Card from "@/components/ui/Card";
import Badge from "@/components/ui/Badge";
import { format, isPast } from "date-fns";
import { driveService } from "@/services/driveService";

export default function DriveCard({
                                    drive,
                                    delay = 0,
                                    onSavedChange,
                                  }) {
  const deadline = drive.deadline ? new Date(drive.deadline) : null;
  const expired = deadline && isPast(deadline);

  const [isSaved, setIsSaved] = useState(Boolean(drive.isSaved));
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState("");

  useEffect(() => {
    let active = true;

    driveService
        .isDriveSaved(drive.id)
        .then((response) => {
          if (active) {
            setIsSaved(response.data === true);
          }
        })
        .catch((error) => {
          console.error("Failed to check saved drive:", error);
        });

    return () => {
      active = false;
    };
  }, [drive.id]);

  async function toggleSaved() {
    if (saving) return;

    const previousState = isSaved;
    const nextState = !previousState;

    setSaving(true);
    setSaveError("");
    setIsSaved(nextState);

    try {
      if (nextState) {
        await driveService.saveDrive(drive.id);
      } else {
        await driveService.removeSavedDrive(drive.id);
      }

      onSavedChange?.(drive.id, nextState);
    } catch (error) {
      if (error.response?.status === 409 && nextState) {
        try {
          const response = await driveService.isDriveSaved(drive.id);

          if (response.data === true) {
            setIsSaved(true);
            onSavedChange?.(drive.id, true);
            return;
          }
        } catch (checkError) {
          console.error("Failed to verify saved drive:", checkError);
        }
      }

      setIsSaved(previousState);
      setSaveError(
          error.response?.data?.message || "Could not update saved drive."
      );
    } finally {
      setSaving(false);
    }
  }

  return (
      <motion.div
          initial={{ opacity: 0, y: 12 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay, duration: 0.3 }}
      >
        <Card hover className="flex h-full flex-col">
          <div className="flex items-start gap-3">
            <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-blue-50 to-purple-50 text-[var(--primary)] dark:from-blue-500/10 dark:to-purple-500/10">
              <Building2 className="h-5 w-5" />
            </div>

            <div className="min-w-0 flex-1">
              <h3 className="truncate font-semibold text-[var(--foreground)]">
                {drive.companyName || drive.company?.name || "Company"}
              </h3>

              <p className="truncate text-sm text-[var(--muted)]">
                {drive.role || "Position"}
              </p>
            </div>

            <button
                type="button"
                onClick={toggleSaved}
                disabled={saving}
                aria-pressed={isSaved}
                aria-label={isSaved ? "Remove saved drive" : "Save drive"}
                title={isSaved ? "Remove from saved drives" : "Save drive"}
                className={`inline-flex shrink-0 items-center gap-1.5 rounded-lg border px-3 py-2 text-xs font-medium transition-all duration-200 disabled:cursor-wait disabled:opacity-60 ${
                    isSaved
                        ? "border-[var(--primary)] bg-[var(--primary)] text-white shadow-sm"
                        : "border-[var(--border)] text-[var(--foreground)] hover:border-[var(--primary)] hover:text-[var(--primary)]"
                }`}
            >
              <Bookmark
                  size={15}
                  fill={isSaved ? "currentColor" : "none"}
              />

              {saving
                  ? "Updating..."
                  : isSaved
                      ? "Saved"
                      : "Save"}
            </button>
          </div>

          {drive.alreadyApplied && (
              <div className="mt-2">
                <Badge tone="success">Applied</Badge>
              </div>
          )}

          <div className="mt-4 flex flex-wrap gap-2">
            {(drive.requiredSkills
                    ? drive.requiredSkills
                        .split(",")
                        .map((skill) => skill.trim())
                        .filter(Boolean)
                    : []
            )
                .slice(0, 3)
                .map((skill) => (
                    <Badge key={skill}>{skill}</Badge>
                ))}
          </div>

          <div className="mt-5 grid grid-cols-2 gap-3 text-sm text-[var(--muted)]">
            <div className="flex items-center gap-1.5">
              <Wallet className="h-3.5 w-3.5" />
              {drive.jobPackage || "—"}
            </div>

            <div className="flex items-center gap-1.5">
              <MapPin className="h-3.5 w-3.5" />
              {drive.jobLocation || "—"}
            </div>

            <div className="col-span-2 flex items-center gap-1.5">
              <CalendarClock className="h-3.5 w-3.5" />

              {deadline ? (
                  <span className={expired ? "text-[var(--danger)]" : ""}>
                {expired ? "Closed" : "Apply by"}{" "}
                    {format(deadline, "MMM d, yyyy")}
              </span>
              ) : (
                  "No deadline set"
              )}
            </div>
          </div>

          {saveError && (
              <p role="alert" className="mt-3 text-xs text-[var(--danger)]">
                {saveError}
              </p>
          )}

          <Link href={`/drives/${drive.id}`} className="mt-5">
          <span className="inline-flex w-full items-center justify-center rounded-xl border border-[var(--primary)] py-2 text-sm font-medium text-[var(--primary)] transition-colors hover:bg-blue-50 dark:hover:bg-blue-500/10">
            View details
          </span>
          </Link>
        </Card>
      </motion.div>
  );
}