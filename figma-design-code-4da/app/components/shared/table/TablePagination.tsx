import type { Dispatch, SetStateAction } from "react";
import type { TranslationDictionary } from "@/i18n/translations";

interface TablePaginationProps {
  pageSize: number;
  totalItems: number;
  totalPages: number;
  safePage: number;
  setPage: Dispatch<SetStateAction<number>>;
  setPageSize: Dispatch<SetStateAction<number>>;
  t: TranslationDictionary;
}

export function TablePagination({
  pageSize,
  totalItems,
  totalPages,
  safePage,
  setPage,
  setPageSize,
  t,
}: TablePaginationProps) {
  const start = totalItems === 0 ? 0 : (safePage - 1) * pageSize + 1;
  const end = Math.min(totalItems, safePage * pageSize);

  return (
    <div className="table-bottom-bar">
      <span className="pagination-summary">
        {t.crud.showingRange} {start}–{end} / {totalItems} {t.recordsCount}
      </span>
      <div className="pagination-group">
        <select
          className="page-per-select"
          value={pageSize}
          onChange={(e) => {
            setPageSize(Number(e.target.value));
            setPage(1);
          }}
        >
          <option value={6}>6 {t.itemsPerPage}</option>
          <option value={10}>10 {t.itemsPerPage}</option>
          <option value={20}>20 {t.itemsPerPage}</option>
        </select>
        <button
          type="button"
          className="page-btn"
          disabled={safePage <= 1}
          onClick={() => setPage((p) => Math.max(1, p - 1))}
        >
          &lt;
        </button>
        {Array.from({ length: totalPages }, (_, idx) => idx + 1).map((pNum) => (
          <button
            key={pNum}
            type="button"
            className={`page-btn ${safePage === pNum ? "page-btn--active" : ""}`}
            onClick={() => setPage(pNum)}
          >
            {pNum}
          </button>
        ))}
        <button
          type="button"
          className="page-btn"
          disabled={safePage >= totalPages}
          onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
        >
          &gt;
        </button>
      </div>
    </div>
  );
}
