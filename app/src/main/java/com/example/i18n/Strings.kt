package com.example.i18n

import com.example.contracts.AppLanguage
import com.example.contracts.DataState
import com.example.contracts.DisplayCurrency
import com.example.contracts.EntityType
import com.example.contracts.FreshnessState
import com.example.contracts.MetricUnit
import com.example.contracts.MetricValue
import com.example.contracts.SourceClass
import com.example.contracts.WorkflowStatus
import java.text.NumberFormat
import java.util.Locale

object ThreadicaStrings {
    fun t(lang: AppLanguage, vi: String, en: String): String =
        if (lang == AppLanguage.VI) vi else en

    fun sourceClassLabel(lang: AppLanguage, sourceClass: SourceClass): String = when (sourceClass) {
        SourceClass.PUBLISHED -> t(lang, "Công bố", "Published")
        SourceClass.OBSERVED -> t(lang, "Quan sát", "Observed")
        SourceClass.ESTIMATED -> t(lang, "Ước tính", "Estimated")
        SourceClass.DERIVED -> t(lang, "Suy diễn", "Derived")
    }

    fun freshnessLabel(lang: AppLanguage, state: FreshnessState): String = when (state) {
        FreshnessState.FRESH -> t(lang, "Dữ liệu mới", "Fresh")
        FreshnessState.PARTIAL -> t(lang, "Một phần nguồn", "Partial source")
        FreshnessState.STALE -> t(lang, "Dữ liệu cũ", "Stale data")
    }

    fun entityTypeLabel(lang: AppLanguage, type: EntityType): String = when (type) {
        EntityType.PRODUCT -> t(lang, "Sản phẩm", "Product")
        EntityType.NICHE -> t(lang, "Ngách / Tag", "Niche / Tag")
        EntityType.TREND -> t(lang, "Xu hướng", "Trend")
        EntityType.NEWS -> t(lang, "Tin tức", "News")
        EntityType.SHOP -> t(lang, "Cửa hàng", "Shop")
        EntityType.SEASON -> t(lang, "Mùa vụ", "Season")
    }

    fun workflowStatusLabel(lang: AppLanguage, status: WorkflowStatus): String = when (status) {
        WorkflowStatus.INBOX -> t(lang, "Hộp thư đến", "Inbox")
        WorkflowStatus.RESEARCHING -> t(lang, "Đang nghiên cứu", "Researching")
        WorkflowStatus.SHORTLISTED -> t(lang, "Chọn lọc", "Shortlisted")
        WorkflowStatus.SENT_TO_INKICA -> t(lang, "Đã gửi Inkica", "Sent to Inkica")
        WorkflowStatus.ARCHIVED -> t(lang, "Lưu trữ", "Archived")
    }

    fun formatMoney(minorUnits: Long?, currency: DisplayCurrency): String {
        if (minorUnits == null) return "—"
        val usdAmount = minorUnits / 100.0
        return when (currency) {
            DisplayCurrency.USD -> String.format(Locale.US, "$%.2f", usdAmount)
            DisplayCurrency.VND -> {
                val vnd = (usdAmount * 25400).toLong()
                val formatted = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(vnd)
                "${formatted}₫"
            }
        }
    }

    fun formatMetricValue(
        metric: MetricValue,
        lang: AppLanguage,
        currency: DisplayCurrency
    ): String {
        // BR-001 & BR-002: Missing or insufficient history is NEVER formatted as 0 or 0%
        if (metric.state == DataState.MISSING || metric.state == DataState.INSUFFICIENT_HISTORY) {
            return "—"
        }
        return when (metric.unit) {
            MetricUnit.MONEY -> formatMoney(metric.minorUnits, currency)
            MetricUnit.PERCENT -> metric.numericValue?.let { v ->
                val sign = if (v > 0) "+" else ""
                String.format(Locale.US, "%s%.0f%%", sign, v)
            } ?: "—"
            MetricUnit.COUNT -> metric.numericValue?.let { v ->
                NumberFormat.getNumberInstance(Locale.US).format(v.toLong())
            } ?: "—"
            MetricUnit.RANK -> metric.numericValue?.let { v -> "#${v.toInt()}" } ?: "—"
            MetricUnit.DAYS -> metric.numericValue?.let { v ->
                t(lang, "${v.toInt()} ngày", "${v.toInt()}d")
            } ?: "—"
            MetricUnit.TEXT -> metric.textValue ?: "—"
        }
    }

    fun dataStateHint(lang: AppLanguage, state: DataState): String? = when (state) {
        DataState.MISSING -> t(lang, "Chưa có dữ liệu từ nguồn", "Data not available from source")
        DataState.INSUFFICIENT_HISTORY -> t(
            lang,
            "Chưa đủ 2 lần chụp để tính tăng trưởng",
            "Need at least 2 snapshots for growth"
        )
        DataState.STALE -> t(lang, "Bản chụp gần nhất đã cũ", "Latest snapshot is stale")
        DataState.AVAILABLE -> null
    }
}
