import * as XLSX from "xlsx";
import { describe, expect, it } from "vitest";
import { SIDEBAR_NAV_DEFINITIONS } from "@/config/navigation";
import {
  validateDateOrder,
  validateEmail,
  validateNonNegative,
  validatePhone,
  validateProgress,
  validateUniqueCode,
  validateUrl,
} from "@/forms/module-validation";
import { FACULTY_INFO_GUARD_TEST } from "./helpers/srs-guard-helpers";

describe("VJU SRS Compliance, Validation & Real Excel (.xlsx) Export", () => {
  it("enforces SRS sidebar visibility per role (no certificate tab, accounts only Admin)", () => {
    const adminIds = SIDEBAR_NAV_DEFINITIONS.filter((i) => i.roles.includes("admin")).map(
      (i) => i.id,
    );
    const teacherIds = SIDEBAR_NAV_DEFINITIONS.filter((i) => i.roles.includes("teacher")).map(
      (i) => i.id,
    );
    const studentIds = SIDEBAR_NAV_DEFINITIONS.filter((i) => i.roles.includes("student")).map(
      (i) => i.id,
    );

    expect(adminIds).toContain("accounts");
    expect(teacherIds).not.toContain("accounts");
    expect(studentIds).not.toContain("accounts");
    expect(studentIds).not.toContain("phd");
    expect(studentIds).not.toContain("lecturer-info");
    expect(studentIds).toContain("publications");
    expect(studentIds).toContain("master-guide");
    expect(studentIds).toContain("bachelor-guide");
    expect(studentIds).toContain("conference");
    expect([...adminIds, ...teacherIds, ...studentIds]).not.toContain("certificate");
  });

  it("validates Vietnamese form rules (BR-05, BR-06, BR-07, BR-08, email/phone/url)", () => {
    expect(validateNonNegative(-1, "Không âm")).toBe("Không âm");
    expect(validateNonNegative(0, "Không âm")).toBeNull();
    expect(validateProgress(101, "0-100")).toBe("0-100");
    expect(validateProgress(75, "0-100")).toBeNull();
    expect(validateDateOrder("20/12/2025", "10/12/2025", "Sai ngày")).toBe("Sai ngày");
    expect(validateDateOrder("10/12/2025", "20/12/2025", "Sai ngày")).toBeNull();
    expect(validateEmail("bad-email", "Sai email")).toBe("Sai email");
    expect(validateEmail("huong.tt@vju.edu.vn", "Sai email")).toBeNull();
    expect(validatePhone("123", "Sai SĐT")).toBe("Sai SĐT");
    expect(validatePhone("0912345678", "Sai SĐT")).toBeNull();
    expect(validateUrl("ftp://bad", "Sai URL")).toBe("Sai URL");
    expect(validateUrl("10.1000/xyz123", "Sai URL")).toBeNull();
    expect(
      validateUniqueCode("VJU-01", [{ id: "1", stt: "01", code: "vju-01" }], "code", null, "Trùng"),
    ).toBe("Trùng");
    expect(
      validateUniqueCode("VJU-01", [{ id: "1", stt: "01", code: "vju-01" }], "code", "1", "Trùng"),
    ).toBeNull();
  });

  it("restricts lecturer-info row editability to Admin or own lecturer profile", () => {
    expect(FACULTY_INFO_GUARD_TEST.adminCanEditOther()).toBe(true);
    expect(FACULTY_INFO_GUARD_TEST.teacherCanEditOwn()).toBe(true);
    expect(FACULTY_INFO_GUARD_TEST.teacherCannotEditOther()).toBe(false);
  });

  it("builds valid binary .xlsx workbook preserving UTF-8 Vietnamese diacritics", () => {
    const headers = ["Số thứ tự", "Tên đề tài", "Chủ nhiệm"];
    const rows = [["01", "Vật liệu xanh cho đô thị bền vững", "PGS. TS. Trần Thu Hương"]];
    const ws = XLSX.utils.aoa_to_sheet([headers, ...rows]);
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, "DuLieu");
    const buf = XLSX.write(wb, { bookType: "xlsx", type: "array" }) as ArrayBuffer;
    const parsed = XLSX.read(buf, { type: "array" });
    const firstSheet = parsed.Sheets["DuLieu"];
    expect(firstSheet).toBeDefined();
    const matrix = XLSX.utils.sheet_to_json<string[]>(firstSheet!, { header: 1 });
    expect(matrix[0]).toEqual(headers);
    expect(matrix[1]).toEqual(rows[0]);
  });
});
