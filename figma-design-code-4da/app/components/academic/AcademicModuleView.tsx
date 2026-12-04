import { useEffect, useState } from "react";
import { modulesApi, type AcademicModuleKey } from "@/api/modules.api";
import { TableList } from "@/components/shared/table/TableList";
import { ACADEMIC_MODULE_REGISTRY } from "@/forms/module-registry";
import type { CrudModalConfig } from "@/forms/module-schema.types";
import { useAcademicModule } from "@/hooks/useModuleCrud";
import { trData, type Language, type TranslationDictionary } from "@/i18n/translations";
import { errorMessage } from "@/lib/errors";
import type { ConferenceRegistrationStatus, ModulePermission, OverviewStatistics, User } from "@/types";

interface AcademicModuleViewProps {
  moduleKey: AcademicModuleKey;
  user: User;
  lang: Language;
  t: TranslationDictionary;
  permission: ModulePermission;
  stats?: OverviewStatistics;
  onOpenModal: (modal: CrudModalConfig) => void;
  onRequestDelete: (label: string, onConfirm: () => Promise<void>) => void;
  onRequestSupplement: (label: string, onConfirm: (note: string) => Promise<void>) => void;
  onToast: (msg: string) => void;
}

export function AcademicModuleView({
  moduleKey,
  user,
  lang,
  t,
  permission,
  stats,
  onOpenModal,
  onRequestDelete,
  onRequestSupplement,
  onToast,
}: AcademicModuleViewProps) {
  const cfg = ACADEMIC_MODULE_REGISTRY[moduleKey];
  const crud = useAcademicModule<{ id?: string; stt: string }>(moduleKey);
  const [search, setSearch] = useState("");
  const [filterVal, setFilterVal] = useState("all");
  const [selected, setSelected] = useState<{ id?: string; stt: string } | null>(null);
  const [registrationByKey, setRegistrationByKey] = useState<
    Record<string, ConferenceRegistrationStatus>
  >({});

  useEffect(() => {
    setSearch("");
    setFilterVal("all");
    setSelected(null);
    setRegistrationByKey({});
  }, [moduleKey]);

  const ctx = { t, lang, user, stats };
  const isConference = moduleKey === "conference";
  const recordKey = (item: { id?: string; stt: string }) =>
    cfg.recordId?.(item) || item.id || item.stt;
  // SRS: Sinh viên chỉ được tra cứu Công bố khoa học (read-only).
  const readOnlyPublications = moduleKey === "publications" && user.role === "student";
  const moduleItems = isConference
    ? crud.items.map((item) => {
        const key = recordKey(item);
        return {
          ...item,
          registrationStatus:
            registrationByKey[key] ??
            (item as { registrationStatus?: ConferenceRegistrationStatus }).registrationStatus ??
            "open",
        };
      })
    : crud.items;
  const canCreate = readOnlyPublications
    ? false
    : isConference
      ? user.role === "admin"
      : permission.create;
  const canDelete = readOnlyPublications
    ? false
    : isConference
      ? user.role === "admin"
      : permission.delete;
  const canEdit = readOnlyPublications
    ? false
    : isConference
      ? user.role === "admin"
      : cfg.canEditRow
        ? (row: { id?: string; stt: string }) => Boolean(permission.edit && cfg.canEditRow!(row, user))
        : permission.edit;

  return (
    <TableList
      breadcrumbLabel={cfg.breadcrumbLabel(ctx)}
      title={cfg.title(ctx)}
      data={moduleItems}
      searchQuery={search}
      onSearchChange={setSearch}
      searchPlaceholder={cfg.searchPlaceholder(ctx)}
      searchPredicate={(item, q) => cfg.searchPredicate(item, q, ctx)}
      filter={{
        value: filterVal,
        onChange: setFilterVal,
        options: cfg.filterOptions(ctx),
        predicate: cfg.filterPredicate,
      }}
      topSlot={cfg.topSlot?.(ctx)}
      canCreate={canCreate}
      canEdit={canEdit}
      canDelete={canDelete}
      extraRowActions={
        isConference
          ? (item) => {
              const key = recordKey(item);
              const current =
                registrationByKey[key] ??
                (item as { registrationStatus?: ConferenceRegistrationStatus }).registrationStatus ??
                "open";
              const next: ConferenceRegistrationStatus =
                current === "open"
                  ? "registered"
                  : current === "registered"
                    ? "declined"
                    : "open";
              return (
                <button
                  type="button"
                  className={`table-action-icon ${
                    current === "registered"
                      ? "vju-text-success"
                      : current === "declined"
                        ? "vju-text-danger"
                        : "vju-text-wine"
                  }`}
                  title={t.statuses[current]}
                  onClick={() => {
                    // Cập nhật lạc quan trước để UI phản hồi ngay, sau đó thử
                    // đồng bộ với BE nếu endpoint hội thảo hỗ trợ trường này.
                    setRegistrationByKey((prev) => ({ ...prev, [key]: next }));
                    void modulesApi
                      .setConferenceRegistration(item.id || key, next)
                      .catch(() => undefined);
                  }}
                >
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                    <rect x="3" y="4" width="18" height="18" rx="2" />
                    <line x1="16" y1="2" x2="16" y2="6" />
                    <line x1="8" y1="2" x2="8" y2="6" />
                    <line x1="3" y1="10" x2="21" y2="10" />
                    <path d="m9 16 2 2 4-4" />
                  </svg>
                </button>
              );
            }
          : undefined
      }
      selectedItem={selected}
      onSelectItem={setSelected}
      columns={cfg.columns(ctx)}
      detailTitle={(item) => cfg.detailTitle(item, ctx)}
      detailFields={cfg.detailFields(ctx)}
      showApproval={Boolean(cfg.showApproval)}
      canApprove={user.role === "admin"}
      onApprove={async (item) => {
        try {
          const res = await crud.approveItem(recordKey(item));
          setSelected(res.item);
          onToast(t.approval.approveSuccess);
        } catch (err) {
          onToast(errorMessage(err));
        }
      }}
      onRequestSupplement={(item) => {
        const label = cfg.recordLabel(item);
        onRequestSupplement(label, async (note) => {
          try {
            const res = await crud.requestSupplement(recordKey(item), note);
            setSelected(res.item);
            onToast(t.approval.supplementSuccess);
          } catch (err) {
            onToast(errorMessage(err));
          }
        });
      }}
      onAddNew={() =>
        onOpenModal({
          title: cfg.modalTitleAdd(ctx),
          tabs: cfg.modalTabs(ctx),
          showUpload: cfg.showUpload,
          editingId: null,
          initialValues: cfg.initialAddValues,
          fields: cfg.addFields(ctx),
          validate: (vals) =>
            cfg.validate ? cfg.validate(vals, ctx, crud.items, null) : null,          onSave: async (vals) => {
            try {
              const payload = cfg.normalizePayload(vals, ctx);
              const res = await crud.createItem(payload);
              setSelected(res.item);
              onToast(t.crud.addedSuccess);
            } catch (err) {
              onToast(errorMessage(err));
            }
          },
        })
      }
      onEdit={(item) =>
        onOpenModal({
          title: cfg.modalTitleEdit(ctx),
          tabs: cfg.modalTabs(ctx),
          showUpload: cfg.showUpload,
          editingId: recordKey(item),
          initialValues: item as Record<string, unknown>,
          fields: cfg.editFields(ctx),
          validate: (vals) =>
            cfg.validate
              ? cfg.validate(vals, ctx, crud.items, recordKey(item))
              : null,
          onSave: async (vals, editingId) => {
            if (!editingId) return;
            try {
              const payload = cfg.normalizePayload(vals, ctx);
              const res = await crud.updateItem(editingId, payload);
              setSelected(res.item);
              onToast(t.crud.updatedSuccess);
            } catch (err) {
              onToast(errorMessage(err));
            }
          },
        })
      }
      onDelete={(item) => {
        const label = trData(cfg.recordLabel(item), lang);
        onRequestDelete(label, async () => {
          try {
            await crud.deleteItem(recordKey(item));
            if (selected?.stt === item.stt) setSelected(null);
            onToast(t.crud.deletedSuccess);
          } catch (err) {
            onToast(errorMessage(err));
          }
        });
      }}
      csvFileName={cfg.title(ctx)}
      lang={lang}
      t={t}
    />
  );
}
