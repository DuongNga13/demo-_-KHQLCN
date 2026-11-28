import { useState, useEffect, useCallback, useRef } from "react";
import type { CrudRecord } from "./useCrud";

export type ApiCrudRecord = CrudRecord & {
  _remoteId?: string | undefined;
};

export interface CrudApiAdapter<T extends ApiCrudRecord> {
  list: () => Promise<T[]>;
  create: (item: T) => Promise<T>;
  update: (remoteId: string, item: T) => Promise<T>;
  remove: (remoteId: string) => Promise<void>;
}

export function useApiCrud<T extends ApiCrudRecord>(
  storageKey: string,
  initialData: T[],
  api?: CrudApiAdapter<T>
) {
  const [items, setItems] = useState<T[]>(() => {
    if (typeof window === "undefined") return initialData;
    try {
      const saved = window.localStorage.getItem(storageKey);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (Array.isArray(parsed)) return parsed as T[];
      }
    } catch {
      // Fallback to initialData
    }
    return initialData;
  });

  const [isLoading, setIsLoading] = useState(false);
  const [isSynced, setIsSynced] = useState(false);
  const apiRef = useRef(api);
  apiRef.current = api;

  const itemsRef = useRef(items);
  itemsRef.current = items;

  useEffect(() => {
    if (typeof window === "undefined") return;
    try {
      window.localStorage.setItem(storageKey, JSON.stringify(items));
    } catch {
      // Ignore storage quota errors
    }
  }, [storageKey, items]);

  // Đồng bộ dữ liệu từ Spring Boot Backend khi mount
  useEffect(() => {
    const adapter = apiRef.current;
    if (!adapter) return;

    let cancelled = false;
    setIsLoading(true);
    adapter
      .list()
      .then((remoteItems) => {
        if (cancelled) return;
        setIsSynced(true);
        setItems(remoteItems);
      })
      .catch(() => {
        // Giữ nguyên dữ liệu cache/initialData nếu backend chưa sẵn sàng
      })
      .finally(() => {
        if (!cancelled) setIsLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [storageKey]);

  const addItem = useCallback((record: Omit<T, "stt"> & { stt?: string }) => {
    const current = itemsRef.current;
    const maxNum = current.reduce((acc, item) => {
      const n = Number.parseInt(item.stt, 10);
      return Number.isFinite(n) && n > acc ? n : acc;
    }, 0);
    const nextStt =
      record.stt && record.stt.trim()
        ? record.stt
        : String(maxNum + 1).padStart(2, "0");

    const created = { ...record, stt: nextStt } as T;
    setItems((prev) => [created, ...prev]);

    const adapter = apiRef.current;
    if (adapter) {
      adapter
        .create(created)
        .then((saved) => {
          setItems((prev) =>
            prev.map((it) =>
              it.stt === nextStt ? { ...saved, stt: nextStt } : it
            )
          );
        })
        .catch(() => {
          // Đã lưu cục bộ nếu API lỗi
        });
    }

    return created;
  }, []);

  const updateItem = useCallback((stt: string, patch: Partial<T>) => {
    const existing = itemsRef.current.find((it) => it.stt === stt);
    const merged = existing ? ({ ...existing, ...patch, stt } as T) : null;

    setItems((prev) =>
      prev.map((item) => (item.stt === stt ? { ...item, ...patch } : item))
    );

    const adapter = apiRef.current;
    if (adapter && merged) {
      if (merged._remoteId) {
        adapter.update(merged._remoteId, merged).catch(() => {
          // Giữ cập nhật cục bộ nếu API lỗi
        });
      } else {
        adapter
          .create(merged)
          .then((saved) => {
            setItems((prev) =>
              prev.map((it) => (it.stt === stt ? { ...saved, stt } : it))
            );
          })
          .catch(() => {});
      }
    }
  }, []);

  const deleteItem = useCallback((stt: string) => {
    const existing = itemsRef.current.find((it) => it.stt === stt);
    setItems((prev) => prev.filter((item) => item.stt !== stt));

    const adapter = apiRef.current;
    if (adapter && existing?._remoteId) {
      adapter.remove(existing._remoteId).catch(() => {
        // Ignore delete error
      });
    }
  }, []);

  return { items, addItem, updateItem, deleteItem, setItems, isLoading, isSynced };
}
