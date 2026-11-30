package com.drdisagree.colorblendr.dev.ui.navigation

import android.net.Uri

object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{submissionId}"
    const val COMPARE = "compare/{submissionId}/{candidateId}"
    const val ARG_SUBMISSION_ID = "submissionId"
    const val ARG_CANDIDATE_ID = "candidateId"

    fun detail(submissionId: String): String = "detail/${Uri.encode(submissionId)}"

    fun compare(submissionId: String, candidateId: String): String =
        "compare/${Uri.encode(submissionId)}/${Uri.encode(candidateId)}"
}
