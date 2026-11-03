package dev.samandar.walletapp.feature.accounts.domain.model

import androidx.compose.ui.graphics.Color
import dev.samandar.walletapp.R

/**
 * Static reference data used while creating and presenting a card account.
 *
 * IDs are persisted in the database. Never rename an existing ID; only append
 * a new catalog entry or migrate stored data deliberately.
 */
enum class CardCatalogRegion {
    UZBEKISTAN,
    INTERNATIONAL,
}

data class PaymentNetwork(
    val id: String,
    val name: String,
    val logoResId: Int? = null,
    val brandColor: Color,
    val region: CardCatalogRegion,
)

data class Bank(
    val id: String,
    val name: String,
    val logoResId: Int? = null,
    val brandColor: Color,
    val region: CardCatalogRegion,
)

object CardCatalog {
    private val uzbekistanPaymentNetworks = listOf(
        PaymentNetwork("uzcard", "UZCARD", R.drawable.uzcard_logo, Color(0xFF1565C0), CardCatalogRegion.UZBEKISTAN),
        PaymentNetwork("humo", "HUMO", R.drawable.humo_logo, Color(0xFF00A89C), CardCatalogRegion.UZBEKISTAN),
    )

    private val internationalPaymentNetworks = listOf(
        PaymentNetwork("visa", "Visa", R.drawable.visacard_logo, Color(0xFF1A1F71), CardCatalogRegion.INTERNATIONAL),
        PaymentNetwork("mastercard", "Mastercard",R.drawable.mastercard_logo, brandColor = Color(0xFFEB001B), region = CardCatalogRegion.INTERNATIONAL),
        PaymentNetwork("unionpay", "UnionPay",R.drawable.unionpay_logo, brandColor = Color(0xFFE21836), region = CardCatalogRegion.INTERNATIONAL),
    )

    /** Uzbekistan-issued cards first, then major international payment networks. */
    val paymentNetworks = uzbekistanPaymentNetworks + internationalPaymentNetworks

    private val uzbekistanBanks = listOf(
        Bank("turonbank", "Turonbank", R.drawable.turonbank_logo, Color(0xFF007A3D), CardCatalogRegion.UZBEKISTAN),
        Bank("kapitalbank", "Kapitalbank", R.drawable.kapitalbank_logo, Color(0xFF00A651), CardCatalogRegion.UZBEKISTAN),
        Bank("ipak-yuli", "Ipak Yo'li Bank", R.drawable.ipak_yoli_logo, Color(0xFF7B1FA2), CardCatalogRegion.UZBEKISTAN),
        Bank("hamkorbank", "Hamkorbank", R.drawable.hamkorbank_logo, Color(0xFFED1C24), CardCatalogRegion.UZBEKISTAN),
        Bank("nbu", "NBU", R.drawable.nbu_logo, Color(0xFF0057A8), CardCatalogRegion.UZBEKISTAN),
        Bank("tbc-uzbekistan", "TBC Bank Uzbekistan", R.drawable.tbc_logo, Color(0xFFFF5F00), CardCatalogRegion.UZBEKISTAN),
        Bank("aloqabank", "Aloqabank", R.drawable.aloqabank_logo, Color(0xFF0072BC), CardCatalogRegion.UZBEKISTAN),
        Bank("anorbank", "Anorbank", R.drawable.anor_logo, Color(0xFFED1C24), CardCatalogRegion.UZBEKISTAN),
        Bank("uzumbank", "Uzum Bank", R.drawable.uzum, Color(0xFF5B39C6), CardCatalogRegion.UZBEKISTAN),
        Bank("infinbank", "InfinBANK", R.drawable.infinbank_logo, Color(0xFF0F766E), CardCatalogRegion.UZBEKISTAN),
        Bank("ipoteka-bank", "Ipoteka Bank", R.drawable.ipotekabank_logo, Color(0xFF1E40AF), CardCatalogRegion.UZBEKISTAN),
        Bank("agrobank", "Agrobank", R.drawable.agrobank_logo, Color(0xFF15803D), CardCatalogRegion.UZBEKISTAN),
        Bank("asakabank", "Asakabank", R.drawable.asakabank_logo, Color(0xFFE11D48), CardCatalogRegion.UZBEKISTAN),
        Bank("sqb", "SQB", R.drawable.sqbbank_logo, Color(0xFF0F766E), CardCatalogRegion.UZBEKISTAN),
        Bank("xalq-bank", "Xalq Bank", R.drawable.xalqbank_logo, Color(0xFF2563EB), CardCatalogRegion.UZBEKISTAN),
    )

    /** Uzbekistan banks first, followed by commonly encountered international issuers. */
    val banks = uzbekistanBanks

    fun network(id: String?): PaymentNetwork? = paymentNetworks.firstOrNull { it.id == id }

    fun bank(id: String?): Bank? = banks.firstOrNull { it.id == id }
}
