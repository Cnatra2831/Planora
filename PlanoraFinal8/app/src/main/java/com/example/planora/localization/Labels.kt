package com.example.planora.localization

import androidx.annotation.StringRes
import com.example.planora.R
import com.example.planora.domain.model.PlanType
import com.example.planora.domain.model.Priority
import com.example.planora.presentation.plans.PlanSort
import com.example.planora.presentation.plans.PlanStatusFilter

@get:StringRes
val PlanType.labelRes: Int get() = when (this) {
    PlanType.STUDY -> R.string.study
    PlanType.PROJECT -> R.string.project
    PlanType.PERSONAL -> R.string.personal
}

@get:StringRes
val Priority.labelRes: Int get() = when (this) {
    Priority.LOW -> R.string.low
    Priority.MEDIUM -> R.string.medium
    Priority.HIGH -> R.string.high
    Priority.URGENT -> R.string.urgent
}

@get:StringRes
val PlanStatusFilter.labelRes: Int get() = when (this) {
    PlanStatusFilter.ALL -> R.string.all
    PlanStatusFilter.ACTIVE -> R.string.active
    PlanStatusFilter.COMPLETED -> R.string.completed
}

@get:StringRes
val PlanSort.labelRes: Int get() = when (this) {
    PlanSort.UPDATED -> R.string.updated
    PlanSort.DUE_DATE -> R.string.due_date
    PlanSort.TITLE -> R.string.title_sort
    PlanSort.PRIORITY -> R.string.priority_sort
}
