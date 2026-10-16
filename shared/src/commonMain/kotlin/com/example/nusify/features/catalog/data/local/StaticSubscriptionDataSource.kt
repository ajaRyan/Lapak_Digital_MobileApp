package com.example.nusify.features.catalog.data.local

import com.example.nusify.features.catalog.domain.model.ActiveSubscriptionSummary
import com.example.nusify.features.catalog.domain.model.PackageDiscount
import com.example.nusify.features.catalog.domain.model.PackageFeature
import com.example.nusify.features.catalog.domain.model.PlatformFeature
import com.example.nusify.features.catalog.domain.model.SubscriptionPlan

object StaticSubscriptionDataSource {

    val dummyActiveSubscription: ActiveSubscriptionSummary = ActiveSubscriptionSummary(
        subscriptionCode = "SUB-2026-001",
        planName = "Basic Web Plan",
        domainName = "tokosaya.com",
        status = "active",
        remainingDays = 45
    )

    val supportedDurations: List<Int> = listOf(1, 3, 6, 12)

    val subscriptionPlans: List<SubscriptionPlan> = listOf(
        SubscriptionPlan(
            id = "plan-basic-uuid",
            planName = "Basic Web Plan",
            monthlyPrice = 500_000.0,
            description = "Solusi tepat bagi UMKM dan portofolio profesional untuk memulai kehadiran digital yang cepat dan terpercaya.",
            isRecommended = false,
            features = listOf(
                PackageFeature(
                    id = "feat-b-1",
                    planId = "plan-basic-uuid",
                    featureName = "5 Halaman Website Responsif",
                    featureValue = "5 Halaman",
                    displayOrder = 1
                ),
                PackageFeature(
                    id = "feat-b-2",
                    planId = "plan-basic-uuid",
                    featureName = "Gratis SSL Certificate",
                    featureValue = "Let's Encrypt",
                    displayOrder = 2
                ),
                PackageFeature(
                    id = "feat-b-3",
                    planId = "plan-basic-uuid",
                    featureName = "Standard Cloud Hosting (10GB NVMe)",
                    featureValue = "10 GB",
                    displayOrder = 3
                ),
                PackageFeature(
                    id = "feat-b-4",
                    planId = "plan-basic-uuid",
                    featureName = "Domain .com / .id Gratis (1 Tahun)",
                    featureValue = "Termasuk",
                    displayOrder = 4
                )
            ),
            discounts = listOf(
                PackageDiscount("disc-b-3", "plan-basic-uuid", 3, 5.0),
                PackageDiscount("disc-b-6", "plan-basic-uuid", 6, 10.0),
                PackageDiscount("disc-b-12", "plan-basic-uuid", 12, 20.0)
            )
        ),
        SubscriptionPlan(
            id = "plan-ecom-uuid",
            planName = "E-Commerce Plan",
            monthlyPrice = 1_500_000.0,
            description = "Dirancang untuk toko online dan bisnis bertumbuh dengan integrasi payment gateway dan katalog produk tanpa batas.",
            isRecommended = true,
            features = listOf(
                PackageFeature(
                    id = "feat-e-1",
                    planId = "plan-ecom-uuid",
                    featureName = "Katalog Produk Unlimited",
                    featureValue = "Unlimited",
                    displayOrder = 1
                ),
                PackageFeature(
                    id = "feat-e-2",
                    planId = "plan-ecom-uuid",
                    featureName = "Payment Gateway (QRIS, VA, Kartu Kredit)",
                    featureValue = "Siap Pakai",
                    displayOrder = 2
                ),
                PackageFeature(
                    id = "feat-e-3",
                    planId = "plan-ecom-uuid",
                    featureName = "Premium High-Speed Hosting (50GB NVMe)",
                    featureValue = "50 GB",
                    displayOrder = 3
                ),
                PackageFeature(
                    id = "feat-e-4",
                    planId = "plan-ecom-uuid",
                    featureName = "Auto Backup Mingguan & Proteksi Spam",
                    featureValue = "Otomatis",
                    displayOrder = 4
                )
            ),
            discounts = listOf(
                PackageDiscount("disc-e-3", "plan-ecom-uuid", 3, 5.0),
                PackageDiscount("disc-e-6", "plan-ecom-uuid", 6, 10.0),
                PackageDiscount("disc-e-12", "plan-ecom-uuid", 12, 20.0)
            )
        ),
        SubscriptionPlan(
            id = "plan-ent-uuid",
            planName = "Custom Enterprise Plan",
            monthlyPrice = 3_000_000.0,
            description = "Infrastruktur cloud khusus, performa tinggi skala korporat, dan dukungan teknis prioritas 24/7.",
            isRecommended = false,
            features = listOf(
                PackageFeature(
                    id = "feat-c-1",
                    planId = "plan-ent-uuid",
                    featureName = "Arsitektur Kustom & Desain Tailor-Made",
                    featureValue = "Custom",
                    displayOrder = 1
                ),
                PackageFeature(
                    id = "feat-c-2",
                    planId = "plan-ent-uuid",
                    featureName = "Dedicated Cloud Server & Global CDN",
                    featureValue = "Dedicated",
                    displayOrder = 2
                ),
                PackageFeature(
                    id = "feat-c-3",
                    planId = "plan-ent-uuid",
                    featureName = "Dukungan VIP 24/7 & Tim Dedicated",
                    featureValue = "SLA 99.9%",
                    displayOrder = 3
                ),
                PackageFeature(
                    id = "feat-c-4",
                    planId = "plan-ent-uuid",
                    featureName = "Auto Backup Harian & Audit Keamanan",
                    featureValue = "Daily",
                    displayOrder = 4
                )
            ),
            discounts = listOf(
                PackageDiscount("disc-c-3", "plan-ent-uuid", 3, 5.0),
                PackageDiscount("disc-c-6", "plan-ent-uuid", 6, 10.0),
                PackageDiscount("disc-c-12", "plan-ent-uuid", 12, 20.0)
            )
        )
    )

    val platformFeatures: List<PlatformFeature> = listOf(
        PlatformFeature(
            id = "pf-1",
            title = "Pembuatan Website",
            description = "Buat website profesional dengan fitur-fitur dasar yang dibutuhkan bisnis Anda, mudah dan cepat.",
            iconName = "globe",
            category = "Layanan Pengembangan",
            displayOrder = 1
        ),
        PlatformFeature(
            id = "pf-2",
            title = "Versi Desktop",
            description = "Nikmati layanan NuSify langsung dari komputer Anda. Pengalaman penuh tanpa batas browser.",
            iconName = "desktop",
            category = "Platform & Ekosistem",
            displayOrder = 2
        ),
        PlatformFeature(
            id = "pf-3",
            title = "Aplikasi Android",
            description = "Dikembangkan dengan Kotlin Multiplatform agar berjalan mulus dan optimal di perangkat Android.",
            iconName = "android",
            category = "Platform & Ekosistem",
            displayOrder = 3
        ),
        PlatformFeature(
            id = "pf-4",
            title = "Solusi UMKM",
            description = "Layanan langganan software dirancang khusus untuk kebutuhan usaha mikro, kecil, dan menengah.",
            iconName = "umkm",
            category = "Layanan Pengembangan",
            displayOrder = 4
        ),
        PlatformFeature(
            id = "pf-5",
            title = "Mode Offline",
            description = "Tetap produktif meski tanpa koneksi internet dengan dukungan mode offline NuSify.",
            iconName = "offline",
            category = "Keandalan & Keamanan",
            displayOrder = 5
        ),
        PlatformFeature(
            id = "pf-6",
            title = "Keamanan Data",
            description = "Data terenkripsi untuk membantu menjaga keamanan informasi bisnis Anda.",
            iconName = "security",
            category = "Keandalan & Keamanan",
            displayOrder = 6
        ),
        PlatformFeature(
            id = "pf-7",
            title = "Website Portofolio",
            description = "Opsi sekali pembelian website statis (ideal untuk kaum muda yang ingin portofolio online).",
            iconName = "portfolio",
            category = "Layanan Pengembangan",
            displayOrder = 7
        )
    )
}
