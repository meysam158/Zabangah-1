package com.example.domain

/**
 * Configurable billing and rewarded-ad gateway abstraction for Iranian app stores
 * (Cafe Bazaar Poolakey / Myket IAB) and Play-compliant freemium checks.
 *
 * IMPORTANT: No fake VIP activation and no bundled ad SDKs.
 * Store adapters report honest configuration status until merchant RSA/app keys are supplied.
 */
enum class StoreChannel(val titleFa: String, val packageHint: String) {
    CAFE_BAZAAR("کافه‌بازار (Poolakey)", "com.farsitel.bazaar"),
    MYKET("مایکت (IAB)", "ir.mservices.market")
}

data class VipPlan(
    val id: String,
    val titleFa: String,
    val durationDays: Int,
    val priceTomanFormatted: String,
    val badgeFa: String?,
    val descriptionFa: String
)

data class DiamondPack(
    val id: String,
    val amount: Int,
    val priceTomanFormatted: String
)

sealed interface PurchaseAttemptResult {
    data class ConfigurationMissing(val channel: StoreChannel, val messageFa: String) : PurchaseAttemptResult
    data class Success(val planId: String, val expiresAtMillis: Long) : PurchaseAttemptResult
    data class Failed(val reasonFa: String) : PurchaseAttemptResult
}

sealed interface RewardedAdResult {
    data class Unavailable(val reasonFa: String) : RewardedAdResult
    data class RewardEarned(val diamonds: Int) : RewardedAdResult
}

interface StoreBillingGateway {
    val activeChannel: StoreChannel
    val isConfigured: Boolean
    val configurationStatusFa: String

    suspend fun purchaseVipPlan(plan: VipPlan): PurchaseAttemptResult
    suspend fun purchaseDiamondPack(pack: DiamondPack): PurchaseAttemptResult
    suspend fun restorePurchases(): PurchaseAttemptResult
}

interface RewardedAdGateway {
    val isConfigured: Boolean
    val statusFa: String
    suspend fun showRewardedAdForDiamonds(): RewardedAdResult
}

/**
 * Honest production-safe default gateway when Cafe Bazaar RSA key / Myket key / Ad network key
 * are not yet injected via BuildConfig/Secrets. Never fakes VIP activation or ad impressions.
 */
class ConfigurableIranStoreBillingGateway(
    override val activeChannel: StoreChannel = StoreChannel.CAFE_BAZAAR,
    private val merchantKeyConfigured: Boolean = false
) : StoreBillingGateway {

    override val isConfigured: Boolean = merchantKeyConfigured

    override val configurationStatusFa: String
        get() = if (isConfigured) {
            "درگاه ${activeChannel.titleFa} آماده پرداخت است."
        } else {
            "درگاه پرداخت ${activeChannel.titleFa} هنوز کلید تجاری (RSA Key) دریافت نکرده است. برای فعال‌سازی واقعی، کلید فروشگاه را در تنظیمات بیلد قرار دهید."
        }

    override suspend fun purchaseVipPlan(plan: VipPlan): PurchaseAttemptResult {
        return PurchaseAttemptResult.ConfigurationMissing(
            channel = activeChannel,
            messageFa = "اتصال واقعی به ${activeChannel.titleFa} پیکربندی نشده است؛ خرید آزمایشی یا فعال‌سازی جعلی انجام نمی‌شود."
        )
    }

    override suspend fun purchaseDiamondPack(pack: DiamondPack): PurchaseAttemptResult {
        return PurchaseAttemptResult.ConfigurationMissing(
            channel = activeChannel,
            messageFa = "برای خرید ${pack.amount} الماس، پیکربندی کلید ${activeChannel.titleFa} الزامی است."
        )
    }

    override suspend fun restorePurchases(): PurchaseAttemptResult {
        return PurchaseAttemptResult.ConfigurationMissing(
            channel = activeChannel,
            messageFa = "بازیابی خرید نیازمند سرویس فعال ${activeChannel.titleFa} و کلید تجاری معتبر است."
        )
    }
}

class ConfigurableRewardedAdGateway(
    override val isConfigured: Boolean = false
) : RewardedAdGateway {
    override val statusFa: String =
        "شبکه تبلیغات پاداش‌دار (تپسل/ادیوری) در این نسخه پیکربندی نشده است. با تکمیل درس‌ها و چالش روزانه الماس رایگان بگیرید!"

    override suspend fun showRewardedAdForDiamonds(): RewardedAdResult {
        return RewardedAdResult.Unavailable(statusFa)
    }
}

object ZabangahCatalog {
    val vipPlans = listOf(
        VipPlan(
            id = "vip_1m",
            titleFa = "بسته ۱ ماهه ویژه",
            durationDays = 30,
            priceTomanFormatted = "۱۴۹,۰۰۰ تومان",
            badgeFa = null,
            descriptionFa = "دسترسی کامل به تمام واحدهای A1 تا C2، تمرین نامحدود و گزارش پیشرفته"
        ),
        VipPlan(
            id = "vip_3m",
            titleFa = "بسته ویژه ۳ ماهه Zabangah",
            durationDays = 90,
            priceTomanFormatted = "۳۴۹,۰۰۰ تومان",
            badgeFa = "پیشنهاد محبوب • ۲۲٪ تخفیف",
            descriptionFa = "دسترسی کامل به ۵ زبان، تحلیل تلفظ پیشرفته، مرور هوشمند و بدون تبلیغ"
        ),
        VipPlan(
            id = "vip_1y",
            titleFa = "بسته ۱ ساله طلایی",
            durationDays = 365,
            priceTomanFormatted = "۹۹۰,۰۰۰ تومان",
            badgeFa = "۴۵٪ تخفیف + نشان طلایی",
            descriptionFa = "برنامه یادگیری شخصی‌سازی‌شده، دسترسی آفلاین نامحدود و تمام سطوح C2"
        )
    )

    val diamondPacks = listOf(
        DiamondPack("pack_250", 250, "۴۹,۰۰۰ تومان"),
        DiamondPack("pack_600", 600, "۹۹,۰۰۰ تومان"),
        DiamondPack("pack_1500", 1500, "۱۹۹,۰۰۰ تومان")
    )
}
