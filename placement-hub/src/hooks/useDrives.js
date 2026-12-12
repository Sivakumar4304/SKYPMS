
"use client";

import { useCallback, useEffect, useState } from "react";
import { driveService } from "@/services/driveService";

export function useDrives({
                            page = 1,
                            search = "",
                            role = "",
                            location = "",
                            packageText = "",
                            deadlineBefore = "",
                            deadlineAfter = "",
                            graduationYear = "",
                            branch = "",
                          } = {}) {
  const [drives, setDrives] = useState([]);
  const [totalPages, setTotalPages] = useState(1);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchDrives = useCallback(async () => {
    setIsLoading(true);
    setError(null);

    try {
      const params = {
        page: page - 1,
        size: 9,
        company: search.trim() || undefined,
        role: role.trim() || undefined,
        location: location.trim() || undefined,
        package: packageText.trim() || undefined,
        deadlineBefore: deadlineBefore || undefined,
        deadlineAfter: deadlineAfter || undefined,
        graduationYear: graduationYear || undefined,
        branch: branch || undefined,
      };

      const { data } = await driveService.list(params);
      const list = Array.isArray(data)
          ? data
          : data.content || data.items || [];

      setDrives(list);
      setTotalPages(data.totalPages || 1);
    } catch (err) {
      setError(err.message || "Could not load placement drives");
    } finally {
      setIsLoading(false);
    }
  }, [
    page, search, role, location, packageText,
    deadlineBefore, deadlineAfter, graduationYear, branch,
  ]);

  useEffect(() => {
    fetchDrives();
  }, [fetchDrives]);

  return { drives, totalPages, isLoading, error, refetch: fetchDrives };
}
