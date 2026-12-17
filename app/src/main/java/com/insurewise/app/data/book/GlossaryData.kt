package com.insurewise.app.data.book

import com.insurewise.app.domain.model.GlossaryTerm

object GlossaryCatalog {
    val terms: List<GlossaryTerm> = listOf(
        GlossaryTerm(
            id = "premium",
            term = "Premium",
            category = "Pricing",
            simpleDefinition = "The price you pay to an insurer—monthly, semi-annually, or annually—to keep your policy active.",
            example = "Paying $1,200 per year or $108 per month for your auto policy.",
            whyItMatters = "A lower premium can reflect discounts or higher deductibles/lower limits; always inspect total cost plus coverage.",
            countryVariations = "Taxes, levies, and stamp duties added on top of base premiums vary by jurisdiction and require local confirmation."
        ),
        GlossaryTerm(
            id = "deductible_excess",
            term = "Deductible / Excess",
            category = "Claims & Cost",
            simpleDefinition = "The fixed amount you pay out of pocket toward a covered own-damage claim before the insurer pays the remainder.",
            example = "On a 2,000 covered repair with a 500 deductible, you pay 500 and the insurer evaluates up to 1,500.",
            whyItMatters = "Choosing a deductible above your emergency cash reserve can leave you unable to afford repairs after an accident.",
            countryVariations = "Called 'Deductible' in the US and Canada; called 'Excess' (often split into Compulsory + Voluntary) in the UK, Australia, and India."
        ),
        GlossaryTerm(
            id = "liability",
            term = "Liability / Third-Party Coverage",
            category = "Core Coverage",
            simpleDefinition = "Pays for injuries to other people or damage to others' property when you are legally responsible for a crash.",
            example = "If you rear-end another vehicle and damage a traffic pole, liability pays the other party's repairs up to your limit.",
            whyItMatters = "Minimum limits can be exhausted quickly in multi-car or injury crashes, leaving personal income exposed.",
            countryVariations = "Mandatory minimum structures differ across US states, Canadian provinces, UK, Australia (CTP), India (TP), Pakistan, and UAE (requires local confirmation)."
        ),
        GlossaryTerm(
            id = "collision",
            term = "Collision Coverage",
            category = "Own Vehicle",
            simpleDefinition = "Helps repair or replace your own vehicle after a crash with another car, object, or rollover.",
            example = "Skidding on wet pavement into a guardrail causes 3,500 bumper and radiator damage to your car.",
            whyItMatters = "Without collision or comprehensive own-damage cover, you bear 100% of your own repair bill if you are at fault.",
            countryVariations = "Separate line in US/Canada ('Collision'); commonly bundled inside 'Comprehensive' or 'Own Damage' in UK, India, Pakistan, UAE, and Australia."
        ),
        GlossaryTerm(
            id = "comprehensive",
            term = "Comprehensive Coverage",
            category = "Own Vehicle",
            simpleDefinition = "Protects your vehicle from non-crash perils (theft, fire, hail, flood, vandalism) — or full own-damage plus third-party outside North America.",
            example = "A falling tree branch damages your windshield and roof during a storm.",
            whyItMatters = "Word meaning shifts by country, so always read the exact list of covered perils.",
            countryVariations = "US/Canada: 'Other-Than-Collision' only. UK/AU/IN/PK/AE: usually means full package covering both crash own-damage and theft/weather."
        ),
        GlossaryTerm(
            id = "pip_medpay",
            term = "Personal Injury / MedPay / PA",
            category = "Injury",
            simpleDefinition = "Helps pay medical bills, accidental death, or specified injury benefits for you and passengers regardless of fault.",
            example = "Ambulance and hospital emergency evaluation after a collision.",
            whyItMatters = "Bridges immediate medical costs while fault investigations or health deductibles are sorted out.",
            countryVariations = "Called PIP/MedPay in US, Statutory Accident Benefits in Canada, Personal Accident (PA) in India/UK/UAE/Pakistan, and CTP in Australia (requires local confirmation)."
        ),
        GlossaryTerm(
            id = "um_uim",
            term = "Uninsured / Underinsured Motorist (UM/UIM)",
            category = "Injury & Protection",
            simpleDefinition = "Protects you if you are hit by an at-fault driver who has no valid insurance, too little coverage, or flees.",
            example = "A hit-and-run driver strikes your car at an intersection and leaves the scene.",
            whyItMatters = "Protects responsible insured drivers from paying for someone else's failure to carry insurance.",
            countryVariations = "Separate UM/UIM line in North America; handled via Uninsured Driver Promises or government funds in other regions (requires local confirmation)."
        ),
        GlossaryTerm(
            id = "declarations_schedule",
            term = "Declarations Page / Policy Schedule",
            category = "Documents",
            simpleDefinition = "The summary sheet showing named drivers, insured vehicle, policy dates, coverage limits, and deductibles.",
            example = "Checking page 1 of your PDF policy to confirm your deductible is 500 rather than 1,000.",
            whyItMatters = "It is the quickest source of truth to verify what you actually bought.",
            countryVariations = "US: Declarations Page. UK/IN/PK/AE: Policy Schedule. Australia: Certificate of Insurance + PDS."
        ),
        GlossaryTerm(
            id = "exclusion",
            term = "Policy Exclusion",
            category = "Contract Terms",
            simpleDefinition = "A specific circumstance, driver, or vehicle use that the contract explicitly refuses to cover.",
            example = "Using a personal-use policy for paid courier deliveries without a commercial endorsement.",
            whyItMatters = "Even expensive policies deny claims if the incident falls inside an exclusion.",
            countryVariations = "Off-road, flood, and unauthorized-driver exclusions vary significantly by insurer and country."
        ),
        GlossaryTerm(
            id = "endorsement",
            term = "Endorsement / Add-On / Rider",
            category = "Contract Terms",
            simpleDefinition = "A written addition or modification attached to your base policy that alters coverage.",
            example = "Adding Zero-Depreciation cover, Roadside Assistance, or Rental Reimbursement.",
            whyItMatters = "Verbal promises mean nothing unless recorded as a written endorsement on the schedule.",
            countryVariations = "Called Endorsement in North America/UK, Add-on in India/UAE."
        ),
        GlossaryTerm(
            id = "acv_idv",
            term = "Actual Cash Value (ACV) / IDV",
            category = "Valuation",
            simpleDefinition = "Estimated market value of your vehicle taking age and depreciation into account—usually the cap on a total-loss payout.",
            example = "A 5-year-old car bought new for 30,000 may have an ACV/IDV of 16,000 today.",
            whyItMatters = "Insurers typically pay current depreciated value rather than what you originally paid unless agreed-value cover exists.",
            countryVariations = "US/CA/UK/AU use ACV / Market Value / Agreed Value; India uses Insured Declared Value (IDV)."
        ),
        GlossaryTerm(
            id = "ncb_ncd",
            term = "No-Claims Bonus (NCB / NCD)",
            category = "Discounts",
            simpleDefinition = "A cumulative discount earned for each consecutive year you drive without making an at-fault/own-damage claim.",
            example = "Five claim-free years lowering your own-damage renewal rate substantially.",
            whyItMatters = "Filing a minor claim barely above your deductible can forfeit a larger multi-year discount.",
            countryVariations = "Commonly called NCD in UK/AU, NCB in India/UAE/Pakistan, and Safe-Driver/Claim-Free Discount in US/CA."
        ),
        GlossaryTerm(
            id = "subrogation",
            term = "Subrogation",
            category = "Claims",
            simpleDefinition = "The legal process where your insurer recovers money it paid for your claim from the at-fault driver's insurer.",
            example = "Your insurer repairs your car minus your 500 deductible, then recovers costs from the at-fault driver's insurer and refunds your deductible if successful.",
            whyItMatters = "Explains why cooperating with scene facts helps your insurer recover your deductible.",
            countryVariations = "Procedures and timelines vary by country and local direct-compensation rules."
        ),
        GlossaryTerm(
            id = "total_loss",
            term = "Total Loss / Write-Off",
            category = "Claims",
            simpleDefinition = "Declared when repair costs exceed the insurer's repairability threshold relative to the vehicle's current value.",
            example = "A car worth 8,000 suffers 7,200 in structural and airbag damage.",
            whyItMatters = "Payout settles at vehicle market value minus deductible rather than repairing the car.",
            countryVariations = "UK uses write-off categories (A/B/S/N); US/CA/AU/IN use statutory total-loss thresholds (requires local confirmation)."
        ),
        GlossaryTerm(
            id = "gap_insurance",
            term = "GAP / Return-to-Invoice Cover",
            category = "Own Vehicle",
            simpleDefinition = "Covers the shortfall between your car's depreciated payout and what you still owe on a loan/lease after a total loss.",
            example = "Car market payout is 18,000, remaining auto loan is 22,000—GAP addresses the 4,000 difference subject to terms.",
            whyItMatters = "Protects borrowers with small down payments and long loan terms from owing money on a totaled car.",
            countryVariations = "Offered as GAP in US/UK/CA/AU and Return-to-Invoice (RTI) add-on in India."
        ),
        GlossaryTerm(
            id = "fnol",
            term = "First Notice of Loss (FNOL)",
            category = "Claims",
            simpleDefinition = "Your initial formal notification to your insurer that an accident, theft, or damage event happened.",
            example = "Calling the insurer's official 24/7 claims desk the evening of a crash to open a claim number.",
            whyItMatters = "Policies often require prompt reporting; late notification can complicate investigation.",
            countryVariations = "Filing windows and police-report prerequisites vary locally (requires local confirmation)."
        ),
        GlossaryTerm(
            id = "fronting",
            term = "Fronting",
            category = "Compliance & Risk",
            simpleDefinition = "Misrepresenting a lower-risk person as the primary driver when a higher-risk driver actually uses the car most.",
            example = "Listing a retired parent as the main driver on a car driven daily to college by a young driver.",
            whyItMatters = "Considered material misrepresentation and can invalidate claims.",
            countryVariations = "Strictly penalized by insurers globally, especially in the UK, North America, and Australia."
        ),
        GlossaryTerm(
            id = "binder",
            term = "Binder / Cover Note",
            category = "Documents",
            simpleDefinition = "Temporary written proof that insurance coverage is active while the formal policy packet is finalized.",
            example = "A 30-day cover note emailed when driving a newly purchased car off the lot.",
            whyItMatters = "Serves as temporary proof until your permanent schedule arrives.",
            countryVariations = "Called Binder in US/CA and Cover Note in UK, India, Pakistan, and UAE."
        ),
        GlossaryTerm(
            id = "zero_dep",
            term = "Zero-Depreciation / Waiver of Depreciation",
            category = "Add-On",
            simpleDefinition = "An add-on that pays full replacement cost of damaged parts without subtracting age-based depreciation.",
            example = "Replacing damaged plastic bumpers or alloy parts on a 2-year-old vehicle without 30–50% depreciation cuts.",
            whyItMatters = "Standard own-damage policies in some markets deduct heavy depreciation on rubber, plastic, and glass parts.",
            countryVariations = "Widely sold as Zero-Dep / Bumper-to-Bumper in India/Pakistan, and Waiver of Depreciation in Canada."
        ),
        GlossaryTerm(
            id = "agency_repair",
            term = "Agency vs. Non-Agency Repair",
            category = "Claims & Repairs",
            simpleDefinition = "Specifies whether accident repairs happen at an authorized manufacturer dealership or an approved independent garage.",
            example = "Selecting Agency Repair during the first 3 years of a new car's life.",
            whyItMatters = "Affects both annual premium and parts/warranty peace of mind.",
            countryVariations = "Standard decision point in UAE and GCC motor policies; similar to OEM-repair options elsewhere."
        ),
        GlossaryTerm(
            id = "lapse",
            term = "Policy Lapse",
            category = "Renewals",
            simpleDefinition = "A period where your policy expires without active replacement coverage.",
            example = "Missing renewal by 5 days due to an expired card on file.",
            whyItMatters = "Even a short lapse leaves you uninsured on the road and often leads to higher renewal surcharges or inspection requirements.",
            countryVariations = "Some regions enforce automatic fines or vehicle impoundment for uninsured lapses (requires local confirmation)."
        ),
        GlossaryTerm(
            id = "roadside_assistance",
            term = "Roadside Assistance",
            category = "Add-On",
            simpleDefinition = "Optional cover for towing, flat tires, dead battery jumps, lockouts, and emergency fuel delivery.",
            example = "Towing a disabled vehicle 25 km to the nearest workshop after an electrical failure.",
            whyItMatters = "Check distance limits and annual call caps so you don't pay twice if your auto club already covers it.",
            countryVariations = "Sometimes called Breakdown Cover in the UK."
        ),
        GlossaryTerm(
            id = "rental_reimbursement",
            term = "Rental Reimbursement / Courtesy Car",
            category = "Add-On",
            simpleDefinition = "Helps pay for a temporary rental car while your vehicle is in the shop for a covered insurance claim.",
            example = "Reimbursing up to 40/day for up to 14 days during collision repairs.",
            whyItMatters = "Does not usually apply to routine mechanical breakdowns—only covered claim repairs.",
            countryVariations = "Often called Courtesy Car in UK/AU and Rent-a-Car Benefit in UAE."
        ),
        GlossaryTerm(
            id = "underwriting",
            term = "Underwriting",
            category = "Pricing",
            simpleDefinition = "The insurer's evaluation process for deciding whether to offer coverage and at what price based on risk indicators.",
            example = "Reviewing vehicle safety rating, driver history, garaging area, and prior claims.",
            whyItMatters = "Accurate information during underwriting avoids post-claim coverage disputes.",
            countryVariations = "Allowed rating variables (such as credit-based scores or age bands) are regulated locally and require local confirmation."
        )
    )
}
