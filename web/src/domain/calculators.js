import { COVERAGE_KEYS, formatMoney } from "../data/countries.js";

export function annualEquivalent(policy) {
  const prem = Number(policy.premiumAmount) || 0;
  const dur = Number(policy.durationMonths) || 12;
  if (policy.isAnnualPremium) {
    return dur > 0 ? prem * (12.0 / dur) : prem;
  }
  return prem * 12.0;
}

export function monthlyEquivalent(policy) {
  return annualEquivalent(policy) / 12.0;
}

export function calculatePremium(input) {
  const baseAmount = Number(input.baseAmount);
  const feesAmount = Number(input.feesAmount);
  const durationMonths = parseInt(input.durationMonths, 10);
  const taxPercent = Number(input.taxPercent);
  const discountPercent = Number(input.discountPercent);

  if (Number.isNaN(baseAmount) || baseAmount < 0 || Number.isNaN(feesAmount) || feesAmount < 0) {
    return { ok: false, error: "Amounts cannot be negative." };
  }
  if (Number.isNaN(durationMonths) || durationMonths < 1 || durationMonths > 60) {
    return { ok: false, error: "Duration must be between 1 and 60 months." };
  }
  if (Number.isNaN(taxPercent) || taxPercent < 0 || taxPercent > 100) {
    return { ok: false, error: "Tax percentage must be between 0 and 100." };
  }
  if (Number.isNaN(discountPercent) || discountPercent < 0 || discountPercent > 100) {
    return { ok: false, error: "Discount percentage must be between 0 and 100." };
  }

  const annualizedBase = input.isAnnualInput ? baseAmount : baseAmount * 12.0;
  const proratedBase = annualizedBase * (durationMonths / 12.0);
  const discountAmount = proratedBase * (discountPercent / 100.0);
  const discountedBase = Math.max(0.0, proratedBase - discountAmount);
  const subtotalBeforeTax = discountedBase + feesAmount;
  const taxAmount = subtotalBeforeTax * (taxPercent / 100.0);
  const totalCost = subtotalBeforeTax + taxAmount;
  const monthlyEq = totalCost / durationMonths;
  const annualEq = monthlyEq * 12.0;

  return {
    ok: true,
    value: {
      id: Date.now(),
      input: {
        label: input.label || "Premium Estimate",
        baseAmount,
        isAnnualInput: Boolean(input.isAnnualInput),
        durationMonths,
        feesAmount,
        taxPercent,
        discountPercent,
        currencySymbol: input.currencySymbol || "$"
      },
      proratedBase,
      discountAmount,
      taxAmount,
      totalCost,
      monthlyEquivalent: monthlyEq,
      annualEquivalent: annualEq,
      createdAtMillis: Date.now()
    }
  };
}

export function calculateDeductible(input) {
  const repairCost = Number(input.repairCost);
  const coverageLimit = Number(input.coverageLimit);
  const deductibleAmount = Number(input.deductibleAmount);

  if (
    Number.isNaN(repairCost) || repairCost < 0 ||
    Number.isNaN(coverageLimit) || coverageLimit < 0 ||
    Number.isNaN(deductibleAmount) || deductibleAmount < 0
  ) {
    return { ok: false, error: "Repair cost, limit, and deductible cannot be negative." };
  }

  const eligibleAmount = Math.min(repairCost, coverageLimit);
  const insurerPayment = Math.max(0.0, eligibleAmount - deductibleAmount);
  const customerPayment = repairCost - insurerPayment;
  const uncoveredAboveLimit = Math.max(0.0, repairCost - coverageLimit);

  return {
    ok: true,
    value: {
      id: Date.now(),
      input: {
        label: input.label || "Claim Simulation",
        repairCost,
        coverageLimit,
        deductibleAmount,
        currencySymbol: input.currencySymbol || "$"
      },
      eligibleAmount,
      insurerPayment,
      customerPayment,
      uncoveredAboveLimit,
      createdAtMillis: Date.now()
    }
  };
}

export function analyzeBudget(input) {
  const monthlyIncome = input.monthlyIncome === null || input.monthlyIncome === "" || input.monthlyIncome === undefined
    ? null
    : Number(input.monthlyIncome);
  const monthlyPremium = Number(input.monthlyPremium);
  const monthlyFuelCost = Number(input.monthlyFuelCost);
  const monthlyMaintenanceCost = Number(input.monthlyMaintenanceCost);
  const monthlyParkingTollsCost = Number(input.monthlyParkingTollsCost);
  const targetInsuranceBudget = Number(input.targetInsuranceBudget);

  if (
    Number.isNaN(monthlyPremium) || monthlyPremium < 0 ||
    Number.isNaN(monthlyFuelCost) || monthlyFuelCost < 0 ||
    Number.isNaN(monthlyMaintenanceCost) || monthlyMaintenanceCost < 0 ||
    Number.isNaN(monthlyParkingTollsCost) || monthlyParkingTollsCost < 0 ||
    Number.isNaN(targetInsuranceBudget) || targetInsuranceBudget < 0 ||
    (monthlyIncome !== null && (Number.isNaN(monthlyIncome) || monthlyIncome < 0))
  ) {
    return { ok: false, error: "Budget values cannot be negative." };
  }

  const totalMonthlyVehicleCost = monthlyPremium + monthlyFuelCost + monthlyMaintenanceCost + monthlyParkingTollsCost;
  const budgetVariance = targetInsuranceBudget - monthlyPremium;
  const isWithinBudget = monthlyPremium <= targetInsuranceBudget;
  const insuranceShareOfVehicleCostPercent = totalMonthlyVehicleCost > 0
    ? (monthlyPremium / totalMonthlyVehicleCost) * 100.0
    : 0.0;

  const validIncome = monthlyIncome !== null && monthlyIncome > 0 ? monthlyIncome : null;
  const insuranceShareOfIncomePercent = validIncome !== null ? (monthlyPremium / validIncome) * 100.0 : null;
  const vehicleShareOfIncomePercent = validIncome !== null ? (totalMonthlyVehicleCost / validIncome) * 100.0 : null;

  return {
    ok: true,
    value: {
      input: {
        monthlyIncome,
        monthlyPremium,
        monthlyFuelCost,
        monthlyMaintenanceCost,
        monthlyParkingTollsCost,
        targetInsuranceBudget,
        currencySymbol: input.currencySymbol || "$"
      },
      totalMonthlyVehicleCost,
      annualInsuranceCost: monthlyPremium * 12.0,
      annualTotalVehicleCost: totalMonthlyVehicleCost * 12.0,
      budgetVariance,
      isWithinBudget,
      insuranceShareOfVehicleCostPercent,
      insuranceShareOfIncomePercent,
      vehicleShareOfIncomePercent
    }
  };
}

export function comparePolicies(policies, weights) {
  if (!policies || policies.length < 2) {
    return { ok: false, error: "Select or add at least 2 policies to compare." };
  }

  const differences = [];
  const coverageFor = (policy, key) => (policy.coverages || []).find((c) => c.key === key);

  // 1. Annualized Cost
  const annualCosts = policies.map((p) => annualEquivalent(p));
  if (new Set(annualCosts).size > 1) {
    const valuesByPolicyId = {};
    policies.forEach((p) => {
      valuesByPolicyId[p.id] = `${formatMoney(annualEquivalent(p), p.currencySymbol)}/yr (${formatMoney(monthlyEquivalent(p), p.currencySymbol)}/mo)`;
    });
    differences.push({
      attribute: "Annualized Premium",
      valuesByPolicyId,
      note: "Normalized to 12 months. Lower upfront cost does not mean better protection if limits are lower or deductibles are higher."
    });
  }

  // 2. Deductible
  const deductibles = policies.map((p) => p.deductibleAmount);
  if (new Set(deductibles).size > 1) {
    const valuesByPolicyId = {};
    policies.forEach((p) => {
      valuesByPolicyId[p.id] = p.deductibleAmount !== null && p.deductibleAmount !== undefined
        ? formatMoney(p.deductibleAmount, p.currencySymbol)
        : "Missing";
    });
    differences.push({
      attribute: "Deductible / Excess",
      valuesByPolicyId,
      note: "Amount you pay out of pocket on covered own-damage claims before insurer payout begins."
    });
  }

  // 3. Duration
  if (new Set(policies.map((p) => p.durationMonths)).size > 1) {
    const valuesByPolicyId = {};
    policies.forEach((p) => {
      valuesByPolicyId[p.id] = `${p.durationMonths} months`;
    });
    differences.push({
      attribute: "Policy Term",
      valuesByPolicyId,
      note: "Shorter terms may re-price sooner; annual terms lock rate longer."
    });
  }

  // 4. Coverage items
  COVERAGE_KEYS.forEach(({ key, defaultLabel }) => {
    const rendered = {};
    const distinctVals = new Set();
    policies.forEach((p) => {
      const cov = coverageFor(p, key);
      let label;
      if (!cov || cov.isIncluded === null || cov.isIncluded === undefined) {
        label = "Not entered";
      } else if (cov.isIncluded === false) {
        label = "Not included";
      } else if (cov.limitAmount !== null && cov.limitAmount !== undefined) {
        label = `Included (${formatMoney(cov.limitAmount, p.currencySymbol)})`;
      } else {
        label = "Included (limit unspecified)";
      }
      rendered[p.id] = label;
      distinctVals.add(label);
    });
    if (distinctVals.size > 1) {
      differences.push({
        attribute: defaultLabel,
        valuesByPolicyId: rendered,
        note: "Verify exact sub-limits, waiting periods, and per-incident caps in the policy wording."
      });
    }
  });

  // 5. Exclusions
  const exclusionsToReview = {};
  policies.forEach((p) => {
    const items = String(p.exclusionsText || "")
      .split(/[\n;,]/)
      .map((s) => s.trim())
      .filter(Boolean);
    exclusionsToReview[p.id] = items.length > 0
      ? items
      : ["No exclusions recorded yet — review full policy wording before deciding."];
  });

  // 6. Priority-weighted alignment score
  const minCost = Math.min(...annualCosts);
  const maxCost = Math.max(...annualCosts);
  const liabilityLimits = policies.map((p) => coverageFor(p, "LIABILITY")?.limitAmount || 0);
  const maxLiability = Math.max(...liabilityLimits);
  const nonNullDeductibles = deductibles.filter((d) => d !== null && d !== undefined);
  const maxDeductible = nonNullDeductibles.length > 0 ? Math.max(...nonNullDeductibles) : 0;
  const minDeductible = nonNullDeductibles.length > 0 ? Math.min(...nonNullDeductibles) : 0;

  const totalWeight = Math.max(
    1,
    (weights.costWeight || 0) + (weights.liabilityWeight || 0) + (weights.deductibleWeight || 0) + (weights.extrasWeight || 0)
  );

  const extraKeys = ["COLLISION", "COMPREHENSIVE", "PERSONAL_INJURY", "UNINSURED_MOTORIST", "ROADSIDE", "RENTAL", "GLASS"];

  const evaluations = policies.map((p) => {
    const annCost = annualEquivalent(p);
    const monCost = monthlyEquivalent(p);
    const costScore = maxCost > minCost ? 1.0 - (annCost - minCost) / (maxCost - minCost) : 1.0;

    const liabilityCov = coverageFor(p, "LIABILITY");
    let liabilityScore = 0.0;
    if (liabilityCov && liabilityCov.isIncluded === true) {
      if (maxLiability > 0 && (liabilityCov.limitAmount || 0) > 0) {
        liabilityScore = Math.min(1.0, Math.max(0.0, liabilityCov.limitAmount / maxLiability));
      } else {
        liabilityScore = 0.5;
      }
    }

    let deductibleScore;
    if (p.deductibleAmount === null || p.deductibleAmount === undefined) {
      deductibleScore = 0.3;
    } else if (maxDeductible > 0) {
      deductibleScore = Math.min(1.0, Math.max(0.1, 1.0 - p.deductibleAmount / maxDeductible));
    } else {
      deductibleScore = 1.0;
    }

    const includedExtras = extraKeys.filter((k) => coverageFor(p, k)?.isIncluded === true).length;
    const extrasScore = includedExtras / extraKeys.length;

    const weighted = (
      costScore * weights.costWeight +
      liabilityScore * weights.liabilityWeight +
      deductibleScore * weights.deductibleWeight +
      extrasScore * weights.extrasWeight
    ) / totalWeight;

    const scorePercent = Math.min(100, Math.max(0, Math.round(weighted * 100)));

    const missingFields = [];
    if (p.deductibleAmount === null || p.deductibleAmount === undefined) {
      missingFields.push("Deductible / excess amount");
    }
    if (!String(p.exclusionsText || "").trim()) {
      missingFields.push("Policy exclusions");
    }
    COVERAGE_KEYS.forEach(({ key, defaultLabel }) => {
      const cov = coverageFor(p, key);
      if (!cov || cov.isIncluded === null || cov.isIncluded === undefined) {
        missingFields.push(`${defaultLabel} status`);
      } else if (
        cov.isIncluded === true &&
        (cov.limitAmount === null || cov.limitAmount === undefined) &&
        (key === "LIABILITY" || key === "COLLISION" || key === "COMPREHENSIVE")
      ) {
        missingFields.push(`${defaultLabel} limit`);
      }
    });

    const strengths = [];
    if (annCost === minCost && new Set(annualCosts).size > 1) {
      strengths.push("Lowest annualized premium among compared quotes");
    }
    if (liabilityCov?.isIncluded === true && (liabilityCov.limitAmount || 0) === maxLiability && maxLiability > 0) {
      strengths.push("Highest entered liability limit");
    }
    if (p.deductibleAmount !== null && p.deductibleAmount !== undefined && nonNullDeductibles.length > 0 && p.deductibleAmount === minDeductible) {
      strengths.push("Lowest out-of-pocket deductible on covered claims");
    }
    if (includedExtras >= 5) {
      strengths.push(`Includes ${includedExtras} of 7 optional protection categories`);
    }
    if (strengths.length === 0) {
      strengths.push("Balanced mid-tier entry across entered attributes");
    }

    const tradeOffs = [];
    if (annCost === minCost && includedExtras < 4) {
      tradeOffs.push("Lower price comes with fewer extra protections — check out-of-pocket exposure for theft, weather, or uninsured drivers.");
    }
    if (nonNullDeductibles.length > 0 && (p.deductibleAmount || 0) > minDeductible) {
      const diff = (p.deductibleAmount || 0) - minDeductible;
      tradeOffs.push(`Higher deductible increases per-claim out-of-pocket cost by ${formatMoney(diff, p.currencySymbol)}.`);
    }
    if (coverageFor(p, "UNINSURED_MOTORIST")?.isIncluded === false) {
      tradeOffs.push("Excludes uninsured motorist protection — confirm local requirements and personal risk.");
    }
    if (coverageFor(p, "RENTAL")?.isIncluded === false || coverageFor(p, "ROADSIDE")?.isIncluded === false) {
      tradeOffs.push("Missing rental or roadside assistance could mean extra out-of-pocket costs during repairs.");
    }
    if (missingFields.length > 0) {
      tradeOffs.push(`${missingFields.length} coverage or limit detail(s) are still unconfirmed.`);
    }
    if (tradeOffs.length === 0) {
      tradeOffs.push("Review exact policy wording and sub-limits before binding.");
    }

    return {
      policyId: p.id,
      policyTitle: `${p.insurerName} — ${p.policyName}`.replace(/^[\s—]+|[\s—]+$/g, ""),
      weightedAlignmentScore: scorePercent,
      annualCost: annCost,
      monthlyCost: monCost,
      strengths,
      tradeOffs,
      missingFields
    };
  });

  return {
    ok: true,
    value: {
      policies,
      weights,
      differences,
      exclusionsToReview,
      evaluations,
      guidanceNote: "Alignment scores reflect your personal priority weights only. InsureWise never declares a cheapest or safest policy — always weigh coverage limits, deductibles, and exclusions in the official policy wording."
    }
  };
}
