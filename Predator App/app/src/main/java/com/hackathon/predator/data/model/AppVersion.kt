package com.hackathon.predator.data.model

data class AppVersion(
    val id: String,
    val version_name: String,
    val version_code: Int,
    val apk_url: String,
    val apk_size_mb: Double?,
    val force_update: Boolean,
    val changelog: String?,
    val release_notes: String?,
    val is_beta: Boolean
)

data class UpdateInfo(
    val version: AppVersion,
    val isUpdateAvailable: Boolean,
    val isForceUpdate: Boolean
) {
    val versionName: String get() = version.version_name
    val versionCode: Int get() = version.version_code
    val downloadUrl: String get() = version.apk_url
    val changelog: String get() = version.changelog ?: "Bug fixes and improvements"
    val sizeInMB: String get() = version.apk_size_mb?.let { "%.1f MB".format(it) } ?: "Unknown size"
}
