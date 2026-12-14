package com.example.droiddd.domain.model

import java.io.Serializable

/**
 * Model representing extracted metadata from an Android APK file.
 * Used across the dashboard, scan reports, and regression comparison.
 */
data class ApkInfo(
    val fileName: String,
    val fileSize: Long,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val compileSdk: Int,
    val debuggable: Boolean,
    val exportedComponents: Int,
    val permissions: List<String>,
    val dexFileCount: Int,
    val usesCleartextTraffic: Boolean
) : Serializable
