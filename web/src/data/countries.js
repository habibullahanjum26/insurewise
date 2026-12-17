export const COUNTRIES = [
  {
    code: "US",
    name: "United States",
    currencyCode: "USD",
    currencySymbol: "$",
    deductibleTerm: "Deductible",
    liabilityTerm: "Bodily Injury & Property Damage Liability",
    collisionTerm: "Collision Coverage",
    comprehensiveTerm: "Comprehensive (Other-Than-Collision)",
    personalInjuryTerm: "PIP / Medical Payments (MedPay)",
    uninsuredTerm: "Uninsured / Underinsured Motorist (UM/UIM)",
    glassTerm: "Windshield & Glass",
    documentTerms: ["Declarations Page", "Insurance ID Card", "Binder", "Claim Release"],
    regionalWarning: "Minimum liability limits, no-fault PIP rules, and UM/UIM requirements vary by state and require local confirmation."
  },
  {
    code: "GB",
    name: "United Kingdom",
    currencyCode: "GBP",
    currencySymbol: "£",
    deductibleTerm: "Excess (Compulsory + Voluntary)",
    liabilityTerm: "Third-Party Liability",
    collisionTerm: "Accidental Damage (Comprehensive)",
    comprehensiveTerm: "Third-Party, Fire & Theft / Comprehensive",
    personalInjuryTerm: "Personal Accident Cover",
    uninsuredTerm: "Uninsured Driver Promise",
    glassTerm: "Windscreen Cover",
    documentTerms: ["Certificate of Motor Insurance", "Policy Schedule", "No-Claims Discount (NCD) Proof"],
    regionalWarning: "Statutory minimum cover and No-Claims Discount rules differ by insurer; exact legal requirements require local confirmation."
  },
  {
    code: "CA",
    name: "Canada",
    currencyCode: "CAD",
    currencySymbol: "CA$",
    deductibleTerm: "Deductible",
    liabilityTerm: "Third-Party Liability",
    collisionTerm: "Collision or Upset",
    comprehensiveTerm: "Comprehensive / Specified Perils",
    personalInjuryTerm: "Statutory Accident Benefits",
    uninsuredTerm: "Uninsured Automobile Coverage",
    glassTerm: "Glass & Windshield Endorsement",
    documentTerms: ["Pink Card (Liability Card)", "Certificate of Insurance", "Endorsement Summary"],
    regionalWarning: "Auto insurance systems (public vs private, DCPD, and mandatory minimums) vary by province or territory and require local confirmation."
  },
  {
    code: "AU",
    name: "Australia",
    currencyCode: "AUD",
    currencySymbol: "A$",
    deductibleTerm: "Excess (Basic + Age/Special)",
    liabilityTerm: "Third-Party Property & CTP",
    collisionTerm: "Comprehensive Own-Damage",
    comprehensiveTerm: "Third-Party Fire & Theft / Comprehensive",
    personalInjuryTerm: "Compulsory Third Party (CTP) Injury",
    uninsuredTerm: "Uninsured Motorist Extension",
    glassTerm: "Windscreen & Window Glass",
    documentTerms: ["Product Disclosure Statement (PDS)", "Certificate of Currency", "CTP Green Slip / Registration"],
    regionalWarning: "CTP injury schemes and registration rules differ across Australian states and territories and require local confirmation."
  },
  {
    code: "IN",
    name: "India",
    currencyCode: "INR",
    currencySymbol: "₹",
    deductibleTerm: "Compulsory & Voluntary Deductible",
    liabilityTerm: "Third-Party Liability (TP)",
    collisionTerm: "Own Damage (OD) Cover",
    comprehensiveTerm: "Comprehensive Package / Zero-Dep Add-on",
    personalInjuryTerm: "Personal Accident (PA) Owner-Driver",
    uninsuredTerm: "Hit-and-Run / TP Extension",
    glassTerm: "Glass & Fiber Add-on",
    documentTerms: ["Policy Schedule", "Pollution Under Control (PUC)", "Form 28/29/30 / NCB Certificate"],
    regionalWarning: "Motor vehicle statutory rules, IDV valuation, and add-on eligibility vary by insurer and regulator updates and require local confirmation."
  },
  {
    code: "PK",
    name: "Pakistan",
    currencyCode: "PKR",
    currencySymbol: "Rs ",
    deductibleTerm: "Deductible / Excess",
    liabilityTerm: "Third-Party Act Liability",
    collisionTerm: "Comprehensive / Takaful Own Damage",
    comprehensiveTerm: "Comprehensive / Motor Takaful",
    personalInjuryTerm: "Driver & Passenger PA Benefit",
    uninsuredTerm: "Third-Party Recovery / Uninsured",
    glassTerm: "Windscreen Cover",
    documentTerms: ["Insurance Certificate / Takaful Cover Note", "Policy Schedule", "Surveyor Report"],
    regionalWarning: "Conventional and Takaful motor policy terms, depreciation scales, and provincial rules require local confirmation."
  },
  {
    code: "AE",
    name: "United Arab Emirates",
    currencyCode: "AED",
    currencySymbol: "AED ",
    deductibleTerm: "Excess / Deductible",
    liabilityTerm: "Third-Party Liability",
    collisionTerm: "Comprehensive Agency / Non-Agency Repair",
    comprehensiveTerm: "Comprehensive Motor Insurance",
    personalInjuryTerm: "Driver & Passenger Personal Accident",
    uninsuredTerm: "Natural Perils / Off-Road Extension",
    glassTerm: "Windscreen & Glass Cover",
    documentTerms: ["Motor Insurance Certificate", "Unified Policy Schedule", "Police Accident Report (Green/Red/White)"],
    regionalWarning: "Unified motor policy tariffs, GCC extensions, and police report procedures vary by emirate and require local confirmation."
  },
  {
    code: "OTHER",
    name: "Other / Global",
    currencyCode: "USD",
    currencySymbol: "$",
    deductibleTerm: "Deductible / Excess",
    liabilityTerm: "Third-Party Liability",
    collisionTerm: "Collision / Own Damage",
    comprehensiveTerm: "Comprehensive / Non-Collision",
    personalInjuryTerm: "Personal Injury / Medical",
    uninsuredTerm: "Uninsured Driver Protection",
    glassTerm: "Windshield / Glass Cover",
    documentTerms: ["Policy Schedule", "Certificate of Insurance", "Renewal Notice", "Claim Receipt"],
    regionalWarning: "Mandatory coverage limits, claims deadlines, and tax rules vary by jurisdiction and require local confirmation."
  }
];

export function countryByCode(code) {
  return COUNTRIES.find((c) => c.code.toLowerCase() === String(code || "").toLowerCase()) || COUNTRIES[COUNTRIES.length - 1];
}

export function formatMoney(amount, symbol = "$") {
  const num = Number(amount) || 0;
  const absFormatted = Math.abs(num).toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  });
  return num < 0 ? `-${symbol}${absFormatted}` : `${symbol}${absFormatted}`;
}

export const INSURANCE_PROFILE_TYPES = [
  { key: "FIRST_TIME_BUYER", label: "First-Time Buyer", subtitle: "Learning fundamentals before buying your first policy" },
  { key: "EXISTING_POLICYHOLDER", label: "Existing Policyholder", subtitle: "Managing current coverage, documents, and budget" },
  { key: "RENEWING", label: "Renewing Soon", subtitle: "Reviewing renewal rates, gaps, and alternatives" },
  { key: "COMPARING", label: "Comparing Policies", subtitle: "Evaluating competing quotes side by side" },
  { key: "PREPARING_CLAIM", label: "Preparing a Claim", subtitle: "Organizing accident facts, photos, and paperwork" }
];

export function profileTypeByKey(key) {
  return INSURANCE_PROFILE_TYPES.find((t) => t.key === key) || INSURANCE_PROFILE_TYPES[1];
}

export const COVERAGE_KEYS = [
  { key: "LIABILITY", defaultLabel: "Liability Coverage" },
  { key: "COLLISION", defaultLabel: "Collision Coverage" },
  { key: "COMPREHENSIVE", defaultLabel: "Comprehensive Coverage" },
  { key: "PERSONAL_INJURY", defaultLabel: "Personal Injury / Medical" },
  { key: "UNINSURED_MOTORIST", defaultLabel: "Uninsured Motorist" },
  { key: "ROADSIDE", defaultLabel: "Roadside Assistance" },
  { key: "RENTAL", defaultLabel: "Rental Car Reimbursement" },
  { key: "GLASS", defaultLabel: "Windshield & Glass" }
];

export const DOCUMENT_TYPES = [
  { key: "POLICY", label: "Policy Schedule" },
  { key: "RENEWAL_NOTICE", label: "Renewal Notice" },
  { key: "RECEIPT", label: "Payment Receipt" },
  { key: "CLAIM_DOCS", label: "Claim Documentation" },
  { key: "ESTIMATE", label: "Repair Estimate" },
  { key: "CORRESPONDENCE", label: "Insurer Correspondence" },
  { key: "OTHER", label: "Other" }
];

export function documentTypeLabel(key) {
  return (DOCUMENT_TYPES.find((d) => d.key === key) || DOCUMENT_TYPES[0]).label;
}

export const REMINDER_TYPES = [
  { key: "RENEWAL", label: "Policy Renewal" },
  { key: "PREMIUM_PAYMENT", label: "Premium Payment" },
  { key: "POLICY_REVIEW", label: "Annual Policy Review" },
  { key: "CLAIM_FOLLOW_UP", label: "Claim Follow-Up" },
  { key: "CUSTOM", label: "Custom Reminder" }
];

export function reminderTypeLabel(key) {
  return (REMINDER_TYPES.find((r) => r.key === key) || REMINDER_TYPES[0]).label;
}

export const REMINDER_STATUS_LABELS = {
  ACTIVE: "Active",
  SNOOZED: "Snoozed",
  COMPLETED: "Completed"
};

export const CLAIM_STATUS_LABELS = {
  DRAFT: "In Preparation",
  READY: "Summary Ready"
};
