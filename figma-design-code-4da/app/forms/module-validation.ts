/**
 * Tiện ích kiểm tra dữ liệu phía client cho các biểu mẫu phân hệ.
 * Trả về thông báo lỗi tiếng Việt (theo từ điển i18n) hoặc null nếu hợp lệ.
 */

export function toNumber(value: unknown): number | null {
  if (value === undefined || value === null || value === "") return null;
  const num = typeof value === "number" ? value : Number(String(value).replace(",", "."));
  return Number.isFinite(num) ? num : null;
}

/** Hỗ trợ cả dd/mm/yyyy, d/m/yyyy và yyyy-mm-dd. */
export function parseDateValue(value: unknown): Date | null {
  if (value === undefined || value === null) return null;
  const raw = String(value).trim();
  if (!raw) return null;

  const iso = raw.match(/^(\d{4})-(\d{1,2})-(\d{1,2})$/);
  if (iso) {
    const [, y, m, d] = iso;
    const date = new Date(Number(y), Number(m) - 1, Number(d));
    return Number.isNaN(date.getTime()) ? null : date;
  }

  const dmy = raw.match(/^(\d{1,2})[/.-](\d{1,2})[/.-](\d{4})$/);
  if (dmy) {
    const [, d, m, y] = dmy;
    const date = new Date(Number(y), Number(m) - 1, Number(d));
    return Number.isNaN(date.getTime()) ? null : date;
  }

  return null;
}

export function validateNonNegative(
  value: unknown,
  message: string,
): string | null {
  const num = toNumber(value);
  if (num === null) return null;
  return num < 0 ? message : null;
}

export function validateProgress(
  value: unknown,
  message: string,
): string | null {
  const num = toNumber(value);
  if (num === null) return null;
  return num < 0 || num > 100 ? message : null;
}

export function validateDateOrder(
  start: unknown,
  end: unknown,
  message: string,
): string | null {
  const startDate = parseDateValue(start);
  const endDate = parseDateValue(end);
  if (!startDate || !endDate) return null;
  return endDate.getTime() < startDate.getTime() ? message : null;
}

export function validateUniqueCode<T extends { id?: string; stt: string }>(
  value: unknown,
  items: T[],
  field: string,
  editingId: string | null | undefined,
  message: string,
): string | null {
  const code = String(value ?? "").trim().toLowerCase();
  if (!code) return null;
  const duplicate = items.some((item) => {
    const record = item as unknown as Record<string, unknown>;
    if (
      editingId &&
      (item.id === editingId ||
        item.stt === editingId ||
        String(record[field] ?? "").trim().toLowerCase() === editingId.trim().toLowerCase())
    ) {
      return false;
    }
    return String(record[field] ?? "").trim().toLowerCase() === code;
  });
  return duplicate ? message : null;
}

export function validateEmail(value: unknown, message: string): string | null {
  const email = String(value ?? "").trim();
  if (!email) return null;
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) ? null : message;
}

export function validatePhone(value: unknown, message: string): string | null {
  const phone = String(value ?? "").trim();
  if (!phone) return null;
  return /^[0-9+\-\s]{9,16}$/.test(phone) ? null : message;
}

export function validateUrl(value: unknown, message: string): string | null {
  const raw = String(value ?? "").trim();
  if (!raw) return null;
  return /^https?:\/\/.+/i.test(raw) || /^10\.\d{4,9}\/.+/i.test(raw) ? null : message;
}
