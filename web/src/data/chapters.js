export const DAILY_TIPS = [
  "Compare quotes using annualized total cost—including taxes and installment fees—rather than headline monthly installments.",
  "Keep a cash buffer equal to your deductible in savings before choosing a higher deductible to lower your premium.",
  "Never assume 'full coverage' covers everything: check uninsured motorist, glass, flood, and rental limits explicitly.",
  "Take both wide-angle scene photos (showing lanes and signs) and close-up damage photos after any road incident.",
  "Review your renewal notice 21 to 30 days early so you have calm lead time to compare competing quotes.",
  "Check if your policy excludes paid food delivery or ridesharing before using your car for side income.",
  "Store offline copies of your policy schedule and certificate on your device in case mobile signal drops at the roadside."
];

export function tipForToday() {
  const now = new Date();
  const start = new Date(now.getFullYear(), 0, 0);
  const diff = now - start;
  const dayOfYear = Math.floor(diff / 86400000);
  return DAILY_TIPS[dayOfYear % DAILY_TIPS.length];
}

export const CHAPTERS = [
  {
    id: 1,
    numberLabel: "Chapter 1",
    title: "Understanding Car Insurance",
    subtitle: "Risk pooling, policy contracts, and what a policy actually promises",
    estimatedMinutes: 8,
    introduction: "Car insurance is fundamentally a financial risk-transfer contract, not a maintenance plan or a savings account. When you drive, even a minor collision can create repair invoices, medical bills, or third-party property damage that far exceed ordinary household savings. Instead of every driver keeping tens or hundreds of thousands in reserve, insurers pool predictable premiums from many policyholders to pay for unpredictable, verified covered losses suffered by a few. Understanding how that contract works—who is covered, which vehicles are scheduled, what events trigger payment, and where obligations end—puts you in control before an emergency happens.",
    learningObjectives: [
      "Explain how risk pooling and underwriting turn uncertain accident costs into predictable premiums.",
      "Identify the core parts of a car insurance contract: declarations/schedule, insuring agreement, exclusions, and conditions.",
      "Distinguish between mandatory third-party protection and optional protection for your own vehicle.",
      "Recognize why policy wording varies by country and requires local confirmation."
    ],
    mainSections: [
      {
        title: "1.1 Why Risk Pooling Exists",
        body: "Most drivers go years without a major accident, yet a single severe crash can cause property damage, vehicle loss, and injury claims that threaten long-term financial stability. Insurers calculate the statistical likelihood of claims across large driver groups and charge each policyholder a share called a premium. From those collected funds, the insurer pays valid claims, administrative expenses, and reserves for catastrophic events. Because insurers must remain solvent for future claimants, they price policies according to risk indicators such as vehicle repair cost, local claim frequency, driving history, and selected coverage limits. You are never paying for guaranteed claim approval; you are paying for conditional protection defined strictly by your written contract."
      },
      {
        title: "1.2 Anatomy of an Auto Policy",
        body: "Almost every motor insurance policy—whether called a Declarations Page in the United States, a Policy Schedule in the United Kingdom, India, Pakistan, or UAE, or a Product Disclosure Statement in Australia—follows four structural pillars. First, the Schedule or Declarations summarizes who is insured, which vehicle is listed, effective dates, limits, and deductibles. Second, the Insuring Agreement states the insurer's broad promise to pay for covered losses. Third, Exclusions carve out events the policy refuses to cover, such as intentional damage, commercial delivery without endorsement, or wear and tear. Fourth, Conditions outline your duties: paying premiums on time, reporting accidents promptly, cooperating with inspections, and telling the truth about vehicle usage."
      },
      {
        title: "1.3 Named Drivers, Permissive Use, and Insurable Interest",
        body: "Coverage does not automatically follow every person who borrows a car or every car you drive. Some jurisdictions insure the vehicle primarily and allow occasional permissive drivers under conditions, while others (such as many UK policies) insure specific named drivers on a specific vehicle. Similarly, you must have an insurable interest—meaning you would suffer a direct financial loss if the vehicle is damaged or stolen. Listing household drivers accurately and declaring whether the car is used for commuting, business visits, or ridesharing prevents painful surprises when a claim adjuster reviews driver eligibility."
      },
      {
        title: "1.4 Global Differences and Local Rules",
        body: "While the economic principles of car insurance are global, legal terminology and mandatory minimums vary dramatically. In the US and Canada, minimums differ by state or province; in the UK, Australia, India, Pakistan, and the UAE, statutory third-party injury and property rules follow distinct national frameworks. Never assume rules learned in one jurisdiction apply identically elsewhere. Treat general frameworks as educational orientation, and confirm exact statutory minimums and certificate rules locally."
      }
    ],
    practicalExamples: [
      "Example A: Two drivers buy cars worth 20,000 in local currency. Driver 1 purchases only mandatory third-party liability; Driver 2 adds own-damage cover with a 500 deductible. After a parking-lot post scrapes both bumpers for 2,200 in repairs, Driver 1 pays all 2,200 out of pocket because third-party liability only covers damage done to others. Driver 2 pays the 500 deductible and the insurer evaluates the remaining 1,700 subject to policy terms.",
      "Example B: A policyholder lends their car weekly to a roommate who lives at the same address but was never listed on the policy. When an accident happens, the insurer investigates undisclosed household drivers. Depending on local policy wording, coverage may be restricted or reassessed—illustrating why updating driver lists matters."
    ],
    terminology: [
      ["Premium", "The periodic payment (monthly, semi-annual, or annual) required to keep the policy active."],
      ["Policy Schedule / Declarations", "The summary page listing insured drivers, vehicle details, limits, deductibles, and active dates."],
      ["Insuring Agreement", "The contract section describing what losses the insurer agrees to pay when conditions are met."],
      ["Endorsement / Rider", "A written amendment that adds, removes, or modifies standard policy coverage."]
    ],
    commonMistakes: [
      "Assuming 'full coverage' is a standard legal term—policies always have specific coverage lines, limits, and exclusions.",
      "Forgetting to update address, garaging location, or regular household drivers after moving.",
      "Confusing routine mechanical breakdown or tire wear with insured accidental damage.",
      "Focusing solely on monthly price without reading the Policy Schedule limits."
    ],
    checklist: [
      "Locate your current Policy Schedule or Declarations Page and verify spelling, vehicle VIN/registration, and dates.",
      "Confirm every regular household driver and primary vehicle use (personal, commute, business) is accurately disclosed.",
      "Check your country's mandatory third-party requirements through an official local authority (requires local confirmation).",
      "Save a digital copy of your insurance certificate offline for roadside access."
    ],
    keyTakeaways: [
      "Car insurance transfers catastrophic financial risk according to strict written terms, not blanket promises.",
      "Every policy consists of declarations/schedule, insuring agreement, exclusions, and policyholder conditions.",
      "Third-party liability protects others you injure or damage; own-vehicle cover is separate and optional in many regions.",
      "Accurate disclosure of drivers and vehicle use protects claim validity."
    ],
    quiz: [
      {
        question: "What does mandatory third-party liability insurance primarily cover?",
        options: [
          "Mechanical repairs to your own engine",
          "Injuries or property damage you cause to others in a covered incident",
          "Routine oil changes and brake pads",
          "Guaranteed replacement of your own car regardless of fault"
        ],
        correctOptionIndex: 1,
        explanation: "Third-party liability covers bodily injury or property damage you cause to other people or their property, not damage to your own vehicle."
      },
      {
        question: "Which document summarizes your specific limits, deductibles, vehicles, and policy dates?",
        options: [
          "A marketing brochure",
          "The Declarations Page or Policy Schedule",
          "A vehicle registration receipt only",
          "A repair shop estimate"
        ],
        correctOptionIndex: 1,
        explanation: "The Declarations Page (or Policy Schedule) lists the exact personalized terms, limits, vehicles, and drivers on your contract."
      },
      {
        question: "Why is 'full coverage' a misleading phrase when shopping for car insurance?",
        options: [
          "Because insurers never pay any claims",
          "Because every policy has specific coverage sections, caps, deductibles, and exclusions",
          "Because it only lasts 30 days",
          "Because it covers home damage automatically"
        ],
        correctOptionIndex: 1,
        explanation: "'Full coverage' is informal shorthand. Real protection depends on individual coverage lines, limits, deductibles, and exclusions."
      }
    ]
  },
  {
    id: 2,
    numberLabel: "Chapter 2",
    title: "Types of Coverage",
    subtitle: "Liability, collision, comprehensive, injury benefits, and optional add-ons",
    estimatedMinutes: 9,
    introduction: "Car insurance is built from modular coverage blocks. Some blocks protect other road users from financial harm you might cause, some protect you and your passengers, and others protect the physical vehicle you drive. Because insurers bundle and name these blocks differently across North America, Europe, Asia, the Middle East, and Oceania, knowing what each block actually covers lets you decode any quote without relying on marketing labels.",
    learningObjectives: [
      "Differentiate Bodily Injury Liability, Property Damage Liability, and Third-Party cover.",
      "Compare Collision (own-damage in a crash) against Comprehensive (theft, weather, fire, vandalism).",
      "Understand Personal Injury, Medical Payments, and Uninsured Motorist protections.",
      "Evaluate optional add-ons such as roadside assistance, rental reimbursement, and glass cover."
    ],
    mainSections: [
      {
        title: "2.1 Liability / Third-Party Protection",
        body: "Liability coverage is the foundation of motor insurance worldwide. It pays—up to your policy limit—when you are legally responsible for injuring another person (bodily injury) or damaging someone else's vehicle, fence, storefront, or public pole (property damage). It typically also funds legal defense costs if a third party sues you over a covered accident. Notice the critical vulnerability of choosing bare legal minimum limits: if a multi-vehicle crash causes 80,000 in damage and your property damage limit is 15,000, the remaining 65,000 becomes your personal legal exposure. Confirming adequate limits relative to local medical and vehicle repair costs is one of the highest-impact decisions a car owner makes."
      },
      {
        title: "2.2 Collision vs. Comprehensive (Own-Damage Protection)",
        body: "In North America, protection for your own car is commonly split into Collision and Comprehensive. Collision covers damage to your vehicle from hitting another car, a guardrail, a pothole, or rolling over—regardless of who was at fault, minus your deductible. Comprehensive (often called 'Other-Than-Collision') covers non-crash events: theft, fire, hail, flood, falling tree branches, animal strikes, and vandalism. In the UK, India, Pakistan, UAE, and Australia, 'Comprehensive' typically bundles both crash own-damage and theft/fire/weather together, contrasted with 'Third-Party Only' or 'Third-Party, Fire & Theft'. Always read which perils are included rather than relying on the word 'Comprehensive' alone."
      },
      {
        title: "2.3 Injury, Medical, and Uninsured Motorist Cover",
        body: "What happens if you or your passengers are injured, or if the driver who hits you has no insurance or flees the scene? Depending on region, policies offer Personal Injury Protection (PIP), Medical Payments (MedPay), Statutory Accident Benefits, or Personal Accident (PA) cover to assist with medical bills or specified disability benefits regardless of fault. Uninsured and Underinsured Motorist (UM/UIM) coverage steps in when an at-fault driver lacks insurance or carries limits too low to pay your covered injuries or property loss. Availability and mandatory status vary widely by jurisdiction and require local confirmation."
      },
      {
        title: "2.4 Practical Add-Ons: Roadside, Rental, Glass, and Gap",
        body: "Optional endorsements solve specific financial inconveniences. Roadside assistance covers towing, battery jump-starts, lockouts, and flat-tire help up to specified mileage or call caps. Rental reimbursement helps pay for a temporary replacement car while yours undergoes covered collision repairs (usually capped per day and per claim). Windscreen or glass endorsements may waive or lower the deductible for windshield chips and replacements. Finally, GAP (Guaranteed Asset Protection) or return-to-invoice cover addresses the shortfall if a financed or leased car is totaled and its market value is less than the remaining loan balance."
      }
    ],
    practicalExamples: [
      "Example A: Hail dents a car's hood and shatters the rear window while parked overnight. Collision does not apply because there was no crash; Comprehensive (or storm/natural-peril cover under a comprehensive package) is the coverage line that responds, subject to deductible and local terms.",
      "Example B: A driver with a 15-year-old car worth 2,500 carries a 1,000 deductible on optional own-damage cover costing 600 per year. Over two claim-free years they pay 1,200 to protect at most 1,500 net payout (2,500 minus 1,000 deductible). Dropping optional own-damage while keeping high liability limits may be worth evaluating—if the owner has savings to replace the older vehicle."
    ],
    terminology: [
      ["Bodily Injury Liability", "Covers medical bills, lost wages, and legal claims for people injured by your insured driving."],
      ["Property Damage Liability", "Covers repair or replacement of other people's vehicles and physical property you damage."],
      ["Collision / Accidental Damage", "Covers impact damage to your own vehicle from a crash or rollover."],
      ["IDV / Actual Cash Value (ACV)", "Market value benchmark (or Insured Declared Value in India) used to cap total-loss payouts rather than original purchase price."]
    ],
    commonMistakes: [
      "Assuming Collision covers theft or flood damage when those sit under Comprehensive / Fire & Theft.",
      "Carrying minimal liability limits to save a small monthly amount while leaving personal income exposed.",
      "Paying for rental car add-ons without checking the daily dollar cap and maximum days allowed.",
      "Confusing manufacturer warranty or GAP loan insurance with motor accident coverage."
    ],
    checklist: [
      "List every active coverage line on your policy and note whether it is Included, Excluded, or Missing.",
      "Verify your liability cap against modern vehicle prices and medical costs in your region.",
      "Check whether flood, hail, animal strike, and glass are included or subject to separate limits.",
      "If financing a newer vehicle, check whether loan balance exceeds current market value."
    ],
    keyTakeaways: [
      "Liability protects others and shields your personal finances from lawsuits; own-vehicle cover protects your car.",
      "North American policies split Collision and Comprehensive; many other markets combine them under Comprehensive packages.",
      "Injury and uninsured motorist protections guard against gaps caused by other irresponsible drivers.",
      "Evaluate add-ons by comparing annual cost against realistic out-of-pocket exposure."
    ],
    quiz: [
      {
        question: "Which coverage type typically applies when a parked car is stolen or damaged by hail?",
        options: [
          "Property Damage Liability",
          "Comprehensive / Other-Than-Collision",
          "Collision only",
          "Roadside Assistance"
        ],
        correctOptionIndex: 1,
        explanation: "Theft, fire, vandalism, and severe weather like hail fall under Comprehensive (or Third-Party Fire & Theft / Comprehensive package)."
      },
      {
        question: "Why can carrying only minimum statutory liability limits be risky?",
        options: [
          "You may personally owe any damages exceeding your policy's maximum limit",
          "It cancels your driver's license automatically",
          "It makes your deductible zero",
          "It doubles your vehicle resale value"
        ],
        correctOptionIndex: 0,
        explanation: "An insurer pays only up to the policy limit; costs above that limit can become the driver's personal responsibility."
      },
      {
        question: "What does Rental Reimbursement generally cover?",
        options: [
          "Buying a brand-new car after any ticket",
          "A temporary replacement vehicle up to daily/total caps while yours has covered repairs",
          "Vacation flights and hotels",
          "Routine tire rotation costs"
        ],
        correctOptionIndex: 1,
        explanation: "Rental reimbursement pays toward a substitute vehicle up to policy caps during covered collision or comprehensive repairs."
      }
    ]
  },
  {
    id: 3,
    numberLabel: "Chapter 3",
    title: "Premiums & Deductibles",
    subtitle: "How pricing works, true annualized cost, and balancing deductible risk",
    estimatedMinutes: 8,
    introduction: "Two numbers dominate nearly every car insurance decision: the premium you pay to stay insured, and the deductible (or excess) you pay when making an own-damage claim. Yet comparing quotes solely by monthly installment or headline deductible often misleads car owners. Administrative fees, installment surcharges, regional taxes, policy term length, and discounts all reshape the real total cost. Meanwhile, raising a deductible lowers your premium only up to a point—and only helps if you actually have that cash available when a crash occurs.",
    learningObjectives: [
      "Identify major underwriting factors that raise or lower car insurance premiums.",
      "Calculate true total cost across 6-month vs 12-month terms including taxes, fees, and discounts.",
      "Apply the deductible payout formula accurately to realistic repair scenarios.",
      "Choose a deductible aligned with your emergency savings rather than guesswork."
    ],
    mainSections: [
      {
        title: "3.1 What Drives Your Premium",
        body: "Insurers price policies based on expected claim cost. Key drivers include vehicle value, repair complexity (advanced sensors, cameras, and electric vehicle battery packs cost more to repair), theft rates for your model, local traffic density, annual mileage, driver age and experience, prior claims or violations, and your selected coverage limits. Some regions also restrict or prohibit certain rating factors by law, so rating rules vary locally and require local confirmation. Discounts—such as claims-free / No-Claims Bonus, multi-vehicle bundling, anti-theft alarms, or defensive driving courses—reduce base rates before taxes and policy fees are added."
      },
      {
        title: "3.2 Monthly vs. Annual Cost and Hidden Installment Fees",
        body: "A policy quoted at 110 per month is not automatically cheaper than one quoted at 1,240 per year. Monthly billing frequently includes installment fees or financing charges, and a 6-month policy can re-price twice a year rather than locking a rate for 12 months. When comparing quotes, always convert every offer into total cost over the term, true monthly equivalent, and true annual equivalent after accounting for discounts, policy origination fees, and regional insurance taxes."
      },
      {
        title: "3.3 How Deductibles / Excesses Work in Practice",
        body: "A deductible (called 'excess' in the UK, Australia, and several Commonwealth markets) is your share of a covered own-damage claim. Liability claims for damage you cause to others generally do not carry a deductible for you in most personal auto policies, though exceptions exist in certain commercial or specialized contracts. For own-damage claims, the core math is straightforward: Eligible Loss = min(Repair Cost, Coverage Limit); Insurer Payment = max(0, Eligible Loss - Deductible); Your Total Out-of-Pocket = Repair Cost - Insurer Payment. In markets with both compulsory and voluntary excesses (such as the UK or India), both add together on a claim."
      },
      {
        title: "3.4 Choosing the Right Deductible Level",
        body: "Raising your deductible from 250 to 1,000 reduces the insurer's exposure on small claims and usually lowers your premium. To test whether the upgrade makes financial sense, calculate the break-even timeline: divide the extra deductible risk (750) by the annual premium savings (for example, 150/year). That gives a 5-year break-even period. If you keep emergency cash ready and drive safely, a higher deductible can reduce long-term spend. If an unexpected 1,000 bill would force you into high-interest debt, a lower deductible protects cash-flow stability."
      }
    ],
    practicalExamples: [
      "Example A (Premium Math): Quote X advertises 105/month for 12 months plus a 40 policy fee and 8% tax. Annual base = 1,260; plus 40 fee = 1,300; plus 8% tax (104) = 1,404 total, or 117/month true equivalent. Quote Y is 1,340/year tax-inclusive with zero fees—76/year cheaper despite looking higher than '105/month'.",
      "Example B (Deductible Math): Covered repair = 3,400, policy limit = 25,000, deductible = 500. Eligible = min(3,400, 25,000) = 3,400. Insurer payment = max(0, 3,400 - 500) = 2,900. Customer pays 3,400 - 2,900 = 500. If repair were only 420, insurer payment = max(0, 420 - 500) = 0, so customer pays all 420."
    ],
    terminology: [
      ["Deductible / Excess", "The fixed amount subtracted from an eligible own-damage claim payout."],
      ["Compulsory vs. Voluntary Excess", "A mandatory minimum excess set by the insurer plus any extra voluntary excess chosen to lower the premium."],
      ["No-Claims Bonus (NCB) / Claim-Free Discount", "A cumulative percentage discount earned for claim-free policy years."],
      ["Installment Fee", "An extra charge added when paying monthly instead of paying the full term upfront."]
    ],
    commonMistakes: [
      "Comparing a 6-month quote directly against a 12-month quote without annualizing.",
      "Ignoring taxes, stamp duties, or installment charges when budgeting.",
      "Choosing a high deductible without having that amount saved in an emergency fund.",
      "Filing tiny claims barely above the deductible and losing a larger multi-year No-Claims Discount."
    ],
    checklist: [
      "Normalize every quote to total cost, monthly equivalent, and annual equivalent.",
      "Check whether discounts apply only to the first term or recur on renewal.",
      "Test your deductible against an emergency cash reserve—could you pay it tomorrow?",
      "Use InsureWise's Premium and Deductible Calculators before locking in a quote."
    ],
    keyTakeaways: [
      "True cost includes base rate, term length, discounts, policy fees, and taxes.",
      "Eligible payout equals min(repair cost, coverage limit) minus deductible, floored at zero.",
      "Higher deductibles lower premiums by shifting small-claim risk back to you.",
      "Break-even analysis helps decide whether a higher deductible saves money over time."
    ],
    quiz: [
      {
        question: "If repair cost is 1,800, coverage limit is 10,000, and deductible is 600, what is the insurer payment under the standard formula?",
        options: ["600", "1,200", "1,800", "0"],
        correctOptionIndex: 1,
        explanation: "Eligible = min(1,800, 10,000) = 1,800. Insurer payment = max(0, 1,800 - 600) = 1,200."
      },
      {
        question: "Why can a monthly installment plan cost more than paying annually?",
        options: [
          "Monthly billing often adds installment or financing fees",
          "Monthly policies double your coverage limit",
          "Annual policies waive all traffic fines",
          "Monthly billing eliminates deductibles"
        ],
        correctOptionIndex: 0,
        explanation: "Many insurers apply administrative or installment surcharges to monthly payment schedules."
      },
      {
        question: "What happens if a covered repair costs 400 and your deductible is 500?",
        options: [
          "The insurer pays 400 and refunds 100",
          "The insurer pays 0 and you pay the 400 repair yourself",
          "The insurer splits it 50/50",
          "Your deductible drops to 0 next month"
        ],
        correctOptionIndex: 1,
        explanation: "max(0, 400 - 500) = 0, so the loss stays entirely within your deductible."
      }
    ]
  },
  {
    id: 4,
    numberLabel: "Chapter 4",
    title: "How to Compare Policies",
    subtitle: "Apples-to-apples evaluation, priority weighting, and spotting coverage gaps",
    estimatedMinutes: 9,
    introduction: "Shopping for car insurance often feels confusing because insurers rarely format quotes the same way. Insurer A highlights a low monthly teaser rate while quietly setting a 1,500 deductible and minimal liability caps. Insurer B charges slightly more upfront but includes higher liability protection, roadside assistance, and lower glass deductibles. Fair comparison requires standardizing limits, deductibles, term length, and exclusions side by side—then weighing the trade-offs against your own financial priorities.",
    learningObjectives: [
      "Standardize competing quotes to equal term lengths, coverage limits, and deductibles.",
      "Identify missing information and vague exclusions before buying a policy.",
      "Use priority weighting to balance price, liability protection, deductible exposure, and extras.",
      "Understand why the cheapest quote is never automatically the 'best' or 'safest' option."
    ],
    mainSections: [
      {
        title: "4.1 Apples-to-Apples Quote Alignment",
        body: "Before comparing price, line up the core specifications of each quote on one grid: insurer name, term duration (6 vs 12 months), annualized cost, deductible/excess, liability limits, collision/own-damage status, comprehensive status, personal injury/medical cover, uninsured motorist protection, roadside assistance, rental car reimbursement, and glass cover. Whenever one quote marks a protection 'Not included' or leaves a limit blank, you have uncovered an apples-to-oranges difference—not a pure discount."
      },
      {
        title: "4.2 Spotting Hidden Gaps and Missing Details",
        body: "Marketing summaries often omit crucial restrictions. Watch for sub-limits (for example, towing capped at 15 miles or 75 per event), named-driver-only rules, higher deductibles for young drivers or glass claims, and depreciation clauses that pay reduced amounts for OEM vs aftermarket parts. If a quote sheet does not clearly state the deductible, liability cap, or key exclusions, mark that field as Missing Information and request the full schedule or Product Disclosure Statement before committing."
      },
      {
        title: "4.3 Priority Weighting Without Price Bias",
        body: "There is no single universally 'best' policy for every driver. A commuter with an older paid-off sedan and strong emergency savings may prioritize high liability limits and lower annual cost while accepting a higher deductible. A family financing a newer SUV for long highway trips may prioritize low deductibles, uninsured motorist protection, and rental car coverage. Assigning explicit priority weights (Cost vs Liability vs Deductible vs Extras) forces conscious trade-offs instead of letting price alone drive a high-risk decision."
      },
      {
        title: "4.4 Reading Trade-Offs Clearly",
        body: "Every price difference reflects a risk transfer trade-off. Saving 200 per year by dropping uninsured motorist coverage or doubling your deductible saves cash only if no relevant incident occurs; if one occurs, out-of-pocket costs can wipe out several years of savings. Good comparison tools explain what each choice gains and gives up, leaving the final judgment in your hands."
      }
    ],
    practicalExamples: [
      "Example A: Policy 1 costs 1,180/year with a 1,500 deductible, 25,000 liability limit, and no rental or uninsured motorist cover. Policy 2 costs 1,360/year with a 500 deductible, 100,000 liability limit, and uninsured motorist + rental included. For 15/month extra, Policy 2 cuts deductible exposure by 1,000 and quadruples liability protection.",
      "Example B: Policy 3 looks cheapest at 980/year, but leaves Liability Limit and Exclusions blank on the summary quote. Marking those fields as 'Missing Info' prompts you to ask whether the quote excludes commuting or carries a 2,000 special excess."
    ],
    terminology: [
      ["Sub-limit", "A smaller dollar cap within a coverage section, such as maximum daily rental allowance."],
      ["Agency vs. Non-Agency Repair", "Common in UAE and parts of Asia/Middle East—whether repairs happen at the manufacturer dealer or an approved independent workshop."],
      ["OEM vs. Aftermarket Parts", "Original manufacturer parts versus third-party replacement parts specified in repair clauses."],
      ["Zero-Depreciation Add-On", "Common in India—waives standard part depreciation deductions during covered own-damage claims."]
    ],
    commonMistakes: [
      "Picking the lowest price without noticing a halved liability limit or doubled deductible.",
      "Leaving exclusions unread until after an accident happens.",
      "Comparing quotes built on different mileage or driver histories.",
      "Trusting verbal assurances from an agent without getting the endorsement in writing."
    ],
    checklist: [
      "Enter at least 2–3 quotes into InsureWise's Comparison Tool using the same vehicle and driver assumptions.",
      "Highlight every row where one policy says Missing or Not Included.",
      "Adjust your priority sliders (Cost, Liability, Deductible, Extras) to match your real household risk tolerance.",
      "Read the Exclusions to Review list and confirm unclear points directly with the insurer."
    ],
    keyTakeaways: [
      "Standardize duration, limits, and deductibles before judging any price difference.",
      "Missing details are warning flags to verify before paying.",
      "Never declare a policy 'best' or 'safest' on price alone—evaluate explicit trade-offs.",
      "Saved comparisons let you revisit quotes calmly without sales pressure."
    ],
    quiz: [
      {
        question: "When two policies differ by 150/year in premium, what should you check first?",
        options: [
          "The color of the insurer's logo",
          "Differences in term length, liability limits, deductibles, included protections, and exclusions",
          "Only the first month's promotional bill",
          "Whether the agent works weekends"
        ],
        correctOptionIndex: 1,
        explanation: "Price differences usually reflect differences in limits, deductibles, term length, or excluded coverages."
      },
      {
        question: "What should you do if a quote omits the deductible or liability limit?",
        options: [
          "Assume the deductible is zero",
          "Flag it as missing information and verify the written policy schedule before buying",
          "Ignore it because all insurers use identical limits",
          "Only check after filing a claim"
        ],
        correctOptionIndex: 1,
        explanation: "Unconfirmed limits or deductibles create hidden risk and must be verified in writing."
      },
      {
        question: "Why does InsureWise avoid labeling the cheapest quote as 'best'?",
        options: [
          "Because cheap quotes often involve trade-offs such as higher deductibles or lower protection limits",
          "Because premiums cannot be entered in decimals",
          "Because every country bans discounts",
          "Because insurers never charge different prices"
        ],
        correctOptionIndex: 0,
        explanation: "A lower premium can trade away crucial liability limits or raise out-of-pocket deductibles."
      }
    ]
  },
  {
    id: 5,
    numberLabel: "Chapter 5",
    title: "Claims & Accident Procedures",
    subtitle: "Roadside safety, evidence gathering, police reports, and insurer follow-through",
    estimatedMinutes: 9,
    introduction: "An accident is stressful, noisy, and disorienting—precisely the worst moment to rely on memory alone. Knowing a calm, repeatable sequence protects physical safety first, preserves objective facts before vehicles move or weather changes, and helps you prepare clean documentation for your insurer. Remember that an educational app can organize your preparation, but actual claims must always be submitted directly through your insurer's official reporting channel and verified against local police and traffic rules.",
    learningObjectives: [
      "Prioritize immediate roadside safety and emergency medical response after an incident.",
      "Capture structured scene facts, vehicle positions, witness contacts, and damage photos.",
      "Understand how police/incident reports and insurer claim numbers interact.",
      "Avoid common roadside mistakes such as admitting legal fault prematurely."
    ],
    mainSections: [
      {
        title: "5.1 Immediate Safety First",
        body: "Before taking a single photo or checking bumper scratches, protect human life. Check yourself and passengers for injuries, switch on hazard lights, and—if the vehicle is drivable and local rules permit moving minor collisions out of live traffic—relocate to a safe shoulder or parking area. Set out warning triangles or wear high-visibility vests where required locally. Call emergency medical or police services immediately if anyone is injured, if vehicles block active lanes, if a driver appears impaired, or if local law requires police attendance (rules vary by jurisdiction and require local confirmation)."
      },
      {
        title: "5.2 Documenting Facts Without Speculation",
        body: "Stick strictly to observable facts: exact date, time, street/intersection, weather, traffic signals, and visible damage. Exchange names, contact numbers, driver's license details where customary, license plates, vehicle makes/models, and insurance company/policy numbers. Photograph wide angles showing vehicle positions relative to lane markings and traffic signs, plus close-ups of all four corners of every vehicle involved. If independent witnesses stopped, ask politely for their name and phone number—neutral witness statements often resolve disputed right-of-way claims."
      },
      {
        title: "5.3 Police Reports, Adjusters, and Repair Estimates",
        body: "When police attend or you file a station/online report (such as a police accident report in the UAE, US/Canada crash report, or UK/India incident reference), record the report number and officer/station details. Notify your insurer promptly through their official hotline, portal, or app—delayed notice can violate policy conditions. Your insurer assigns a claim reference and adjuster or surveyor to inspect damage. Keep every receipt for towing, emergency storage, medical visits, and temporary transport in one organized folder."
      },
      {
        title: "5.4 What Not to Say or Sign Roadside",
        body: "Be courteous and check on everyone's wellbeing, but avoid speculating about speed, blaming yourself, or signing informal cash-settlement waivers at the roadside. Shock and incomplete visibility often hide who had the right of way or whether underlying frame damage exists beneath a clean-looking bumper. Let factual photos, official reports, and your insurer's investigation establish liability."
      }
    ],
    practicalExamples: [
      "Example A: After a low-speed intersection bump, both drivers say 'it's fine' and drive off without exchanging details or photos. Two days later, the other driver reports hidden trunk sensor damage and claims you backed into them. Without scene photos or witness info, disputing the version of events is far harder.",
      "Example B: A driver uses InsureWise's Claim Preparation Assistant right after moving to safety: checking off injuries, logging exact street cross-names, attaching 6 wide and close-up photos, noting one bystander's phone number, and exporting a clean PDF summary to reference when calling the insurer's official claims line."
    ],
    terminology: [
      ["First Notice of Loss (FNOL)", "Your initial official report to the insurer notifying them an incident occurred."],
      ["Claims Adjuster / Surveyor", "The insurer-assigned specialist who inspects damage, reviews facts, and evaluates coverage."],
      ["Subrogation", "The insurer's right, after paying your claim, to pursue recovery from an at-fault third party or their insurer."],
      ["Total Loss / Write-Off", "When repair cost plus salvage exceeds a threshold percentage of the car's market value."]
    ],
    commonMistakes: [
      "Taking only tight close-up dent photos without wide shots showing traffic lanes and intersection context.",
      "Waiting weeks to notify the insurer after an incident.",
      "Paying cash to another driver at the roadside without an official receipt or written release.",
      "Leaving personal belongings or dashcam memory cards unprotected before a car is towed."
    ],
    checklist: [
      "Verify everyone is safe and contact emergency services if anyone is hurt or traffic is hazardous.",
      "Capture wide scene photos, license plates, damage close-ups, and weather/road signs.",
      "Collect other driver details, insurance info, witness contacts, and any police report number.",
      "Report promptly to your insurer through their official channel—never rely on unverified third parties."
    ],
    keyTakeaways: [
      "Human safety always comes before photos or paperwork.",
      "Wide-angle plus close-up photos and witness contacts provide objective clarity later.",
      "Prompt official reporting preserves your rights under policy conditions.",
      "Avoid informal roadside blame or cash settlements without proper documentation."
    ],
    quiz: [
      {
        question: "What should be your very first priority immediately after a road collision?",
        options: [
          "Arguing over who had the green light",
          "Checking for injuries and moving to a safe area if possible",
          "Searching online for aftermarket bumper prices",
          "Posting photos on social media"
        ],
        correctOptionIndex: 1,
        explanation: "Physical safety and emergency medical attention always come before evidence collection or repairs."
      },
      {
        question: "Why are wide-angle scene photos just as important as close-up damage photos?",
        options: [
          "They make the car look cleaner",
          "They show lane markings, traffic signs, and vehicle positions in context",
          "They replace the need for a driver's license",
          "They guarantee zero deductible"
        ],
        correctOptionIndex: 1,
        explanation: "Context shots clarify lane placement, signage, and angles of impact alongside close-up damage."
      },
      {
        question: "Does InsureWise's Claim Preparation Assistant submit your claim to an insurer?",
        options: [
          "Yes, automatically via satellite",
          "No—it organizes your checklist and PDF summary locally for you to submit via your insurer's official channel",
          "Only on weekends",
          "Yes, if you attach two photos"
        ],
        correctOptionIndex: 1,
        explanation: "InsureWise is an independent organizational tool and never auto-submits claims."
      }
    ]
  },
  {
    id: 6,
    numberLabel: "Chapter 6",
    title: "Exclusions, Fraud & Policy Mistakes",
    subtitle: "Common exclusions, misrepresentation risks, and avoiding claim denials",
    estimatedMinutes: 8,
    introduction: "Most disputes between policyholders and insurers do not arise from math errors—they arise from exclusions and undisclosed material facts. An exclusion is a specific scenario your contract refuses to cover, even if you carry comprehensive protection. Meanwhile, inaccurate applications, unlicensed drivers, commercial delivery use on a personal policy, or exaggerated repair invoices can void coverage entirely. Learning where boundaries sit keeps your policy trustworthy when you need it most.",
    learningObjectives: [
      "Recognize standard exclusions found in most personal car insurance policies.",
      "Understand material misrepresentation vs honest administrative errors.",
      "Identify fraud warning signs—both staged accidents and inflated claim pitfalls.",
      "Audit your current driving habits against policy conditions."
    ],
    mainSections: [
      {
        title: "6.1 Standard Exclusions Every Driver Should Know",
        body: "Personal motor policies almost universally exclude intentional damage, racing or track-day events, driving under the influence of alcohol or impairing substances, driving without a valid license, normal mechanical wear and tear, and unapproved commercial use such as paid courier delivery or ridesharing without an appropriate endorsement. Flood or off-road exclusions also appear in specific markets (for example, driving off paved roads into desert dunes or floodwaters deliberately). Always check your policy's Exclusions section rather than assuming coverage applies everywhere."
      },
      {
        title: "6.2 Material Misrepresentation and Undisclosed Changes",
        body: "Insurers rely on 'utmost good faith' or accurate risk disclosure when issuing a policy. 'Fronting'—listing an older relative as the primary driver when a younger driver actually uses the car daily—or falsely claiming the car is parked in a low-theft rural postcode are classic misrepresentation traps. During a major claim, investigators routinely check work addresses, toll records, and primary usage. Misrepresentation can lead to denied claims, rescinded policies, or reduced payouts proportional to the underpaid premium depending on local law."
      },
      {
        title: "6.3 Protecting Yourself Against Insurance Fraud",
        body: "Fraud raises premiums for everyone and carries severe legal penalties. On the road, watch for 'crash-for-cash' scams where a driver abruptly brake-checks you or waves you into a lane and then accelerates to stage a collision. A dashcam, calm scene photography, and insisting on official police/insurer reporting protect you against fabricated passenger injury claims. On the flip side, never let a repair shop suggest 'padding' an invoice to absorb your deductible—inflating claim figures is insurance fraud."
      },
      {
        title: "6.4 Keeping Modifications and Commercial Use Disclosed",
        body: "Performance engine tuning, suspension lifts, custom wheels, or commercial signage can change vehicle risk or replacement cost. Likewise, switching from commuting to part-time food delivery or rideshare driving changes the risk profile. A five-minute endorsement call before making changes costs far less than a rejected claim afterward."
      }
    ],
    practicalExamples: [
      "Example A: A driver starts weekend food delivery using a personal-only policy. During a delivery drop-off, they scrape a parked car. Because commercial delivery was excluded without a business/rideshare endorsement, the insurer denies coverage for the trip.",
      "Example B: A policyholder installs expensive custom alloy wheels and stereo gear without notifying the insurer. After theft, the policy pays only standard factory wheel value because custom equipment was unscheduled."
    ],
    terminology: [
      ["Exclusion", "A condition, peril, or use specifically carved out as not covered under the policy."],
      ["Material Misrepresentation", "Providing false or omitted facts significant enough to alter whether or how the insurer priced the policy."],
      ["Fronting", "Falsely naming a lower-risk person as the main driver to obtain a cheaper premium for the actual primary driver."],
      ["Commercial / Rideshare Endorsement", "An add-on extending coverage to paid passenger or delivery trips."]
    ],
    commonMistakes: [
      "Assuming personal insurance covers paid delivery apps or ridesharing automatically.",
      "Leaving an older parent listed as the primary driver on a car you drive full time.",
      "Ignoring policy renewal notices when driving license status or vehicle modifications change.",
      "Accepting repair-shop offers to 'hide' your deductible inside an inflated estimate."
    ],
    checklist: [
      "Read the Exclusions page of your current policy and note any driving uses that might conflict.",
      "Confirm primary driver, garaging address, and mileage band are accurate.",
      "Declare aftermarket modifications or rideshare/delivery work before operating.",
      "Never inflate or alter damage details on any claim report."
    ],
    keyTakeaways: [
      "Exclusions define where coverage stops—read them before an incident, not after.",
      "Honest disclosure of primary drivers, garaging, and business/delivery use protects claim validity.",
      "Padding repair invoices or staging losses is illegal insurance fraud.",
      "Dashcams and factual scene notes help defend against staged-accident scams."
    ],
    quiz: [
      {
        question: "What is 'fronting' in car insurance?",
        options: [
          "Parking your car facing forward",
          "Falsely listing a lower-risk driver as the main user when someone else actually drives the car primarily",
          "Buying glass coverage early",
          "Paying your annual bill upfront"
        ],
        correctOptionIndex: 1,
        explanation: "Fronting misrepresents the true primary driver and can lead to claim denial or policy cancellation."
      },
      {
        question: "If a personal-only policyholder starts paid courier deliveries without notifying their insurer, what is the risk?",
        options: [
          "Automatic 50% discount",
          "Claims occurring during commercial delivery trips may be excluded and denied",
          "Double liability limits",
          "Free roadside towing forever"
        ],
        correctOptionIndex: 1,
        explanation: "Commercial delivery is typically excluded under standard personal policies unless endorsed."
      },
      {
        question: "Why should you refuse if a workshop offers to inflate a repair bill to 'cover your deductible'?",
        options: [
          "It speeds up approval",
          "Misstating claim costs to an insurer is fraud and can void your claim or trigger legal consequences",
          "It increases your No-Claims Bonus",
          "It lowers your taxes"
        ],
        correctOptionIndex: 1,
        explanation: "Exaggerating or falsifying claim invoices is insurance fraud."
      }
    ]
  },
  {
    id: 7,
    numberLabel: "Chapter 7",
    title: "Financial Protection & Smart Planning",
    subtitle: "Total cost of ownership, emergency funds, and avoiding over- or under-insuring",
    estimatedMinutes: 8,
    introduction: "Car insurance does not live in isolation from the rest of your household budget. Fuel, routine servicing, tires, parking, tolls, registration, depreciation, and loan payments compete for the same monthly cash flow. Smart financial planning connects insurance choices with emergency reserves: protecting yourself against catastrophic losses you cannot absorb, while avoiding unnecessary over-insurance or high-interest debt caused by under-budgeted deductibles.",
    learningObjectives: [
      "Integrate insurance premiums into total monthly vehicle ownership costs.",
      "Build a deductible emergency buffer so higher deductibles don't create financial strain.",
      "Distinguish catastrophic risks (severe injury liability) from manageable risks (minor cosmetic scuffs).",
      "Identify legitimate ways to reduce total insurance cost without gutting vital protection."
    ],
    mainSections: [
      {
        title: "7.1 Total Cost of Vehicle Ownership",
        body: "Drivers often budget only for a car payment and fuel, treating annual insurance renewals as an ambush. Mapping monthly insurance alongside fuel, scheduled maintenance, parking, and tolls reveals your true vehicle running cost. If insurance rises sharply at renewal, seeing the entire vehicle budget helps you decide whether to re-shop policies, adjust deductibles, eliminate overlapping add-ons (like roadside cover already provided by an auto club or bank card), or reconsider vehicle choice on your next purchase."
      },
      {
        title: "7.2 Catastrophic vs. Manageable Financial Risk",
        body: "The core rule of smart insurance planning is simple: insure heavily against catastrophic losses that could ruin your finances, and self-insure smaller losses you can pay out of savings. A multi-car injury lawsuit or total theft of a newer financed car is catastrophic; a 300 door dent or towing fee is manageable if you maintain a modest car emergency reserve. Never slash liability limits to save 10 per month while spending that savings on low-impact extras."
      },
      {
        title: "7.3 The Deductible Emergency Buffer",
        body: "Before raising your deductible to capture lower premiums, set aside the full deductible amount in an accessible savings account. If your deductible is 1,000, keep 1,000 earmarked as your 'self-insured layer'. Once that buffer exists, raising a deductible from 250 to 1,000 becomes a calculated financial trade-off rather than a gamble."
      },
      {
        title: "7.4 Responsible Ways to Optimize Premiums",
        body: "Legitimate cost optimization focuses on risk reduction and clean comparisons: comparing 3–4 standardized quotes at least 21–30 days before renewal, verifying accurate annual mileage (low-mileage drivers sometimes qualify for reduced tiers), removing duplicate roadside or rental cover, bundling where genuine discounts exist, and maintaining a continuous claims-free record without policy lapses. Avoid cutting coverage blindly without reading what protection disappears."
      }
    ],
    practicalExamples: [
      "Example A: A household spends 140/month on insurance, 180 on fuel, 75 on maintenance reserve, and 45 on parking—440/month total vehicle cost (5,280/year). Insurance represents 31.8% of running costs. Seeing this full picture encourages setting aside 140/month in a sinking fund for annual lump-sum payment, avoiding 90/year in monthly installment fees.",
      "Example B: A driver compares keeping collision on a 16-year-old car worth 2,000 with a 1,000 deductible at 450/year vs keeping high liability limits and banking the 450/year into a replacement fund. After two years, they hold 900 toward any repair or next vehicle."
    ],
    terminology: [
      ["Self-Insurance", "Deliberately retaining smaller, affordable financial risks through personal savings instead of paying an insurer to cover them."],
      ["Sinking Fund", "Setting aside a small monthly amount into savings to pay large annual bills (like annual insurance renewals) without installment fees."],
      ["Policy Lapse", "An uninsured gap between expiration and renewal, which often triggers higher future premiums."],
      ["Total Cost of Ownership (TCO)", "Combined cost of owning and operating a vehicle, including insurance, fuel, maintenance, taxes, and fees."]
    ],
    commonMistakes: [
      "Slashing third-party liability limits to reduce premiums while keeping low deductibles or cosmetic add-ons.",
      "Letting a policy lapse for a few days—creating legal exposure and higher re-entry rates.",
      "Paying for duplicate roadside assistance across insurer, manufacturer warranty, and auto club.",
      "Treating an annual renewal bill as a surprise rather than saving monthly."
    ],
    checklist: [
      "Enter your current monthly vehicle expenses into InsureWise's Insurance Budget Planner.",
      "Check whether your emergency savings covers at least one full policy deductible.",
      "Audit for duplicate add-ons (roadside, rental, travel medical) you already hold elsewhere.",
      "Create a monthly sinking fund transfer if paying annually saves installment fees."
    ],
    keyTakeaways: [
      "Prioritize protecting against catastrophic liability and major loss over minor conveniences.",
      "A funded deductible buffer unlocks lower-premium higher-deductible options safely.",
      "Monthly sinking funds eliminate installment surcharges while smoothing cash flow.",
      "Continuous coverage without lapses preserves discounts and legal compliance."
    ],
    quiz: [
      {
        question: "Which risk should generally have the highest protection priority in a motor budget?",
        options: [
          "Small windshield wiper wear",
          "Catastrophic third-party injury and property liability",
          "Car wash expenses",
          "Key fob battery replacement"
        ],
        correctOptionIndex: 1,
        explanation: "Severe injury or multi-vehicle property claims can cause life-altering debt far exceeding personal savings."
      },
      {
        question: "What is the purpose of a 'deductible emergency buffer'?",
        options: [
          "To eliminate all traffic tickets",
          "To ensure you can comfortably pay your chosen deductible in cash if a claim occurs",
          "To replace third-party liability",
          "To avoid registering your car"
        ],
        correctOptionIndex: 1,
        explanation: "Holding your deductible amount in savings prevents an accident from forcing high-interest borrowing."
      },
      {
        question: "Why can setting aside a monthly sinking fund to pay annually save money?",
        options: [
          "It avoids monthly installment fees charged by some insurers",
          "It doubles your car's horsepower",
          "It makes claims tax-exempt everywhere",
          "It guarantees zero rate increases forever"
        ],
        correctOptionIndex: 0,
        explanation: "Paying annually upfront frequently avoids monthly installment or financing surcharges."
      }
    ]
  },
  {
    id: 8,
    numberLabel: "Chapter 8",
    title: "Renewals, Documentation & Long-Term Protection",
    subtitle: "Renewal checklists, organizing certificates, and tracking key dates",
    estimatedMinutes: 8,
    introduction: "Insurance protection does not end once you buy a policy. Every renewal cycle brings potential rate increases, quiet wording changes, or life changes—such as a teenager getting licensed, a new commute, or paying off a car loan. Keeping your policy documents, payment receipts, No-Claims Discount proofs, and renewal reminders organized locally prevents accidental coverage lapses and empowers calm, early comparison shopping weeks before your policy expires.",
    learningObjectives: [
      "Run a structured 30-day pre-renewal review before automatic renewal locks in.",
      "Organize essential motor documents: schedules, certificates, receipts, estimates, and claim correspondence.",
      "Protect No-Claims Discount / claim-free proof when switching insurers or moving.",
      "Set recurring reminders for renewals, policy reviews, and payment due dates."
    ],
    mainSections: [
      {
        title: "8.1 Why Auto-Renewal Deserves a 30-Day Checkup",
        body: "Many insurers send renewal notices 21 to 45 days before expiration and automatically renew policies unless you cancel or modify terms. While auto-renewal prevents accidental uninsured driving, passively accepting it can leave you paying steadily rising renewal rates or outdated terms. A quick annual review 30 days early gives you enough lead time to compare competing quotes, verify vehicle valuation/IDV, confirm driver records, and update mileage."
      },
      {
        title: "8.2 Building a Clean Local Document Archive",
        body: "During a roadside stop, loan refinance, vehicle sale, or claim dispute, searching scattered emails wastes precious time. Maintain a structured archive containing: (1) Current Policy Schedule / Declarations Page, (2) Statutory Certificate or Insurance ID Card, (3) Renewal Notices from prior years, (4) Payment Receipts showing continuous coverage, (5) Claim correspondence and repair estimates, and (6) No-Claims Bonus / Certificate of Currency letters when switching insurers. Keeping local copies stored securely on your device ensures availability even without cellular signal."
      },
      {
        title: "8.3 Switching Insurers Without Creating a Coverage Gap",
        body: "If you switch insurers at renewal, never leave even a single midnight-to-noon gap between the old policy ending and the new policy starting. Confirm the exact expiration hour (often 12:01 AM or 11:59 PM local time depending on contract wording), bind the new policy first, save the new certificate, and cancel auto-renewal on the outgoing policy in writing—keeping the cancellation confirmation receipt."
      },
      {
        title: "8.4 Long-Term Habit: Annual Protection Audit",
        body: "Set two recurring reminders: one 30 days before renewal to shop and review coverages, and one on your payment/renewal date to confirm the new certificate is active and archived. Over five to ten years of car ownership, these simple administrative habits protect your claim-free record, eliminate late fees, and keep your coverage aligned with your real life."
      }
    ],
    practicalExamples: [
      "Example A: A policyholder receives a renewal notice showing a 22% price jump. Because they set a 30-day reminder in InsureWise, they pull their archived Policy Schedule, enter two competing quotes in the Comparison Tool, confirm identical liability and deductible terms, and switch smoothly with zero coverage gap.",
      "Example B: When selling a car or moving countries, having archived NCB / Certificate of Currency letters and payment receipts makes proving years of claim-free driving dramatically easier (subject to receiving insurer rules)."
    ],
    terminology: [
      ["Renewal Notice", "The advance notice showing proposed next-term premium, limits, and auto-renewal instructions."],
      ["Grace Period", "A limited post-due window offered on some policies for late payment—never guaranteed and varies locally."],
      ["Certificate of Currency / NCB Proof", "Official insurer confirmation of active coverage or claim-free years."],
      ["Binder / Cover Note", "Temporary proof of insurance issued while final policy documents are processed."]
    ],
    commonMistakes: [
      "Waiting until the final day before expiration to compare renewal quotes.",
      "Forgetting to cancel auto-renewal in writing after switching to a new insurer, causing double billing.",
      "Discarding old claim letters or NCB proof before the new insurer confirms discount verification.",
      "Relying solely on an insurer's web portal without keeping an offline local copy."
    ],
    checklist: [
      "Set a 30-day pre-renewal reminder and a renewal-day verification reminder in InsureWise.",
      "Upload or attach your current Policy Schedule, Certificate, and latest Receipt into the Document Organizer.",
      "Verify your vehicle mileage, drivers, and address before every renewal.",
      "When switching insurers, overlap-check effective timestamps and save written cancellation proof."
    ],
    keyTakeaways: [
      "Reviewing renewals 30 days early gives you leverage to compare without rushing.",
      "Offline local document storage ensures certificates and receipts are always accessible.",
      "Prevent coverage lapses by confirming exact start/end times whenever switching insurers.",
      "Recurring reminders turn smart insurance management into an effortless yearly routine."
    ],
    quiz: [
      {
        question: "When is the ideal time to review your renewal notice and compare alternative quotes?",
        options: [
          "One week after your policy expires",
          "About 21 to 30 days before the renewal date",
          "Only after an accident occurs",
          "Never, if auto-renewal is enabled"
        ],
        correctOptionIndex: 1,
        explanation: "Reviewing 21–30 days early avoids rushed decisions and helps avoid last-minute coverage gaps."
      },
      {
        question: "If you switch insurers at renewal, what important step prevents double billing?",
        options: [
          "Ignore emails from the old insurer",
          "Cancel auto-renewal on the outgoing policy in writing and save confirmation after the new policy is active",
          "Delete your bank app",
          "Change your license plate"
        ],
        correctOptionIndex: 1,
        explanation: "Always confirm the new policy is bound and cancel auto-renewal with the previous insurer in writing."
      },
      {
        question: "Why keep local offline copies of your insurance certificate and receipts?",
        options: [
          "So you can access proof roadside or during emergencies even with poor mobile connectivity",
          "Because it reduces fuel consumption",
          "Because offline PDFs increase your credit score",
          "To replace vehicle registration plates"
        ],
        correctOptionIndex: 0,
        explanation: "Local copies remain accessible during roadside stops, travel, or insurer portal outages."
      }
    ]
  }
];

export function chapterById(id) {
  return CHAPTERS.find((c) => c.id === Number(id)) || CHAPTERS[0];
}
