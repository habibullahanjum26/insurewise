import { CLAIM_STATUS_LABELS, documentTypeLabel } from "../data/countries.js";

function sanitizePdfAscii(str) {
  return String(str || "")
    .replace(/—|–/g, "-")
    .replace(/[‘’]/g, "'")
    .replace(/[“”]/g, '"')
    .replace(/[^\x20-\x7E]/g, " ")
    .replace(/\\/g, "\\\\")
    .replace(/\(/g, "\\(")
    .replace(/\)/g, "\\)");
}

function wrapLine(text, maxChars = 84) {
  const clean = String(text || "");
  if (clean.length <= maxChars) return [clean];
  const words = clean.split(" ");
  const out = [];
  let line = "";
  for (const w of words) {
    const candidate = line ? `${line} ${w}` : w;
    if (candidate.length <= maxChars) {
      line = candidate;
    } else {
      if (line) out.push(line);
      line = w;
    }
  }
  if (line) out.push(line);
  return out;
}

function buildPdfBlob(rawLines) {
  const wrapped = [];
  rawLines.forEach((line, idx) => {
    const isHeader = idx === 0 || line.endsWith(":");
    if (!line) {
      wrapped.push({ text: "", isHeader: false });
    } else {
      wrapLine(line, isHeader ? 72 : 86).forEach((w) => wrapped.push({ text: w, isHeader }));
    }
  });

  // Paginate A4 (595 x 842)
  const pageWidth = 595;
  const pageHeight = 842;
  const marginX = 42;
  const startY = 795;
  const minY = 48;

  const pages = [];
  let currentOps = [];
  let y = startY;

  for (const item of wrapped) {
    const step = item.isHeader ? 20 : 15;
    if (y - step < minY) {
      pages.push(currentOps.join("\n"));
      currentOps = [];
      y = startY;
    }
    if (item.text) {
      const font = item.isHeader ? "/F2" : "/F1";
      const size = item.isHeader ? 13 : 10.5;
      currentOps.push(`BT ${font} ${size} Tf ${marginX} ${y} Td (${sanitizePdfAscii(item.text)}) Tj ET`);
    }
    y -= step;
  }
  pages.push(currentOps.join("\n"));

  // Build PDF 1.4 objects
  const objects = [];
  const addObj = (body) => {
    objects.push(body);
    return objects.length;
  };

  const fontRegularId = addObj("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
  const fontBoldId = addObj("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>");
  const pagesPlaceholderId = addObj(""); // placeholder for /Pages
  const pageIds = [];

  for (const streamBody of pages) {
    const contentId = addObj(`<< /Length ${streamBody.length} >>\nstream\n${streamBody}\nendstream`);
    const pageId = addObj(
      `<< /Type /Page /Parent ${pagesPlaceholderId} 0 R /MediaBox [0 0 ${pageWidth} ${pageHeight}] ` +
      `/Resources << /Font << /F1 ${fontRegularId} 0 R /F2 ${fontBoldId} 0 R >> >> /Contents ${contentId} 0 R >>`
    );
    pageIds.push(pageId);
  }

  objects[pagesPlaceholderId - 1] = `<< /Type /Pages /Kids [${pageIds.map((id) => `${id} 0 R`).join(" ")}] /Count ${pageIds.length} >>`;
  const catalogId = addObj(`<< /Type /Catalog /Pages ${pagesPlaceholderId} 0 R >>`);

  let pdf = "%PDF-1.4\n";
  const offsets = [0];
  objects.forEach((obj, idx) => {
    offsets.push(pdf.length);
    pdf += `${idx + 1} 0 obj\n${obj}\nendobj\n`;
  });

  const xrefPos = pdf.length;
  pdf += `xref\n0 ${objects.length + 1}\n0000000000 65535 f \n`;
  for (let i = 1; i <= objects.length; i++) {
    pdf += `${String(offsets[i]).padStart(10, "0")} 00000 n \n`;
  }
  pdf += `trailer\n<< /Size ${objects.length + 1} /Root ${catalogId} 0 R >>\nstartxref\n${xrefPos}\n%%EOF`;

  return new Blob([pdf], { type: "application/pdf" });
}

function triggerDownload(blob, filename) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 4000);
}

function mark(v) {
  return v ? "X" : " ";
}

function formatDateTime(ts = Date.now()) {
  const d = new Date(ts);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
}

function formatDate(ts) {
  if (!ts) return "N/A";
  const d = new Date(ts);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}

export function exportClaimSummaryPdf(claim) {
  const safeTitle = (claim.title || "claim_summary").replace(/[^A-Za-z0-9_-]/g, "_") || "claim_summary";
  const lines = [
    "INSUREWISE - CLAIM PREPARATION SUMMARY",
    "Educational & Organizational Checklist Only - Not an Official Insurer Submission",
    "------------------------------------------------------------",
    `Title: ${claim.title || "Untitled Incident"}`,
    `Incident Date & Time: ${claim.incidentDateText || "Not entered"}`,
    `Location: ${claim.locationText || "Not entered"}`,
    `Status: ${CLAIM_STATUS_LABELS[claim.status] || "In Preparation"}`,
    "",
    "SAFETY CHECKLIST:",
    `  [${mark(claim.everyoneSafe)}] Checked all occupants & bystanders for safety`,
    `  [${mark(claim.emergencyServicesContacted)}] Contacted emergency services if needed`,
    `  [${mark(claim.movedToSafeArea)}] Moved to safe location / activated hazards`,
    "",
    "VEHICLES & OTHER PARTIES:",
    `  ${claim.vehiclesInvolved || "Not recorded"}`,
    "",
    "INCIDENT DESCRIPTION:",
    `  ${claim.description || "Not recorded"}`,
    "",
    "DAMAGE SUMMARY:",
    `  ${claim.damageSummary || "Not recorded"}`,
    "",
    "WITNESSES:",
    `  ${claim.witnesses || "None recorded"}`,
    "",
    "OFFICIAL REFERENCES:",
    `  Police / Incident Report Ref: ${claim.policeReportRef || "Not entered"}`,
    `  Insurer Contact / Reference: ${claim.insurerContact || "Not entered"}`,
    `  Attached Photos / Files: ${(claim.attachments || []).length}`,
    "",
    "DOCUMENT CHECKLIST:",
    `  [${mark(claim.hasPolicyCopy)}] Copy of policy / certificate`,
    `  [${mark(claim.hasPhotos)}] Scene & damage photos`,
    `  [${mark(claim.hasPoliceReport)}] Police / official report reference`,
    `  [${mark(claim.hasRepairEstimate)}] Independent repair estimate`,
    "",
    `Generated locally on ${formatDateTime()}`,
    "Disclaimer: Submit claims directly through your insurer's official channel."
  ];
  const blob = buildPdfBlob(lines);
  triggerDownload(blob, `${safeTitle}_${Date.now()}.pdf`);
}

export function exportDocumentsSummaryPdf(documents) {
  const lines = [
    "INSUREWISE - LOCAL DOCUMENT INVENTORY",
    "Stored privately in browser storage. Review before sharing.",
    "------------------------------------------------------------"
  ];
  if (!documents || documents.length === 0) {
    lines.push("No documents saved yet.");
  } else {
    documents.forEach((doc, idx) => {
      lines.push(`${idx + 1}. ${doc.title} (${documentTypeLabel(doc.type)})`);
      lines.push(`   Insurer: ${doc.insurerName || "Not specified"}`);
      if (doc.policyNumber) {
        lines.push(`   Policy Ref: ${doc.policyNumber}`);
      }
      lines.push(`   Issue: ${formatDate(doc.issueDateMillis)} | Expiry: ${formatDate(doc.expiryDateMillis)}`);
      if (doc.attachmentName) {
        lines.push(`   Attachment: ${doc.attachmentName}`);
      }
      if (doc.notes) {
        lines.push(`   Notes: ${doc.notes}`);
      }
      lines.push("");
    });
  }
  lines.push(`Generated locally on ${formatDateTime()}`);
  const blob = buildPdfBlob(lines);
  triggerDownload(blob, `insurewise_documents_${Date.now()}.pdf`);
}
