package com.gp.ancshield.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// CLINICAL DAYLIGHT PALETTE (Medical-Grade Executive System)
// ============================================================================

// Background Canvas & Surface Cards
val ClinicalAlabasterBg = Color(0xFFF6F8FA)      // Cool Alabaster Background Canvas (#F6F8FA)
val ClinicalCardSurface = Color(0xFFFFFFFF)      // Pure White Surface Card (#FFFFFF)
val ClinicalHairlineBorder = Color(0xFFE2E8F0)   // Subtle 1.dp Hairline Border (#E2E8F0)
val ClinicalSubtleSurface = Color(0xFFF8FAFC)    // Secondary Card / Chip Surface (#F8FAFC)

// AMOLED Dark Mode Surfaces
val AmoledDarkBg = Color(0xFF000000)             // True AMOLED Black Canvas (#000000)
val AmoledDarkCardSurface = Color(0xFF0B111E)    // Elevated Clinical Slate Card (#0B111E)
val AmoledDarkBorder = Color(0xFF1E293B)         // Dark Mode 1.dp Hairline Border (#1E293B)
val AmoledDarkPrimaryText = Color(0xFFF8FAFC)
val AmoledDarkSecondaryText = Color(0xFF94A3B8)

// Bilingual Typography Hierarchy Colors
val ClinicalPrimaryText = Color(0xFF0F172A)      // Primary Gujarati Title (#0F172A)
val ClinicalSecondaryText = Color(0xFF64748B)    // Concise English Subtitle (#64748B)
val ClinicalMutedText = Color(0xFF94A3B8)

// Primary Brand: Deep Medical Teal & Soft Mint Container
val MedicalTealPrimary = Color(0xFF0F6E6E)       // Deep Medical Teal (#0F6E6E)
val MedicalTealDark = Color(0xFF0B5353)
val SoftMintContainer = Color(0xFFE6F4F1)        // Soft Mint Container (#E6F4F1)
val SoftMintBorder = Color(0xFFBCE3DB)

// Semantic Status Pills
// 1. Safe / Normal: #15803D on #DCFCE7
val StatusSafeText = Color(0xFF15803D)
val StatusSafeBg = Color(0xFFDCFCE7)
val StatusSafeBorder = Color(0xFFBBF7D0)

// 2. Warning / Due: #B45309 on #FEF3C7
val StatusWarningText = Color(0xFFB45309)
val StatusWarningBg = Color(0xFFFEF3C7)
val StatusWarningBorder = Color(0xFFFDE68A)

// 3. High-Risk / Critical: #B91C1C on #FEE2E2
val StatusCriticalText = Color(0xFFB91C1C)
val StatusCriticalBg = Color(0xFFFEE2E2)
val StatusCriticalBorder = Color(0xFFFECACA)

// 4. AI Accent: #4338CA on #EEF2FF
val StatusAiText = Color(0xFF4338CA)
val StatusAiBg = Color(0xFFEEF2FF)
val StatusAiBorder = Color(0xFFC7D2FE)

// Warm Gold Accent for Shield Emblem & Highlights
val ClinicalWarmGold = Color(0xFFF59E0B)

// ============================================================================
// LEGACY / MAPPED TOKENS (Aligned to Clinical Daylight System)
// ============================================================================

// Neutral Slate / Alabaster Mapping
val Stone50 = ClinicalAlabasterBg                // #F6F8FA Cool Alabaster
val Stone100 = Color(0xFFF1F5F9)                 // Soft Slate Fill
val Stone200 = ClinicalHairlineBorder            // #E2E8F0 1.dp Hairline Border
val Stone300 = Color(0xFFCBD5E1)
val Stone400 = Color(0xFF94A3B8)
val Stone500 = ClinicalSecondaryText             // #64748B Secondary Subtitle
val Stone600 = ClinicalSecondaryText             // #64748B Secondary Subtitle
val Stone700 = Color(0xFF334155)
val Stone800 = Color(0xFF1E293B)
val Stone900 = ClinicalPrimaryText               // #0F172A Primary Title

// Deep Medical Teal Mapping (#0F6E6E & #E6F4F1)
val Teal50 = SoftMintContainer                   // #E6F4F1 Soft Mint Container
val Teal100 = SoftMintContainer                  // #E6F4F1
val Teal200 = SoftMintBorder                     // #BCE3DB
val Teal500 = Color(0xFF138484)
val Teal600 = MedicalTealPrimary                 // #0F6E6E Deep Medical Teal
val Teal700 = MedicalTealPrimary                 // #0F6E6E Deep Medical Teal
val Teal800 = MedicalTealDark                    // #0B5353
val Teal900 = Color(0xFF083D3D)

// Safe / Normal Status Mapping (#15803D on #DCFCE7)
val Emerald50 = StatusSafeBg                     // #DCFCE7
val Emerald100 = StatusSafeBorder                // #BBF7D0
val Emerald600 = StatusSafeText                  // #15803D
val Emerald700 = StatusSafeText                  // #15803D

// High-Risk / Critical Status Mapping (#B91C1C on #FEE2E2)
val Rose50 = StatusCriticalBg                    // #FEE2E2
val Rose100 = StatusCriticalBg                   // #FEE2E2
val Rose200 = StatusCriticalBorder               // #FECACA
val Rose500 = Color(0xFFDC2626)
val Rose600 = StatusCriticalText                 // #B91C1C
val Rose700 = StatusCriticalText                 // #B91C1C
val Rose800 = Color(0xFF991B1B)
val Rose900 = Color(0xFF7F1D1D)

// Warning / Due Status Mapping (#B45309 on #FEF3C7)
val Amber50 = StatusWarningBg                    // #FEF3C7
val Amber100 = StatusWarningBg                   // #FEF3C7
val Amber200 = StatusWarningBorder               // #FDE68A
val Amber500 = Color(0xFFD97706)
val Amber600 = StatusWarningText                 // #B45309
val Amber700 = StatusWarningText                 // #B45309
val Amber800 = Color(0xFF92400E)

// AI Accent & Clinical Blue/Indigo Mapping (#4338CA on #EEF2FF)
val Blue50 = StatusAiBg                          // #EEF2FF
val Blue100 = StatusAiBorder                     // #C7D2FE
val Blue600 = StatusAiText                       // #4338CA
val Blue700 = StatusAiText                       // #4338CA

val Violet50 = StatusAiBg                        // #EEF2FF
val Violet100 = StatusAiBorder                   // #C7D2FE
val Violet600 = StatusAiText                     // #4338CA
val Violet700 = StatusAiText                     // #4338CA

val Indigo600 = StatusAiText                     // #4338CA
val Purple600 = StatusAiText                     // #4338CA
