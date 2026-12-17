package com.insurewise.app.data.book

import com.insurewise.app.domain.model.BookChapter
import com.insurewise.app.domain.model.ChapterQuizQuestion
import com.insurewise.app.domain.model.ChapterSection

internal val chaptersPart2: List<BookChapter> = listOf(
    BookChapter(
        id = 5,
        numberLabel = "Chapter 5",
        title = "Claims & Accident Procedures",
        subtitle = "Roadside safety, evidence gathering, police reports, and insurer follow-through",
        estimatedMinutes = 9,
        introduction = "An accident is stressful, noisy, and disorienting—precisely the worst moment to rely on memory alone. Knowing a calm, repeatable sequence protects physical safety first, preserves objective facts before vehicles move or weather changes, and helps you prepare clean documentation for your insurer. Remember that an educational app can organize your preparation, but actual claims must always be submitted directly through your insurer's official reporting channel and verified against local police and traffic rules.",
        learningObjectives = listOf(
            "Prioritize immediate roadside safety and emergency medical response after an incident.",
            "Capture structured scene facts, vehicle positions, witness contacts, and damage photos.",
            "Understand how police/incident reports and insurer claim numbers interact.",
            "Avoid common roadside mistakes such as admitting legal fault prematurely."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "5.1 Immediate Safety First",
                body = "Before taking a single photo or checking bumper scratches, protect human life. Check yourself and passengers for injuries, switch on hazard lights, and—if the vehicle is drivable and local rules permit moving minor collisions out of live traffic—relocate to a safe shoulder or parking area. Set out warning triangles or wear high-visibility vests where required locally. Call emergency medical or police services immediately if anyone is injured, if vehicles block active lanes, if a driver appears impaired, or if local law requires police attendance (rules vary by jurisdiction and require local confirmation)."
            ),
            ChapterSection(
                title = "5.2 Documenting Facts Without Speculation",
                body = "Stick strictly to observable facts: exact date, time, street/intersection, weather, traffic signals, and visible damage. Exchange names, contact numbers, driver's license details where customary, license plates, vehicle makes/models, and insurance company/policy numbers. Photograph wide angles showing vehicle positions relative to lane markings and traffic signs, plus close-ups of all four corners of every vehicle involved. If independent witnesses stopped, ask politely for their name and phone number—neutral witness statements often resolve disputed right-of-way claims."
            ),
            ChapterSection(
                title = "5.3 Police Reports, Adjusters, and Repair Estimates",
                body = "When police attend or you file a station/online report (such as a police accident report in the UAE, US/Canada crash report, or UK/India incident reference), record the report number and officer/station details. Notify your insurer promptly through their official hotline, portal, or app—delayed notice can violate policy conditions. Your insurer assigns a claim reference and adjuster or surveyor to inspect damage. Keep every receipt for towing, emergency storage, medical visits, and temporary transport in one organized folder."
            ),
            ChapterSection(
                title = "5.4 What Not to Say or Sign Roadside",
                body = "Be courteous and check on everyone's wellbeing, but avoid speculating about speed, blaming yourself, or signing informal cash-settlement waivers at the roadside. Shock and incomplete visibility often hide who had the right of way or whether underlying frame damage exists beneath a clean-looking bumper. Let factual photos, official reports, and your insurer's investigation establish liability."
            )
        ),
        practicalExamples = listOf(
            "Example A: After a low-speed intersection bump, both drivers say 'it's fine' and drive off without exchanging details or photos. Two days later, the other driver reports hidden trunk sensor damage and claims you backed into them. Without scene photos or witness info, disputing the version of events is far harder.",
            "Example B: A driver uses InsureWise's Claim Preparation Assistant right after moving to safety: checking off injuries, logging exact street cross-names, attaching 6 wide and close-up photos, noting one bystander's phone number, and exporting a clean PDF summary to reference when calling the insurer's official claims line."
        ),
        terminology = listOf(
            "First Notice of Loss (FNOL)" to "Your initial official report to the insurer notifying them an incident occurred.",
            "Claims Adjuster / Surveyor" to "The insurer-assigned specialist who inspects damage, reviews facts, and evaluates coverage.",
            "Subrogation" to "The insurer's right, after paying your claim, to pursue recovery from an at-fault third party or their insurer.",
            "Total Loss / Write-Off" to "When repair cost plus salvage exceeds a threshold percentage of the car's market value."
        ),
        commonMistakes = listOf(
            "Taking only tight close-up dent photos without wide shots showing traffic lanes and intersection context.",
            "Waiting weeks to notify the insurer after an incident.",
            "Paying cash to another driver at the roadside without an official receipt or written release.",
            "Leaving personal belongings or dashcam memory cards unprotected before a car is towed."
        ),
        checklist = listOf(
            "Verify everyone is safe and contact emergency services if anyone is hurt or traffic is hazardous.",
            "Capture wide scene photos, license plates, damage close-ups, and weather/road signs.",
            "Collect other driver details, insurance info, witness contacts, and any police report number.",
            "Report promptly to your insurer through their official channel—never rely on unverified third parties."
        ),
        keyTakeaways = listOf(
            "Human safety always comes before photos or paperwork.",
            "Wide-angle plus close-up photos and witness contacts provide objective clarity later.",
            "Prompt official reporting preserves your rights under policy conditions.",
            "Avoid informal roadside blame or cash settlements without proper documentation."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "What should be your very first priority immediately after a road collision?",
                options = listOf(
                    "Arguing over who had the green light",
                    "Checking for injuries and moving to a safe area if possible",
                    "Searching online for aftermarket bumper prices",
                    "Posting photos on social media"
                ),
                correctOptionIndex = 1,
                explanation = "Physical safety and emergency medical attention always come before evidence collection or repairs."
            ),
            ChapterQuizQuestion(
                question = "Why are wide-angle scene photos just as important as close-up damage photos?",
                options = listOf(
                    "They make the car look cleaner",
                    "They show lane markings, traffic signs, and vehicle positions in context",
                    "They replace the need for a driver's license",
                    "They guarantee zero deductible"
                ),
                correctOptionIndex = 1,
                explanation = "Context shots clarify lane placement, signage, and angles of impact alongside close-up damage."
            ),
            ChapterQuizQuestion(
                question = "Does InsureWise's Claim Preparation Assistant submit your claim to an insurer?",
                options = listOf(
                    "Yes, automatically via satellite",
                    "No—it organizes your checklist and PDF summary locally for you to submit via your insurer's official channel",
                    "Only on weekends",
                    "Yes, if you attach two photos"
                ),
                correctOptionIndex = 1,
                explanation = "InsureWise is an independent organizational tool and never auto-submits claims."
            )
        )
    ),
    BookChapter(
        id = 6,
        numberLabel = "Chapter 6",
        title = "Exclusions, Fraud & Policy Mistakes",
        subtitle = "Common exclusions, misrepresentation risks, and avoiding claim denials",
        estimatedMinutes = 8,
        introduction = "Most disputes between policyholders and insurers do not arise from math errors—they arise from exclusions and undisclosed material facts. An exclusion is a specific scenario your contract refuses to cover, even if you carry comprehensive protection. Meanwhile, inaccurate applications, unlicensed drivers, commercial delivery use on a personal policy, or exaggerated repair invoices can void coverage entirely. Learning where boundaries sit keeps your policy trustworthy when you need it most.",
        learningObjectives = listOf(
            "Recognize standard exclusions found in most personal car insurance policies.",
            "Understand material misrepresentation vs honest administrative errors.",
            "Identify fraud warning signs—both staged accidents and inflated claim pitfalls.",
            "Audit your current driving habits against policy conditions."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "6.1 Standard Exclusions Every Driver Should Know",
                body = "Personal motor policies almost universally exclude intentional damage, racing or track-day events, driving under the influence of alcohol or impairing substances, driving without a valid license, normal mechanical wear and tear, and unapproved commercial use such as paid courier delivery or ridesharing without an appropriate endorsement. Flood or off-road exclusions also appear in specific markets (for example, driving off paved roads into desert dunes or floodwaters deliberately). Always check your policy's Exclusions section rather than assuming coverage applies everywhere."
            ),
            ChapterSection(
                title = "6.2 Material Misrepresentation and Undisclosed Changes",
                body = "Insurers rely on 'utmost good faith' or accurate risk disclosure when issuing a policy. 'Fronting'—listing an older relative as the primary driver when a younger driver actually uses the car daily—or falsely claiming the car is parked in a low-theft rural postcode are classic misrepresentation traps. During a major claim, investigators routinely check work addresses, toll records, and primary usage. Misrepresentation can lead to denied claims, rescinded policies, or reduced payouts proportional to the underpaid premium depending on local law."
            ),
            ChapterSection(
                title = "6.3 Protecting Yourself Against Insurance Fraud",
                body = "Fraud raises premiums for everyone and carries severe legal penalties. On the road, watch for 'crash-for-cash' scams where a driver abruptly brake-checks you or waves you into a lane and then accelerates to stage a collision. A dashcam, calm scene photography, and insisting on official police/insurer reporting protect you against fabricated passenger injury claims. On the flip side, never let a repair shop suggest 'padding' an invoice to absorb your deductible—inflating claim figures is insurance fraud."
            ),
            ChapterSection(
                title = "6.4 Keeping Modifications and Commercial Use Disclosed",
                body = "Performance engine tuning, suspension lifts, custom wheels, or commercial signage can change vehicle risk or replacement cost. Likewise, switching from commuting to part-time food delivery or rideshare driving changes the risk profile. A five-minute endorsement call before making changes costs far less than a rejected claim afterward."
            )
        ),
        practicalExamples = listOf(
            "Example A: A driver starts weekend food delivery using a personal-only policy. During a delivery drop-off, they scrape a parked car. Because commercial delivery was excluded without a business/rideshare endorsement, the insurer denies coverage for the trip.",
            "Example B: A policyholder installs expensive custom alloy wheels and stereo gear without notifying the insurer. After theft, the policy pays only standard factory wheel value because custom equipment was unscheduled."
        ),
        terminology = listOf(
            "Exclusion" to "A condition, peril, or use specifically carved out as not covered under the policy.",
            "Material Misrepresentation" to "Providing false or omitted facts significant enough to alter whether or how the insurer priced the policy.",
            "Fronting" to "Falsely naming a lower-risk person as the main driver to obtain a cheaper premium for the actual primary driver.",
            "Commercial / Rideshare Endorsement" to "An add-on extending coverage to paid passenger or delivery trips."
        ),
        commonMistakes = listOf(
            "Assuming personal insurance covers paid delivery apps or ridesharing automatically.",
            "Leaving an older parent listed as the primary driver on a car you drive full time.",
            "Ignoring policy renewal notices when driving license status or vehicle modifications change.",
            "Accepting repair-shop offers to 'hide' your deductible inside an inflated estimate."
        ),
        checklist = listOf(
            "Read the Exclusions page of your current policy and note any driving uses that might conflict.",
            "Confirm primary driver, garaging address, and mileage band are accurate.",
            "Declare aftermarket modifications or rideshare/delivery work before operating.",
            "Never inflate or alter damage details on any claim report."
        ),
        keyTakeaways = listOf(
            "Exclusions define where coverage stops—read them before an incident, not after.",
            "Honest disclosure of primary drivers, garaging, and business/delivery use protects claim validity.",
            "Padding repair invoices or staging losses is illegal insurance fraud.",
            "Dashcams and factual scene notes help defend against staged-accident scams."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "What is 'fronting' in car insurance?",
                options = listOf(
                    "Parking your car facing forward",
                    "Falsely listing a lower-risk driver as the main user when someone else actually drives the car primarily",
                    "Buying glass coverage early",
                    "Paying your annual bill upfront"
                ),
                correctOptionIndex = 1,
                explanation = "Fronting misrepresents the true primary driver and can lead to claim denial or policy cancellation."
            ),
            ChapterQuizQuestion(
                question = "If a personal-only policyholder starts paid courier deliveries without notifying their insurer, what is the risk?",
                options = listOf(
                    "Automatic 50% discount",
                    "Claims occurring during commercial delivery trips may be excluded and denied",
                    "Double liability limits",
                    "Free roadside towing forever"
                ),
                correctOptionIndex = 1,
                explanation = "Commercial delivery is typically excluded under standard personal policies unless endorsed."
            ),
            ChapterQuizQuestion(
                question = "Why should you refuse if a workshop offers to inflate a repair bill to 'cover your deductible'?",
                options = listOf(
                    "It speeds up approval",
                    "Misstating claim costs to an insurer is fraud and can void your claim or trigger legal consequences",
                    "It increases your No-Claims Bonus",
                    "It lowers your taxes"
                ),
                correctOptionIndex = 1,
                explanation = "Exaggerating or falsifying claim invoices is insurance fraud."
            )
        )
    ),
    BookChapter(
        id = 7,
        numberLabel = "Chapter 7",
        title = "Financial Protection & Smart Planning",
        subtitle = "Total cost of ownership, emergency funds, and avoiding over- or under-insuring",
        estimatedMinutes = 8,
        introduction = "Car insurance does not live in isolation from the rest of your household budget. Fuel, routine servicing, tires, parking, tolls, registration, depreciation, and loan payments compete for the same monthly cash flow. Smart financial planning connects insurance choices with emergency reserves: protecting yourself against catastrophic losses you cannot absorb, while avoiding unnecessary over-insurance or high-interest debt caused by under-budgeted deductibles.",
        learningObjectives = listOf(
            "Integrate insurance premiums into total monthly vehicle ownership costs.",
            "Build a deductible emergency buffer so higher deductibles don't create financial strain.",
            "Distinguish catastrophic risks (severe injury liability) from manageable risks (minor cosmetic scuffs).",
            "Identify legitimate ways to reduce total insurance cost without gutting vital protection."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "7.1 Total Cost of Vehicle Ownership",
                body = "Drivers often budget only for a car payment and fuel, treating annual insurance renewals as an ambush. Mapping monthly insurance alongside fuel, scheduled maintenance, parking, and tolls reveals your true vehicle running cost. If insurance rises sharply at renewal, seeing the entire vehicle budget helps you decide whether to re-shop policies, adjust deductibles, eliminate overlapping add-ons (like roadside cover already provided by an auto club or bank card), or reconsider vehicle choice on your next purchase."
            ),
            ChapterSection(
                title = "7.2 Catastrophic vs. Manageable Financial Risk",
                body = "The core rule of smart insurance planning is simple: insure heavily against catastrophic losses that could ruin your finances, and self-insure smaller losses you can pay out of savings. A multi-car injury lawsuit or total theft of a newer financed car is catastrophic; a 300 door dent or towing fee is manageable if you maintain a modest car emergency reserve. Never slash liability limits to save 10 per month while spending that savings on low-impact extras."
            ),
            ChapterSection(
                title = "7.3 The Deductible Emergency Buffer",
                body = "Before raising your deductible to capture lower premiums, set aside the full deductible amount in an accessible savings account. If your deductible is 1,000, keep 1,000 earmarked as your 'self-insured layer'. Once that buffer exists, raising a deductible from 250 to 1,000 becomes a calculated financial trade-off rather than a gamble."
            ),
            ChapterSection(
                title = "7.4 Responsible Ways to Optimize Premiums",
                body = "Legitimate cost optimization focuses on risk reduction and clean comparisons: comparing 3–4 standardized quotes at least 21–30 days before renewal, verifying accurate annual mileage (low-mileage drivers sometimes qualify for reduced tiers), removing duplicate roadside or rental cover, bundling where genuine discounts exist, and maintaining a continuous claims-free record without policy lapses. Avoid cutting coverage blindly without reading what protection disappears."
            )
        ),
        practicalExamples = listOf(
            "Example A: A household spends 140/month on insurance, 180 on fuel, 75 on maintenance reserve, and 45 on parking—440/month total vehicle cost (5,280/year). Insurance represents 31.8% of running costs. Seeing this full picture encourages setting aside 140/month in a sinking fund for annual lump-sum payment, avoiding 90/year in monthly installment fees.",
            "Example B: A driver compares keeping collision on a 16-year-old car worth 2,000 with a 1,000 deductible at 450/year vs keeping high liability limits and banking the 450/year into a replacement fund. After two years, they hold 900 toward any repair or next vehicle."
        ),
        terminology = listOf(
            "Self-Insurance" to "Deliberately retaining smaller, affordable financial risks through personal savings instead of paying an insurer to cover them.",
            "Sinking Fund" to "Setting aside a small monthly amount into savings to pay large annual bills (like annual insurance renewals) without installment fees.",
            "Policy Lapse" to "An uninsured gap between expiration and renewal, which often triggers higher future premiums.",
            "Total Cost of Ownership (TCO)" to "Combined cost of owning and operating a vehicle, including insurance, fuel, maintenance, taxes, and fees."
        ),
        commonMistakes = listOf(
            "Slashing third-party liability limits to reduce premiums while keeping low deductibles or cosmetic add-ons.",
            "Letting a policy lapse for a few days—creating legal exposure and higher re-entry rates.",
            "Paying for duplicate roadside assistance across insurer, manufacturer warranty, and auto club.",
            "Treating an annual renewal bill as a surprise rather than saving monthly."
        ),
        checklist = listOf(
            "Enter your current monthly vehicle expenses into InsureWise's Insurance Budget Planner.",
            "Check whether your emergency savings covers at least one full policy deductible.",
            "Audit for duplicate add-ons (roadside, rental, travel medical) you already hold elsewhere.",
            "Create a monthly sinking fund transfer if paying annually saves installment fees."
        ),
        keyTakeaways = listOf(
            "Prioritize protecting against catastrophic liability and major loss over minor conveniences.",
            "A funded deductible buffer unlocks lower-premium higher-deductible options safely.",
            "Monthly sinking funds eliminate installment surcharges while smoothing cash flow.",
            "Continuous coverage without lapses preserves discounts and legal compliance."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "Which risk should generally have the highest protection priority in a motor budget?",
                options = listOf(
                    "Small windshield wiper wear",
                    "Catastrophic third-party injury and property liability",
                    "Car wash expenses",
                    "Key fob battery replacement"
                ),
                correctOptionIndex = 1,
                explanation = "Severe injury or multi-vehicle property claims can cause life-altering debt far exceeding personal savings."
            ),
            ChapterQuizQuestion(
                question = "What is the purpose of a 'deductible emergency buffer'?",
                options = listOf(
                    "To eliminate all traffic tickets",
                    "To ensure you can comfortably pay your chosen deductible in cash if a claim occurs",
                    "To replace third-party liability",
                    "To avoid registering your car"
                ),
                correctOptionIndex = 1,
                explanation = "Holding your deductible amount in savings prevents an accident from forcing high-interest borrowing."
            ),
            ChapterQuizQuestion(
                question = "Why can setting aside a monthly sinking fund to pay annually save money?",
                options = listOf(
                    "It avoids monthly installment fees charged by some insurers",
                    "It doubles your car's horsepower",
                    "It makes claims tax-exempt everywhere",
                    "It guarantees zero rate increases forever"
                ),
                correctOptionIndex = 0,
                explanation = "Paying annually upfront frequently avoids monthly installment or financing surcharges."
            )
        )
    ),
    BookChapter(
        id = 8,
        numberLabel = "Chapter 8",
        title = "Renewals, Documentation & Long-Term Protection",
        subtitle = "Renewal checklists, organizing certificates, and tracking key dates",
        estimatedMinutes = 8,
        introduction = "Insurance protection does not end once you buy a policy. Every renewal cycle brings potential rate increases, quiet wording changes, or life changes—such as a teenager getting licensed, a new commute, or paying off a car loan. Keeping your policy documents, payment receipts, No-Claims Discount proofs, and renewal reminders organized locally prevents accidental coverage lapses and empowers calm, early comparison shopping weeks before your policy expires.",
        learningObjectives = listOf(
            "Run a structured 30-day pre-renewal review before automatic renewal locks in.",
            "Organize essential motor documents: schedules, certificates, receipts, estimates, and claim correspondence.",
            "Protect No-Claims Discount / claim-free proof when switching insurers or moving.",
            "Set recurring reminders for renewals, policy reviews, and payment due dates."
        ),
        mainSections = listOf(
            ChapterSection(
                title = "8.1 Why Auto-Renewal Deserves a 30-Day Checkup",
                body = "Many insurers send renewal notices 21 to 45 days before expiration and automatically renew policies unless you cancel or modify terms. While auto-renewal prevents accidental uninsured driving, passively accepting it can leave you paying steadily rising renewal rates or outdated terms. A quick annual review 30 days early gives you enough lead time to compare competing quotes, verify vehicle valuation/IDV, confirm driver records, and update mileage."
            ),
            ChapterSection(
                title = "8.2 Building a Clean Local Document Archive",
                body = "During a roadside stop, loan refinance, vehicle sale, or claim dispute, searching scattered emails wastes precious time. Maintain a structured archive containing: (1) Current Policy Schedule / Declarations Page, (2) Statutory Certificate or Insurance ID Card, (3) Renewal Notices from prior years, (4) Payment Receipts showing continuous coverage, (5) Claim correspondence and repair estimates, and (6) No-Claims Bonus / Certificate of Currency letters when switching insurers. Keeping local copies stored securely on your device ensures availability even without cellular signal."
            ),
            ChapterSection(
                title = "8.3 Switching Insurers Without Creating a Coverage Gap",
                body = "If you switch insurers at renewal, never leave even a single midnight-to-noon gap between the old policy ending and the new policy starting. Confirm the exact expiration hour (often 12:01 AM or 11:59 PM local time depending on contract wording), bind the new policy first, save the new certificate, and cancel auto-renewal on the outgoing policy in writing—keeping the cancellation confirmation receipt."
            ),
            ChapterSection(
                title = "8.4 Long-Term Habit: Annual Protection Audit",
                body = "Set two recurring reminders: one 30 days before renewal to shop and review coverages, and one on your payment/renewal date to confirm the new certificate is active and archived. Over five to ten years of car ownership, these simple administrative habits protect your claim-free record, eliminate late fees, and keep your coverage aligned with your real life."
            )
        ),
        practicalExamples = listOf(
            "Example A: A policyholder receives a renewal notice showing a 22% price jump. Because they set a 30-day reminder in InsureWise, they pull their archived Policy Schedule, enter two competing quotes in the Comparison Tool, confirm identical liability and deductible terms, and switch smoothly with zero coverage gap.",
            "Example B: When selling a car or moving countries, having archived NCB / Certificate of Currency letters and payment receipts makes proving years of claim-free driving dramatically easier (subject to receiving insurer rules)."
        ),
        terminology = listOf(
            "Renewal Notice" to "The advance notice showing proposed next-term premium, limits, and auto-renewal instructions.",
            "Grace Period" to "A limited post-due window offered on some policies for late payment—never guaranteed and varies locally.",
            "Certificate of Currency / NCB Proof" to "Official insurer confirmation of active coverage or claim-free years.",
            "Binder / Cover Note" to "Temporary proof of insurance issued while final policy documents are processed."
        ),
        commonMistakes = listOf(
            "Waiting until the final day before expiration to compare renewal quotes.",
            "Forgetting to cancel auto-renewal in writing after switching to a new insurer, causing double billing.",
            "Discarding old claim letters or NCB proof before the new insurer confirms discount verification.",
            "Relying solely on an insurer's web portal without keeping an offline local copy."
        ),
        checklist = listOf(
            "Set a 30-day pre-renewal reminder and a renewal-day verification reminder in InsureWise.",
            "Upload or attach your current Policy Schedule, Certificate, and latest Receipt into the Document Organizer.",
            "Verify your vehicle mileage, drivers, and address before every renewal.",
            "When switching insurers, overlap-check effective timestamps and save written cancellation proof."
        ),
        keyTakeaways = listOf(
            "Reviewing renewals 30 days early gives you leverage to compare without rushing.",
            "Offline local document storage ensures certificates and receipts are always accessible.",
            "Prevent coverage lapses by confirming exact start/end times whenever switching insurers.",
            "Recurring reminders turn smart insurance management into an effortless yearly routine."
        ),
        quiz = listOf(
            ChapterQuizQuestion(
                question = "When is the ideal time to review your renewal notice and compare alternative quotes?",
                options = listOf(
                    "One week after your policy expires",
                    "About 21 to 30 days before the renewal date",
                    "Only after an accident occurs",
                    "Never, if auto-renewal is enabled"
                ),
                correctOptionIndex = 1,
                explanation = "Reviewing 21–30 days early avoids rushed decisions and helps avoid last-minute coverage gaps."
            ),
            ChapterQuizQuestion(
                question = "If you switch insurers at renewal, what important step prevents double billing?",
                options = listOf(
                    "Ignore emails from the old insurer",
                    "Cancel auto-renewal on the outgoing policy in writing and save confirmation after the new policy is active",
                    "Delete your bank app",
                    "Change your license plate"
                ),
                correctOptionIndex = 1,
                explanation = "Always confirm the new policy is bound and cancel auto-renewal with the previous insurer in writing."
            ),
            ChapterQuizQuestion(
                question = "Why keep local offline copies of your insurance certificate and receipts?",
                options = listOf(
                    "So you can access proof roadside or during emergencies even with poor mobile connectivity",
                    "Because it reduces fuel consumption",
                    "Because offline PDFs increase your credit score",
                    "To replace vehicle registration plates"
                ),
                correctOptionIndex = 0,
                explanation = "Local copies remain accessible during roadside stops, travel, or insurer portal outages."
            )
        )
    )
)
