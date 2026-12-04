import { useState } from "react";
import { TableList } from "@/components/shared/table/TableList";
import type { CrudModalConfig } from "@/forms/module-schema.types";
import {
  validateEmail,
  validatePhone,
  validateUniqueCode,
} from "@/forms/module-validation";
import { useAccountsModule } from "@/hooks/useModuleCrud";
import { trData, type Language, type TranslationDictionary } from "@/i18n/translations";
import { errorMessage } from "@/lib/errors";
import type { AccountRecord, ModulePermission, User } from "@/types";

interface AccountsModuleViewProps {
  user: User;
  lang: Language;
  t: TranslationDictionary;
  permission: ModulePermission;
  onOpenModal: (modal: CrudModalConfig) => void;
  onEditSelfProfile: () => void;
  onOpenPermMatrix: (acc: AccountRecord) => void;
  onRequestDelete: (label: string, onConfirm: () => Promise<void>) => void;
  onToast: (msg: string) => void;
}

export function AccountsModuleView({
  user,
  lang,
  t,
  permission,
  onOpenModal,
  onEditSelfProfile,
  onOpenPermMatrix,
  onRequestDelete,
  onToast,
}: AccountsModuleViewProps) {
  const accountsCrud = useAccountsModule();
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("all");
  const [selected, setSelected] = useState<AccountRecord | null>(null);

  const totalAccounts = accountsCrud.items.length;
  const activeAccounts = accountsCrud.items.filter((a) => a.status === "active").length;
  const lockedAccounts = accountsCrud.items.filter((a) => a.status === "locked").length;

  const isSelf = (acc: AccountRecord) =>
    Boolean(
      (user.id && acc.id === user.id) ||
        (user.email && acc.email.toLowerCase() === user.email.toLowerCase()) ||
        (user.code && acc.code.toLowerCase() === user.code.toLowerCase()),
    );
  const isAdmin = user.role === "admin";

  const accountFields = [
    { name: "fullName", label: t.accounts.colFullName, tab: "t1", required: true },
    { name: "code", label: t.accounts.colCode, tab: "t1", required: true, placeholder: "GV-005" },
    { name: "email", label: t.accounts.colEmail, tab: "t1", required: true, placeholder: "user@vju.edu.vn" },
    { name: "phone", label: t.accounts.colPhone, tab: "t1", placeholder: "0912345678" },
    { name: "unit", label: t.accounts.colUnit, tab: "t1", required: true },
    {
      name: "role",
      label: t.accounts.colRole,
      tab: "t2",
      type: "select" as const,
      options: [
        { value: "Quản trị viên", label: trData("Quản trị viên", lang) },
        { value: "Giảng viên", label: trData("Giảng viên", lang) },
        { value: "Sinh viên", label: trData("Sinh viên", lang) },
      ],
    },
    {
      name: "status",
      label: t.accounts.colStatus,
      tab: "t3",
      type: "select" as const,
      options: [
        { value: "active", label: t.statuses.active },
        { value: "locked", label: t.statuses.locked },
      ],
    },
  ];

  const validateAccount = (vals: Record<string, unknown>, editingId: string | null) =>
    validateEmail(vals.email, t.validation.invalidEmail) ||
    validatePhone(vals.phone, t.validation.invalidPhone) ||
    validateUniqueCode(vals.code, accountsCrud.items, "code", editingId, t.validation.duplicateCode) ||
    validateUniqueCode(vals.email, accountsCrud.items, "email", editingId, t.validation.duplicateEmail);

  return (
    <TableList<AccountRecord>
      breadcrumbLabel={t.nav.accounts}
      title={t.accounts.listTitle}
      data={accountsCrud.items}
      searchQuery={search}
      onSearchChange={setSearch}
      searchPlaceholder={t.accounts.searchPlaceholder}
      searchPredicate={(acc, q) =>
        (acc.fullName || "").toLowerCase().includes(q) ||
        acc.unit.toLowerCase().includes(q) ||
        trData(acc.unit, lang).toLowerCase().includes(q) ||
        acc.code.toLowerCase().includes(q) ||
        acc.email.toLowerCase().includes(q)
      }
      filter={{
        value: statusFilter,
        onChange: setStatusFilter,
        options: [
          { value: "all", label: `${t.accounts.colStatus}: ${t.crud.all}` },
          { value: "active", label: t.statuses.active },
          { value: "locked", label: t.statuses.locked },
        ],
        predicate: (acc, f) => acc.status === f,
      }}
      canCreate={isAdmin && permission.create}
      canEdit={() => isAdmin && permission.edit}
      canDelete={(acc) => isAdmin && permission.delete && !isSelf(acc)}
      extraRowActions={
        isAdmin
          ? (acc) => {
              const self = isSelf(acc);
              const nextStatus = acc.status === "active" ? "locked" : "active";
              return (
                <>
                  <button
                    type="button"
                    className={`table-action-icon ${
                      acc.status === "active" ? "vju-text-danger" : "vju-text-success"
                    }`}
                    title={
                      self
                        ? t.permissions.cannotLockSelf
                        : acc.status === "active"
                          ? t.permissions.lockBtn
                          : t.permissions.unlockBtn
                    }
                    onClick={() => {
                      if (self) {
                        onToast(t.permissions.cannotLockSelf);
                        return;
                      }
                      void accountsCrud
                        .setStatus(acc.id || acc.stt, nextStatus)
                        .then((res) => {
                          setSelected(res.item);
                          onToast(t.permissions.statusSavedSuccess);
                        })
                        .catch((err) => onToast(errorMessage(err)));
                    }}
                  >
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                      <rect x="3" y="11" width="18" height="11" rx="2" />
                      <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                    </svg>
                  </button>
                  <button
                    type="button"
                    className="table-action-icon vju-text-wine"
                    title={t.permissions.managePermBtn}
                    onClick={() => onOpenPermMatrix(acc)}
                  >
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                    </svg>
                  </button>
                </>
              );
            }
          : undefined
      }
      selectedItem={selected}
      onSelectItem={setSelected}
      topSlot={
        <div className="overview-kpi-grid-3">
          <div className="kpi-stat-card">
            <div className="kpi-stat-label">{t.accounts.totalLabel}</div>
            <div className="kpi-stat-number">{totalAccounts}</div>
            <span className="kpi-stat-sub">{t.accounts.totalSub}</span>
          </div>
          <div className="kpi-stat-card">
            <div className="kpi-stat-label">{t.accounts.activeLabel}</div>
            <div className="kpi-stat-number vju-text-success">{activeAccounts}</div>
            <span className="kpi-stat-sub">{t.accounts.activeSub}</span>
          </div>
          <div className="kpi-stat-card">
            <div className="kpi-stat-label">{t.accounts.lockedLabel}</div>
            <div className="kpi-stat-number vju-text-danger">{lockedAccounts}</div>
            <span className="kpi-stat-sub">{t.accounts.lockedSub}</span>
          </div>
        </div>
      }
      columns={[
        { key: "stt", header: t.crud.stt, className: "table-col-stt", render: (acc) => acc.stt, csvValue: (acc) => acc.stt },
        {
          key: "fullName",
          header: t.accounts.colFullName,
          render: (acc, sel) => <strong className={sel ? "vju-text-crimson" : undefined}>{trData(acc.fullName, lang) || acc.code}</strong>,
          csvValue: (acc) => trData(acc.fullName, lang) || acc.code,
        },
        { key: "code", header: t.accounts.colCode, render: (acc) => acc.code, csvValue: (acc) => acc.code },
        { key: "email", header: t.accounts.colEmail, render: (acc) => acc.email, csvValue: (acc) => acc.email },
        { key: "unit", header: t.accounts.colUnit, render: (acc) => trData(acc.unit, lang) || "—", csvValue: (acc) => trData(acc.unit, lang) },
        { key: "role", header: t.accounts.colRole, render: (acc) => trData(acc.role, lang), csvValue: (acc) => trData(acc.role, lang) },
        {
          key: "status",
          header: t.accounts.colStatus,
          render: (acc) => (
            <span className={`badge-tag-status ${acc.status === "active" ? "badge-tag-status--success" : "badge-tag-status--danger"}`}>
              {acc.status === "active" ? t.statuses.active : t.statuses.locked}
            </span>
          ),
          csvValue: (acc) => (acc.status === "active" ? t.statuses.active : t.statuses.locked),
        },
      ]}
      detailTitle={(acc) => `${trData(acc.fullName, lang) || acc.code} - ${acc.email}`}
      detailFields={[
        { label: t.accounts.colFullName, value: (acc) => trData(acc.fullName, lang) || "—" },
        { label: t.accounts.colCode, value: (acc) => acc.code },
        { label: t.accounts.colEmail, value: (acc) => acc.email },
        { label: t.accounts.colPhone, value: (acc) => acc.phone || "—" },
        { label: t.accounts.colUnit, value: (acc) => trData(acc.unit, lang) || "—" },
        { label: t.accounts.colRole, value: (acc) => trData(acc.role, lang) },
        { label: t.accounts.colStatus, value: (acc) => (acc.status === "active" ? t.statuses.active : t.statuses.locked), highlight: true },
      ]}
      onAddNew={() =>
        onOpenModal({
          title: `${t.crud.addTitlePrefix} ${t.accounts.modalTitle}`,
          tabs: [
            { id: "t1", label: t.modalTabs.accounts[0] },
            { id: "t2", label: t.modalTabs.accounts[1] },
            { id: "t3", label: t.modalTabs.accounts[2] },
          ],
          editingId: null,
          initialValues: { role: "Giảng viên", status: "active" },
          fields: accountFields,
          validate: (vals) => validateAccount(vals, null),
          onSave: async (vals) => {
            const res = await accountsCrud.createItem(vals);
            setSelected(res.item);
            onToast(t.crud.addedSuccess);
          },
        })
      }
      onEdit={(acc) => {
        if (user.role !== "admin") {
          onEditSelfProfile();
          return;
        }
        onOpenModal({
          title: `${t.crud.editTitlePrefix} ${t.accounts.modalTitle}`,
          tabs: [
            { id: "t1", label: t.modalTabs.accounts[0] },
            { id: "t2", label: t.modalTabs.accounts[1] },
            { id: "t3", label: t.modalTabs.accounts[2] },
          ],
          editingId: acc.id || acc.stt,
          initialValues: acc as unknown as Record<string, unknown>,
          fields: accountFields,
          validate: (vals) => validateAccount(vals, acc.id || acc.stt),
          onSave: async (vals, editingId) => {
            if (!editingId) return;
            const res = await accountsCrud.updateItem(editingId, vals);
            setSelected(res.item);
            onToast(t.crud.updatedSuccess);
          },
        });
      }}
      onDelete={(acc) => {
        onRequestDelete(`${acc.code} (${acc.email})`, async () => {
          try {
            await accountsCrud.deleteItem(acc.id || acc.stt);
            if (selected?.stt === acc.stt) setSelected(null);
            onToast(t.crud.deletedSuccess);
          } catch (err) {
            onToast(errorMessage(err));
          }
        });
      }}
      csvFileName={t.accounts.listTitle}
      lang={lang}
      t={t}
    />
  );
}
