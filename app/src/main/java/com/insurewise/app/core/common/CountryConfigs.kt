package com.insurewise.app.core.common

data class CountryConfig(
    val code: String,
    val name: String,
    val currencyCode: String,
    val currencySymbol: String,
    val deductibleTerm: String,
    val liabilityTerm: String,
    val collisionTerm: String,
    val comprehensiveTerm: String,
    val personalInjuryTerm: String,
    val uninsuredTerm: String,
    val glassTerm: String,
    val documentTerms: List<String>,
    val regionalWarning: String
)

object CountryConfigs {
    val all: List<CountryConfig> = listOf(
        CountryConfig(
            code = "US",
            name = "United States",
            currencyCode = "USD",
            currencySymbol = "$",
            deductibleTerm = "Deductible",
            liabilityTerm = "Bodily Injury & Property Damage Liability",
            collisionTerm = "Collision Coverage",
            comprehensiveTerm = "Comprehensive (Other-Than-Collision)",
            personalInjuryTerm = "PIP / Medical Payments (MedPay)",
            uninsuredTerm = "Uninsured / Underinsured Motorist (UM/UIM)",
            glassTerm = "Windshield & Glass",
            documentTerms = listOf("Declarations Page", "Insurance ID Card", "Binder", "Claim Release"),
            regionalWarning = "Minimum liability limits, no-fault PIP rules, and UM/UIM requirements vary by state and require local confirmation."
        ),
        CountryConfig(
            code = "GB",
            name = "United Kingdom",
            currencyCode = "GBP",
            currencySymbol = "£",
            deductibleTerm = "Excess (Compulsory + Voluntary)",
            liabilityTerm = "Third-Party Liability",
            collisionTerm = "Accidental Damage (Comprehensive)",
            comprehensiveTerm = "Third-Party, Fire & Theft / Comprehensive",
            personalInjuryTerm = "Personal Accident Cover",
            uninsuredTerm = "Uninsured Driver Promise",
            glassTerm = "Windscreen Cover",
            documentTerms = listOf("Certificate of Motor Insurance", "Policy Schedule", "No-Claims Discount (NCD) Proof"),
            regionalWarning = "Statutory minimum cover and No-Claims Discount rules differ by insurer; exact legal requirements require local confirmation."
        ),
        CountryConfig(
            code = "CA",
            name = "Canada",
            currencyCode = "CAD",
            currencySymbol = "CA$",
            deductibleTerm = "Deductible",
            liabilityTerm = "Third-Party Liability",
            collisionTerm = "Collision or Upset",
            comprehensiveTerm = "Comprehensive / Specified Perils",
            personalInjuryTerm = "Statutory Accident Benefits",
            uninsuredTerm = "Uninsured Automobile Coverage",
            glassTerm = "Glass & Windshield Endorsement",
            documentTerms = listOf("Pink Card (Liability Card)", "Certificate of Insurance", "Endorsement Summary"),
            regionalWarning = "Auto insurance systems (public vs private, DCPD, and mandatory minimums) vary by province or territory and require local confirmation."
        ),
        CountryConfig(
            code = "AU",
            name = "Australia",
            currencyCode = "AUD",
            currencySymbol = "A$",
            deductibleTerm = "Excess (Basic + Age/Special)",
            liabilityTerm = "Third-Party Property & CTP",
            collisionTerm = "Comprehensive Own-Damage",
            comprehensiveTerm = "Third-Party Fire & Theft / Comprehensive",
            personalInjuryTerm = "Compulsory Third Party (CTP) Injury",
            uninsuredTerm = "Uninsured Motorist Extension",
            glassTerm = "Windscreen & Window Glass",
            documentTerms = listOf("Product Disclosure Statement (PDS)", "Certificate of Currency", "CTP Green Slip / Registration"),
            regionalWarning = "CTP injury schemes and registration rules differ across Australian states and territories and require local confirmation."
        ),
        CountryConfig(
            code = "IN",
            name = "India",
            currencyCode = "INR",
            currencySymbol = "₹",
            deductibleTerm = "Compulsory & Voluntary Deductible",
            liabilityTerm = "Third-Party Liability (TP)",
            collisionTerm = "Own Damage (OD) Cover",
            comprehensiveTerm = "Comprehensive Package / Zero-Dep Add-on",
            personalInjuryTerm = "Personal Accident (PA) Owner-Driver",
            uninsuredTerm = "Hit-and-Run / TP Extension",
            glassTerm = "Glass & Fiber Add-on",
            documentTerms = listOf("Policy Schedule", "Pollution Under Control (PUC)", "Form 28/29/30 / NCB Certificate"),
            regionalWarning = "Motor vehicle statutory rules, IDV valuation, and add-on eligibility vary by insurer and regulator updates and require local confirmation."
        ),
        CountryConfig(
            code = "PK",
            name = "Pakistan",
            currencyCode = "PKR",
            currencySymbol = "Rs ",
            deductibleTerm = "Deductible / Excess",
            liabilityTerm = "Third-Party Act Liability",
            collisionTerm = "Comprehensive / Takaful Own Damage",
            comprehensiveTerm = "Comprehensive / Motor Takaful",
            personalInjuryTerm = "Driver & Passenger PA Benefit",
            uninsuredTerm = "Third-Party Recovery / Uninsured",
            glassTerm = "Windscreen Cover",
            documentTerms = listOf("Insurance Certificate / Takaful Cover Note", "Policy Schedule", "Surveyor Report"),
            regionalWarning = "Conventional and Takaful motor policy terms, depreciation scales, and provincial rules require local confirmation."
        ),
        CountryConfig(
            code = "AE",
            name = "United Arab Emirates",
            currencyCode = "AED",
            currencySymbol = "AED ",
            deductibleTerm = "Excess / Deductible",
            liabilityTerm = "Third-Party Liability",
            collisionTerm = "Comprehensive Agency / Non-Agency Repair",
            comprehensiveTerm = "Comprehensive Motor Insurance",
            personalInjuryTerm = "Driver & Passenger Personal Accident",
            uninsuredTerm = "Natural Perils / Off-Road Extension",
            glassTerm = "Windscreen & Glass Cover",
            documentTerms = listOf("Motor Insurance Certificate", "Unified Policy Schedule", "Police Accident Report (Green/Red/White)"),
            regionalWarning = "Unified motor policy tariffs, GCC extensions, and police report procedures vary by emirate and require local confirmation."
        ),
        CountryConfig(
            code = "OTHER",
            name = "Other / Global",
            currencyCode = "USD",
            currencySymbol = "$",
            deductibleTerm = "Deductible / Excess",
            liabilityTerm = "Third-Party Liability",
            collisionTerm = "Collision / Own Damage",
            comprehensiveTerm = "Comprehensive / Non-Collision",
            personalInjuryTerm = "Personal Injury / Medical",
            uninsuredTerm = "Uninsured Driver Protection",
            glassTerm = "Windshield / Glass Cover",
            documentTerms = listOf("Policy Schedule", "Certificate of Insurance", "Renewal Notice", "Claim Receipt"),
            regionalWarning = "Mandatory coverage limits, claims deadlines, and tax rules vary by jurisdiction and require local confirmation."
        )
    )

    fun byCode(code: String): CountryConfig =
        all.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: all.last()

    fun formatMoney(amount: Double, symbol: String): String {
        val absValue = kotlin.math.abs(amount)
        val formatted = String.format(java.util.Locale.US, "%,.2f", absValue)
        return if (amount < 0) "-$symbol$formatted" else "$symbol$formatted"
    }
}
