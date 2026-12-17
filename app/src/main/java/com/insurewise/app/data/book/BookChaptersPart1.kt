package com.insurewise.app.data.book

import com.insurewise.app.domain.model.BookChapter
import com.insurewise.app.domain.model.ChapterQuizQuestion
import com.insurewise.app.domain.model.ChapterSection

internal val chaptersPart1: List<BookChapter> = listOf(
    BookChapter(
        id = 1,
        numberLabel = "Chapter 1",
        title = "Understanding Car Insurance",
        subtitle = "Risk pooling, policy contracts, and what a policy actually promises",
        estimatedMinutes = 8,
        introduction = "Car insurance is fundamentally a financial risk-transfer contract, not a maintenance plan or a savings account. When you drive, even a minor collision can create repair invoices, medical bills, or third-party property damage that far exceed ordinary household savings. Instead of every driver keeping tens or hundreds of thousands in reserve, insurers pool predictable premiums from many policyholders to pay for unpredictable, verified covered losses suffered by a few. Understanding how that contract works—who is covered, which vehicles are scheduled, what events trigger payment, and where obligations end—puts you in control before an emergency happens.",
        learningObjectives = listOf(
            "Explain how risk pooling and underwriting turn uncertain accident costs into predictable premiums.",
            "Identify the core parts of a car insurance contract: declarations/schedule, insuring agreement, exclusions, and conditions.",
            "Distinguish between mandatory third-party protection and optional protection for your own vehicle.",
            "Recognize why policy wording varies by country and requires local confirmation."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "1.1 Why Risk Pooling Exists",
                body = "Most drivers go years without a major accident, yet a single severe crash can cause property damage, vehicle loss, and injury claims that threaten long-term financial stability. Insurers calculate the statistical likelihood of claims across large driver groups and charge each policyholder a share called a premium. From those collected funds, the insurer pays valid claims, administrative expenses, and reserves for catastrophic events. Because insurers must remain solvent for future claimants, they price policies according to risk indicators such as vehicle repair cost, local claim frequency, driving history, and selected coverage limits. You are never paying for guaranteed claim approval; you are paying for conditional protection defined strictly by your written contract."
            ),
            ChapterSection(
                title = "1.2 Anatomy of an Auto Policy",
                body = "Almost every motor insurance policy—whether called a Declarations Page in the United States, a Policy Schedule in the United Kingdom, India, Pakistan, or UAE, or a Product Disclosure Statement in Australia—follows four structural pillars. First, the Schedule or Declarations summarizes who is insured, which vehicle is listed, effective dates, limits, and deductibles. Second, the Insuring Agreement states the insurer's broad promise to pay for covered losses. Third, Exclusions carve out events the policy refuses to cover, such as intentional damage, commercial delivery without endorsement, or wear and tear. Fourth, Conditions outline your duties: paying premiums on time, reporting accidents promptly, cooperating with inspections, and telling the truth about vehicle usage."
            ),
            ChapterSection(
                title = "1.3 Named Drivers, Permissive Use, and Insurable Interest",
                body = "Coverage does not automatically follow every person who borrows a car or every car you drive. Some jurisdictions insure the vehicle primarily and allow occasional permissive drivers under conditions, while others (such as many UK policies) insure specific named drivers on a specific vehicle. Similarly, you must have an insurable interest—meaning you would suffer a direct financial loss if the vehicle is damaged or stolen. Listing household drivers accurately and declaring whether the car is used for commuting, business visits, or ridesharing prevents painful surprises when a claim adjuster reviews driver eligibility."
            ),
            ChapterSection(
                title = "1.4 Global Differences and Local Rules",
                body = "While the economic principles of car insurance are global, legal terminology and mandatory minimums vary dramatically. In the US and Canada, minimums differ by state or province; in the UK, Australia, India, Pakistan, and the UAE, statutory third-party injury and property rules follow distinct national frameworks. Never assume rules learned in one jurisdiction apply identically elsewhere. Treat general frameworks as educational orientation, and confirm exact statutory minimums and certificate rules locally."
            )
        ),
        practicalExamples = listOf(
            "Example A: Two drivers buy cars worth 20,000 in local currency. Driver 1 purchases only mandatory third-party liability; Driver 2 adds own-damage cover with a 500 deductible. After a parking-lot post scrapes both bumpers for 2,200 in repairs, Driver 1 pays all 2,200 out of pocket because third-party liability only covers damage done to others. Driver 2 pays the 500 deductible and the insurer evaluates the remaining 1,700 subject to policy terms.",
            "Example B: A policyholder lends their car weekly to a roommate who lives at the same address but was never listed on the policy. When an accident happens, the insurer investigates undisclosed household drivers. Depending on local policy wording, coverage may be restricted or reassessed—illustrating why updating driver lists matters."
        ),
        terminology = listOf(
            "Premium" to "The periodic payment (monthly, semi-annual, or annual) required to keep the policy active.",
            "Policy Schedule / Declarations" to "The summary page listing insured drivers, vehicle details, limits, deductibles, and active dates.",
            "Insuring Agreement" to "The contract section describing what losses the insurer agrees to pay when conditions are met.",
            "Endorsement / Rider" to "A written amendment that adds, removes, or modifies standard policy coverage."
        ),
        commonMistakes = listOf(
            "Assuming 'full coverage' is a standard legal term—policies always have specific coverage lines, limits, and exclusions.",
            "Forgetting to update address, garaging location, or regular household drivers after moving.",
            "Confusing routine mechanical breakdown or tire wear with insured accidental damage.",
            "Focusing solely on monthly price without reading the Policy Schedule limits."
        ),
        checklist = listOf(
            "Locate your current Policy Schedule or Declarations Page and verify spelling, vehicle VIN/registration, and dates.",
            "Confirm every regular household driver and primary vehicle use (personal, commute, business) is accurately disclosed.",
            "Check your country's mandatory third-party requirements through an official local authority (requires local confirmation).",
            "Save a digital copy of your insurance certificate offline for roadside access."
        ),
        keyTakeaways = listOf(
            "Car insurance transfers catastrophic financial risk according to strict written terms, not blanket promises.",
            "Every policy consists of declarations/schedule, insuring agreement, exclusions, and policyholder conditions.",
            "Third-party liability protects others you injure or damage; own-vehicle cover is separate and optional in many regions.",
            "Accurate disclosure of drivers and vehicle use protects claim validity."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "What does mandatory third-party liability insurance primarily cover?",
                options = listOf(
                    "Mechanical repairs to your own engine",
                    "Injuries or property damage you cause to others in a covered incident",
                    "Routine oil changes and brake pads",
                    "Guaranteed replacement of your own car regardless of fault"
                ),
                correctOptionIndex = 1,
                explanation = "Third-party liability covers bodily injury or property damage you cause to other people or their property, not damage to your own vehicle."
            ),
            ChapterQuizQuestion(
                question = "Which document summarizes your specific limits, deductibles, vehicles, and policy dates?",
                options = listOf(
                    "A marketing brochure",
                    "The Declarations Page or Policy Schedule",
                    "A vehicle registration receipt only",
                    "A repair shop estimate"
                ),
                correctOptionIndex = 1,
                explanation = "The Declarations Page (or Policy Schedule) lists the exact personalized terms, limits, vehicles, and drivers on your contract."
            ),
            ChapterQuizQuestion(
                question = "Why is 'full coverage' a misleading phrase when shopping for car insurance?",
                options = listOf(
                    "Because insurers never pay any claims",
                    "Because every policy has specific coverage sections, caps, deductibles, and exclusions",
                    "Because it only lasts 30 days",
                    "Because it covers home damage automatically"
                ),
                correctOptionIndex = 1,
                explanation = "'Full coverage' is informal shorthand. Real protection depends on individual coverage lines, limits, deductibles, and exclusions."
            )
        )
    ),
    BookChapter(
        id = 2,
        numberLabel = "Chapter 2",
        title = "Types of Coverage",
        subtitle = "Liability, collision, comprehensive, injury benefits, and optional add-ons",
        estimatedMinutes = 9,
        introduction = "Car insurance is built from modular coverage blocks. Some blocks protect other road users from financial harm you might cause, some protect you and your passengers, and others protect the physical vehicle you drive. Because insurers bundle and name these blocks differently across North America, Europe, Asia, the Middle East, and Oceania, knowing what each block actually covers lets you decode any quote without relying on marketing labels.",
        learningObjectives = listOf(
            "Differentiate Bodily Injury Liability, Property Damage Liability, and Third-Party cover.",
            "Compare Collision (own-damage in a crash) against Comprehensive (theft, weather, fire, vandalism).",
            "Understand Personal Injury, Medical Payments, and Uninsured Motorist protections.",
            "Evaluate optional add-ons such as roadside assistance, rental reimbursement, and glass cover."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "2.1 Liability / Third-Party Protection",
                body = "Liability coverage is the foundation of motor insurance worldwide. It pays—up to your policy limit—when you are legally responsible for injuring another person (bodily injury) or damaging someone else's vehicle, fence, storefront, or public pole (property damage). It typically also funds legal defense costs if a third party sues you over a covered accident. Notice the critical vulnerability of choosing bare legal minimum limits: if a multi-vehicle crash causes 80,000 in damage and your property damage limit is 15,000, the remaining 65,000 becomes your personal legal exposure. Confirming adequate limits relative to local medical and vehicle repair costs is one of the highest-impact decisions a car owner makes."
            ),
            ChapterSection(
                title = "2.2 Collision vs. Comprehensive (Own-Damage Protection)",
                body = "In North America, protection for your own car is commonly split into Collision and Comprehensive. Collision covers damage to your vehicle from hitting another car, a guardrail, a pothole, or rolling over—regardless of who was at fault, minus your deductible. Comprehensive (often called 'Other-Than-Collision') covers non-crash events: theft, fire, hail, flood, falling tree branches, animal strikes, and vandalism. In the UK, India, Pakistan, UAE, and Australia, 'Comprehensive' typically bundles both crash own-damage and theft/fire/weather together, contrasted with 'Third-Party Only' or 'Third-Party, Fire & Theft'. Always read which perils are included rather than relying on the word 'Comprehensive' alone."
            ),
            ChapterSection(
                title = "2.3 Injury, Medical, and Uninsured Motorist Cover",
                body = "What happens if you or your passengers are injured, or if the driver who hits you has no insurance or flees the scene? Depending on region, policies offer Personal Injury Protection (PIP), Medical Payments (MedPay), Statutory Accident Benefits, or Personal Accident (PA) cover to assist with medical bills or specified disability benefits regardless of fault. Uninsured and Underinsured Motorist (UM/UIM) coverage steps in when an at-fault driver lacks insurance or carries limits too low to pay your covered injuries or property loss. Availability and mandatory status vary widely by jurisdiction and require local confirmation."
            ),
            ChapterSection(
                title = "2.4 Practical Add-Ons: Roadside, Rental, Glass, and Gap",
                body = "Optional endorsements solve specific financial inconveniences. Roadside assistance covers towing, battery jump-starts, lockouts, and flat-tire help up to specified mileage or call caps. Rental reimbursement helps pay for a temporary replacement car while yours undergoes covered collision repairs (usually capped per day and per claim). Windscreen or glass endorsements may waive or lower the deductible for windshield chips and replacements. Finally, GAP (Guaranteed Asset Protection) or return-to-invoice cover addresses the shortfall if a financed or leased car is totaled and its market value is less than the remaining loan balance."
            )
        ),
        practicalExamples = listOf(
            "Example A: Hail dents a car's hood and shatters the rear window while parked overnight. Collision does not apply because there was no crash; Comprehensive (or storm/natural-peril cover under a comprehensive package) is the coverage line that responds, subject to deductible and local terms.",
            "Example B: A driver with a 15-year-old car worth 2,500 carries a 1,000 deductible on optional own-damage cover costing 600 per year. Over two claim-free years they pay 1,200 to protect at most 1,500 net payout (2,500 minus 1,000 deductible). Dropping optional own-damage while keeping high liability limits may be worth evaluating—if the owner has savings to replace the older vehicle."
        ),
        terminology = listOf(
            "Bodily Injury Liability" to "Covers medical bills, lost wages, and legal claims for people injured by your insured driving.",
            "Property Damage Liability" to "Covers repair or replacement of other people's vehicles and physical property you damage.",
            "Collision / Accidental Damage" to "Covers impact damage to your own vehicle from a crash or rollover.",
            "IDV / Actual Cash Value (ACV)" to "Market value benchmark (or Insured Declared Value in India) used to cap total-loss payouts rather than original purchase price."
        ),
        commonMistakes = listOf(
            "Assuming Collision covers theft or flood damage when those sit under Comprehensive / Fire & Theft.",
            "Carrying minimal liability limits to save a small monthly amount while leaving personal income exposed.",
            "Paying for rental car add-ons without checking the daily dollar cap and maximum days allowed.",
            "Confusing manufacturer warranty or GAP loan insurance with motor accident coverage."
        ),
        checklist = listOf(
            "List every active coverage line on your policy and note whether it is Included, Excluded, or Missing.",
            "Verify your liability cap against modern vehicle prices and medical costs in your region.",
            "Check whether flood, hail, animal strike, and glass are included or subject to separate limits.",
            "If financing a newer vehicle, check whether loan balance exceeds current market value."
        ),
        keyTakeaways = listOf(
            "Liability protects others and shields your personal finances from lawsuits; own-vehicle cover protects your car.",
            "North American policies split Collision and Comprehensive; many other markets combine them under Comprehensive packages.",
            "Injury and uninsured motorist protections guard against gaps caused by other irresponsible drivers.",
            "Evaluate add-ons by comparing annual cost against realistic out-of-pocket exposure."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "Which coverage type typically applies when a parked car is stolen or damaged by hail?",
                options = listOf(
                    "Property Damage Liability",
                    "Comprehensive / Other-Than-Collision",
                    "Collision only",
                    "Roadside Assistance"
                ),
                correctOptionIndex = 1,
                explanation = "Theft, fire, vandalism, and severe weather like hail fall under Comprehensive (or Third-Party Fire & Theft / Comprehensive package)."
            ),
            ChapterQuizQuestion(
                question = "Why can carrying only minimum statutory liability limits be risky?",
                options = listOf(
                    "You may personally owe any damages exceeding your policy's maximum limit",
                    "It cancels your driver's license automatically",
                    "It makes your deductible zero",
                    "It doubles your vehicle resale value"
                ),
                correctOptionIndex = 0,
                explanation = "An insurer pays only up to the policy limit; costs above that limit can become the driver's personal responsibility."
            ),
            ChapterQuizQuestion(
                question = "What does Rental Reimbursement generally cover?",
                options = listOf(
                    "Buying a brand-new car after any ticket",
                    "A temporary replacement vehicle up to daily/total caps while yours has covered repairs",
                    "Vacation flights and hotels",
                    "Routine tire rotation costs"
                ),
                correctOptionIndex = 1,
                explanation = "Rental reimbursement pays toward a substitute vehicle up to policy caps during covered collision or comprehensive repairs."
            )
        )
    ),
    BookChapter(
        id = 3,
        numberLabel = "Chapter 3",
        title = "Premiums & Deductibles",
        subtitle = "How pricing works, true annualized cost, and balancing deductible risk",
        estimatedMinutes = 8,
        introduction = "Two numbers dominate nearly every car insurance decision: the premium you pay to stay insured, and the deductible (or excess) you pay when making an own-damage claim. Yet comparing quotes solely by monthly installment or headline deductible often misleads car owners. Administrative fees, installment surcharges, regional taxes, policy term length, and discounts all reshape the real total cost. Meanwhile, raising a deductible lowers your premium only up to a point—and only helps if you actually have that cash available when a crash occurs.",
        learningObjectives = listOf(
            "Identify major underwriting factors that raise or lower car insurance premiums.",
            "Calculate true total cost across 6-month vs 12-month terms including taxes, fees, and discounts.",
            "Apply the deductible payout formula accurately to realistic repair scenarios.",
            "Choose a deductible aligned with your emergency savings rather than guesswork."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "3.1 What Drives Your Premium",
                body = "Insurers price policies based on expected claim cost. Key drivers include vehicle value, repair complexity (advanced sensors, cameras, and electric vehicle battery packs cost more to repair), theft rates for your model, local traffic density, annual mileage, driver age and experience, prior claims or violations, and your selected coverage limits. Some regions also restrict or prohibit certain rating factors by law, so rating rules vary locally and require local confirmation. Discounts—such as claims-free / No-Claims Bonus, multi-vehicle bundling, anti-theft alarms, or defensive driving courses—reduce base rates before taxes and policy fees are added."
            ),
            ChapterSection(
                title = "3.2 Monthly vs. Annual Cost and Hidden Installment Fees",
                body = "A policy quoted at 110 per month is not automatically cheaper than one quoted at 1,240 per year. Monthly billing frequently includes installment fees or financing charges, and a 6-month policy can re-price twice a year rather than locking a rate for 12 months. When comparing quotes, always convert every offer into total cost over the term, true monthly equivalent, and true annual equivalent after accounting for discounts, policy origination fees, and regional insurance taxes."
            ),
            ChapterSection(
                title = "3.3 How Deductibles / Excesses Work in Practice",
                body = "A deductible (called 'excess' in the UK, Australia, and several Commonwealth markets) is your share of a covered own-damage claim. Liability claims for damage you cause to others generally do not carry a deductible for you in most personal auto policies, though exceptions exist in certain commercial or specialized contracts. For own-damage claims, the core math is straightforward: Eligible Loss = min(Repair Cost, Coverage Limit); Insurer Payment = max(0, Eligible Loss - Deductible); Your Total Out-of-Pocket = Repair Cost - Insurer Payment. In markets with both compulsory and voluntary excesses (such as the UK or India), both add together on a claim."
            ),
            ChapterSection(
                title = "3.4 Choosing the Right Deductible Level",
                body = "Raising your deductible from 250 to 1,000 reduces the insurer's exposure on small claims and usually lowers your premium. To test whether the upgrade makes financial sense, calculate the break-even timeline: divide the extra deductible risk (750) by the annual premium savings (for example, 150/year). That gives a 5-year break-even period. If you keep emergency cash ready and drive safely, a higher deductible can reduce long-term spend. If an unexpected 1,000 bill would force you into high-interest debt, a lower deductible protects cash-flow stability."
            )
        ),
        practicalExamples = listOf(
            "Example A (Premium Math): Quote X advertises 105/month for 12 months plus a 40 policy fee and 8% tax. Annual base = 1,260; plus 40 fee = 1,300; plus 8% tax (104) = 1,404 total, or 117/month true equivalent. Quote Y is 1,340/year tax-inclusive with zero fees—76/year cheaper despite looking higher than '105/month'.",
            "Example B (Deductible Math): Covered repair = 3,400, policy limit = 25,000, deductible = 500. Eligible = min(3,400, 25,000) = 3,400. Insurer payment = max(0, 3,400 - 500) = 2,900. Customer pays 3,400 - 2,900 = 500. If repair were only 420, insurer payment = max(0, 420 - 500) = 0, so customer pays all 420."
        ),
        terminology = listOf(
            "Deductible / Excess" to "The fixed amount subtracted from an eligible own-damage claim payout.",
            "Compulsory vs. Voluntary Excess" to "A mandatory minimum excess set by the insurer plus any extra voluntary excess chosen to lower the premium.",
            "No-Claims Bonus (NCB) / Claim-Free Discount" to "A cumulative percentage discount earned for claim-free policy years.",
            "Installment Fee" to "An extra charge added when paying monthly instead of paying the full term upfront."
        ),
        commonMistakes = listOf(
            "Comparing a 6-month quote directly against a 12-month quote without annualizing.",
            "Ignoring taxes, stamp duties, or installment charges when budgeting.",
            "Choosing a high deductible without having that amount saved in an emergency fund.",
            "Filing tiny claims barely above the deductible and losing a larger multi-year No-Claims Discount."
        ),
        checklist = listOf(
            "Normalize every quote to total cost, monthly equivalent, and annual equivalent.",
            "Check whether discounts apply only to the first term or recur on renewal.",
            "Test your deductible against an emergency cash reserve—could you pay it tomorrow?",
            "Use InsureWise's Premium and Deductible Calculators before locking in a quote."
        ),
        keyTakeaways = listOf(
            "True cost includes base rate, term length, discounts, policy fees, and taxes.",
            "Eligible payout equals min(repair cost, coverage limit) minus deductible, floored at zero.",
            "Higher deductibles lower premiums by shifting small-claim risk back to you.",
            "Break-even analysis helps decide whether a higher deductible saves money over time."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "If repair cost is 1,800, coverage limit is 10,000, and deductible is 600, what is the insurer payment under the standard formula?",
                options = listOf("600", "1,200", "1,800", "0"),
                correctOptionIndex = 1,
                explanation = "Eligible = min(1,800, 10,000) = 1,800. Insurer payment = max(0, 1,800 - 600) = 1,200."
            ),
            ChapterQuizQuestion(
                question = "Why can a monthly installment plan cost more than paying annually?",
                options = listOf(
                    "Monthly billing often adds installment or financing fees",
                    "Monthly policies double your coverage limit",
                    "Annual policies waive all traffic fines",
                    "Monthly billing eliminates deductibles"
                ),
                correctOptionIndex = 0,
                explanation = "Many insurers apply administrative or installment surcharges to monthly payment schedules."
            ),
            ChapterQuizQuestion(
                question = "What happens if a covered repair costs 400 and your deductible is 500?",
                options = listOf(
                    "The insurer pays 400 and refunds 100",
                    "The insurer pays 0 and you pay the 400 repair yourself",
                    "The insurer splits it 50/50",
                    "Your deductible drops to 0 next month"
                ),
                correctOptionIndex = 1,
                explanation = "max(0, 400 - 500) = 0, so the loss stays entirely within your deductible."
            )
        )
    ),
    BookChapter(
        id = 4,
        numberLabel = "Chapter 4",
        title = "How to Compare Policies",
        subtitle = "Apples-to-apples evaluation, priority weighting, and spotting coverage gaps",
        estimatedMinutes = 9,
        introduction = "Shopping for car insurance often feels confusing because insurers rarely format quotes the same way. Insurer A highlights a low monthly teaser rate while quietly setting a 1,500 deductible and minimal liability caps. Insurer B charges slightly more upfront but includes higher liability protection, roadside assistance, and lower glass deductibles. Fair comparison requires standardizing limits, deductibles, term length, and exclusions side by side—then weighing the trade-offs against your own financial priorities.",
        learningObjectives = listOf(
            "Standardize competing quotes to equal term lengths, coverage limits, and deductibles.",
            "Identify missing information and vague exclusions before buying a policy.",
            "Use priority weighting to balance price, liability protection, deductible exposure, and extras.",
            "Understand why the cheapest quote is never automatically the 'best' or 'safest' option."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "4.1 Apples-to-Apples Quote Alignment",
                body = "Before comparing price, line up the core specifications of each quote on one grid: insurer name, term duration (6 vs 12 months), annualized cost, deductible/excess, liability limits, collision/own-damage status, comprehensive status, personal injury/medical cover, uninsured motorist protection, roadside assistance, rental car reimbursement, and glass cover. Whenever one quote marks a protection 'Not included' or leaves a limit blank, you have uncovered an apples-to-oranges difference—not a pure discount."
            ),
            ChapterSection(
                title = "4.2 Spotting Hidden Gaps and Missing Details",
                body = "Marketing summaries often omit crucial restrictions. Watch for sub-limits (for example, towing capped at 15 miles or 75 per event), named-driver-only rules, higher deductibles for young drivers or glass claims, and depreciation clauses that pay reduced amounts for OEM vs aftermarket parts. If a quote sheet does not clearly state the deductible, liability cap, or key exclusions, mark that field as Missing Information and request the full schedule or Product Disclosure Statement before committing."
            ),
            ChapterSection(
                title = "4.3 Priority Weighting Without Price Bias",
                body = "There is no single universally 'best' policy for every driver. A commuter with an older paid-off sedan and strong emergency savings may prioritize high liability limits and lower annual cost while accepting a higher deductible. A family financing a newer SUV for long highway trips may prioritize low deductibles, uninsured motorist protection, and rental car coverage. Assigning explicit priority weights (Cost vs Liability vs Deductible vs Extras) forces conscious trade-offs instead of letting price alone drive a high-risk decision."
            ),
            ChapterSection(
                title = "4.4 Reading Trade-Offs Clearly",
                body = "Every price difference reflects a risk transfer trade-off. Saving 200 per year by dropping uninsured motorist coverage or doubling your deductible saves cash only if no relevant incident occurs; if one occurs, out-of-pocket costs can wipe out several years of savings. Good comparison tools explain what each choice gains and gives up, leaving the final judgment in your hands."
            )
        ),
        practicalExamples = listOf(
            "Example A: Policy 1 costs 1,180/year with a 1,500 deductible, 25,000 liability limit, and no rental or uninsured motorist cover. Policy 2 costs 1,360/year with a 500 deductible, 100,000 liability limit, and uninsured motorist + rental included. For 15/month extra, Policy 2 cuts deductible exposure by 1,000 and quadruples liability protection.",
            "Example B: Policy 3 looks cheapest at 980/year, but leaves Liability Limit and Exclusions blank on the summary quote. Marking those fields as 'Missing Info' prompts you to ask whether the quote excludes commuting or carries a 2,000 special excess."
        ),
        terminology = listOf(
            "Sub-limit" to "A smaller dollar cap within a coverage section, such as maximum daily rental allowance.",
            "Agency vs. Non-Agency Repair" to "Common in UAE and parts of Asia/Middle East—whether repairs happen at the manufacturer dealer or an approved independent workshop.",
            "OEM vs. Aftermarket Parts" to "Original manufacturer parts versus third-party replacement parts specified in repair clauses.",
            "Zero-Depreciation Add-On" to "Common in India—waives standard part depreciation deductions during covered own-damage claims."
        ),
        commonMistakes = listOf(
            "Picking the lowest price without noticing a halved liability limit or doubled deductible.",
            "Leaving exclusions unread until after an accident happens.",
            "Comparing quotes built on different mileage or driver histories.",
            "Trusting verbal assurances from an agent without getting the endorsement in writing."
        ),
        checklist = listOf(
            "Enter at least 2–3 quotes into InsureWise's Comparison Tool using the same vehicle and driver assumptions.",
            "Highlight every row where one policy says Missing or Not Included.",
            "Adjust your priority sliders (Cost, Liability, Deductible, Extras) to match your real household risk tolerance.",
            "Read the Exclusions to Review list and confirm unclear points directly with the insurer."
        ),
        keyTakeaways = listOf(
            "Standardize duration, limits, and deductibles before judging any price difference.",
            "Missing details are warning flags to verify before paying.",
            "Never declare a policy 'best' or 'safest' on price alone—evaluate explicit trade-offs.",
            "Saved comparisons let you revisit quotes calmly without sales pressure."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "When two policies differ by 150/year in premium, what should you check first?",
                options = listOf(
                    "The color of the insurer's logo",
                    "Differences in term length, liability limits, deductibles, included protections, and exclusions",
                    "Only the first month's promotional bill",
                    "Whether the agent works weekends"
                ),
                correctOptionIndex = 1,
                explanation = "Price differences usually reflect differences in limits, deductibles, term length, or excluded coverages."
            ),
            ChapterQuizQuestion(
                question = "What should you do if a quote omits the deductible or liability limit?",
                options = listOf(
                    "Assume the deductible is zero",
                    "Flag it as missing information and verify the written policy schedule before buying",
                    "Ignore it because all insurers use identical limits",
                    "Only check after filing a claim"
                ),
                correctOptionIndex = 1,
                explanation = "Unconfirmed limits or deductibles create hidden risk and must be verified in writing."
            ),
            ChapterQuizQuestion(
                question = "Why does InsureWise avoid labeling the cheapest quote as 'best'?",
                options = listOf(
                    "Because cheap quotes often involve trade-offs such as higher deductibles or lower protection limits",
                    "Because premiums cannot be entered in decimals",
                    "Because every country bans discounts",
                    "Because insurers never charge different prices"
                ),
                correctOptionIndex = 0,
                explanation = "A lower premium can trade away crucial liability limits or raise out-of-pocket deductibles."
            )
        )
    )
)
