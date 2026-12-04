import { useState } from "react";
import { attachmentsApi } from "@/api/attachments.api";
import type { Language, TranslationDictionary } from "@/i18n/translations";
import { formatFileSize, formatUploadTime } from "@/lib/attachment";
import { errorMessage } from "@/lib/errors";
import type { AttachmentMeta } from "@/types";

interface AttachmentPreviewModalProps {
  attachment: AttachmentMeta | null;
  lang: Language;
  t: TranslationDictionary;
  onClose: () => void;
}

export function AttachmentPreviewModal({
  attachment,
  lang,
  t,
  onClose,
}: AttachmentPreviewModalProps) {
  const [isDownloading, setIsDownloading] = useState(false);
  const [downloadError, setDownloadError] = useState<string | null>(null);

  if (!attachment) return null;

  const handleDownload = async () => {
    if (!attachment.id) return;
    setDownloadError(null);
    setIsDownloading(true);
    try {
      const blob = await attachmentsApi.downloadBlob(attachment.id);
      const url = URL.createObjectURL(blob);
      const popup = window.open(url, "_blank", "noopener,noreferrer");
      if (!popup) {
        const link = document.createElement("a");
        link.href = url;
        link.download = attachment.name || "attachment";
        document.body.appendChild(link);
        link.click();
        link.remove();
      }
      setTimeout(() => URL.revokeObjectURL(url), 60_000);
    } catch (err) {
      setDownloadError(errorMessage(err));
    } finally {
      setIsDownloading(false);
    }
  };

  return (
    <div className="attachment-preview-backdrop" onClick={onClose}>
      <div className="attachment-preview-card" onClick={(e) => e.stopPropagation()}>
        <div className="attachment-preview-header">
          <h4 className="attachment-preview-title">{t.attachment.previewTitle}</h4>
          <button
            type="button"
            className="crud-modal-close"
            onClick={onClose}
            aria-label={t.close}
          >
            ✕
          </button>
        </div>

        <div className="attachment-preview-grid">
          <div className="attachment-preview-row">
            <span className="attachment-preview-label">{t.attachment.fileName}</span>
            <span className="attachment-preview-value">{attachment.name}</span>
          </div>
          <div className="attachment-preview-row">
            <span className="attachment-preview-label">{t.attachment.fileSize}</span>
            <span className="attachment-preview-value">
              {formatFileSize(attachment.size) || t.attachment.unknownSize}
            </span>
          </div>
          <div className="attachment-preview-row">
            <span className="attachment-preview-label">{t.attachment.uploadedAt}</span>
            <span className="attachment-preview-value">
              {attachment.uploadedAt
                ? formatUploadTime(new Date(attachment.uploadedAt), lang)
                : "—"}
            </span>
          </div>
          <div className="attachment-preview-row">
            <span className="attachment-preview-label">{t.attachment.fileType}</span>
            <span className="attachment-preview-value">
              {attachment.mimeType ||
                attachment.name.split(".").pop()?.toUpperCase() ||
                t.attachment.notAvailable}
            </span>
          </div>
        </div>

        {downloadError && <div className="login-error-banner">{downloadError}</div>}

        <div className="attachment-preview-actions">
          {attachment.id && (
            <button
              type="button"
              className="btn-modal-submit"
              onClick={handleDownload}
              disabled={isDownloading}
            >
              {isDownloading ? "..." : t.attachment.previewBtn}
            </button>
          )}
          <button type="button" className="btn-modal-cancel" onClick={onClose}>
            {t.close}
          </button>
        </div>
      </div>
    </div>
  );
}
