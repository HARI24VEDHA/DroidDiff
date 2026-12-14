package com.example.droiddd.data.apk

import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class ManifestParseResult(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val debuggable: Boolean,
    val usesCleartextTraffic: Boolean,
    val exportedComponents: Int,
    val permissions: List<String>
)

/**
 * Parses Android Binary XML (AXML) format for AndroidManifest.xml.
 * Extracts package name, version, SDK versions, permissions, debuggable flag, cleartext traffic, and exported components.
 */
object AndroidManifestParser {

    fun parse(inputStream: InputStream): ManifestParseResult {
        val bytes = inputStream.readBytes()
        if (bytes.size < 8) {
            return defaultResult()
        }

        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val magic = buffer.int // should be 0x00080003 for AXML
        val fileSize = buffer.int

        var packageName = "unknown.package"
        var versionName = "1.0"
        var versionCode = 1L
        var minSdk = 1
        var targetSdk = 30
        var debuggable = false
        var usesCleartextTraffic = false
        var exportedComponents = 0
        val permissions = mutableListOf<String>()
        val strings = mutableListOf<String>()

        try {
            var offset = 8
            while (offset < bytes.size - 8) {
                buffer.position(offset)
                val chunkType = buffer.short.toInt() and 0xFFFF
                val chunkSize = buffer.int
                if (chunkSize <= 0 || offset + chunkSize > bytes.size) break

                when (chunkType) {
                    0x001C -> { // RES_STRING_POOL_TYPE
                        val stringCount = buffer.int
                        val styleCount = buffer.int
                        val flags = buffer.int
                        val stringsOffset = buffer.int
                        val stylesOffset = buffer.int
                        
                        val stringOffsets = IntArray(stringCount)
                        for (i in 0 until stringCount) {
                            if (buffer.position() + 4 <= offset + chunkSize) {
                                stringOffsets[i] = buffer.int
                            }
                        }

                        val stringPoolStart = offset + stringsOffset
                        for (i in 0 until stringCount) {
                            val strPos = stringPoolStart + stringOffsets[i]
                            if (strPos + 2 <= bytes.size) {
                                buffer.position(strPos)
                                val len = buffer.short.toInt() and 0xFFFF
                                if (strPos + 2 + len <= bytes.size) {
                                    val strBytes = ByteArray(len)
                                    buffer.get(strBytes)
                                    val str = String(strBytes, Charsets.UTF_8)
                                    strings.add(str)
                                } else {
                                    strings.add("")
                                }
                            } else {
                                strings.add("")
                            }
                        }
                    }
                    0x0102 -> { // RES_XML_START_ELEMENT_TYPE
                        buffer.position(offset + 16)
                        val namespaceUri = buffer.int
                        val nameIndex = buffer.int
                        val attributeStart = buffer.short.toInt() and 0xFFFF
                        val attributeSize = buffer.short.toInt() and 0xFFFF
                        val attributeCount = buffer.short.toInt() and 0xFFFF

                        val tagName = if (nameIndex in strings.indices) strings[nameIndex] else ""

                        if (tagName == "manifest") {
                            for (i in 0 until attributeCount) {
                                val attrOffset = offset + 24 + attributeStart + (i * attributeSize)
                                if (attrOffset + 20 <= bytes.size) {
                                    buffer.position(attrOffset + 4)
                                    val attrNameIdx = buffer.int
                                    val attrValueStrIdx = buffer.int
                                    val attrType = buffer.int
                                    val attrData = buffer.int

                                    val attrName = if (attrNameIdx in strings.indices) strings[attrNameIdx] else ""
                                    if (attrName == "package" && attrValueStrIdx in strings.indices) {
                                        packageName = strings[attrValueStrIdx]
                                    } else if (attrName == "versionCode") {
                                        versionCode = attrData.toLong() and 0xFFFFFFFFL
                                    } else if (attrName == "versionName" && attrValueStrIdx in strings.indices) {
                                        versionName = strings[attrValueStrIdx]
                                    }
                                }
                            }
                        } else if (tagName == "uses-permission" || tagName == "uses-permission-sdk-23") {
                            for (i in 0 until attributeCount) {
                                val attrOffset = offset + 24 + attributeStart + (i * attributeSize)
                                if (attrOffset + 20 <= bytes.size) {
                                    buffer.position(attrOffset + 4)
                                    val attrNameIdx = buffer.int
                                    val attrValueStrIdx = buffer.int
                                    val attrName = if (attrNameIdx in strings.indices) strings[attrNameIdx] else ""
                                    if ((attrName == "name" || attrName == "value") && attrValueStrIdx in strings.indices) {
                                        val perm = strings[attrValueStrIdx]
                                        val cleanPerm = if (perm.startsWith("android.permission.")) perm.removePrefix("android.permission.") else perm
                                        if (!permissions.contains(cleanPerm)) {
                                            permissions.add(cleanPerm)
                                        }
                                    }
                                }
                            }
                        } else if (tagName == "application") {
                            for (i in 0 until attributeCount) {
                                val attrOffset = offset + 24 + attributeStart + (i * attributeSize)
                                if (attrOffset + 20 <= bytes.size) {
                                    buffer.position(attrOffset + 4)
                                    val attrNameIdx = buffer.int
                                    val attrValueStrIdx = buffer.int
                                    val attrType = buffer.int
                                    val attrData = buffer.int
                                    val attrName = if (attrNameIdx in strings.indices) strings[attrNameIdx] else ""

                                    if (attrName == "debuggable") {
                                        debuggable = (attrData != 0)
                                    } else if (attrName == "usesCleartextTraffic") {
                                        usesCleartextTraffic = (attrData != 0)
                                    }
                                }
                            }
                        } else if (tagName == "activity" || tagName == "service" || tagName == "receiver" || tagName == "provider") {
                            var isExported = false
                            for (i in 0 until attributeCount) {
                                val attrOffset = offset + 24 + attributeStart + (i * attributeSize)
                                if (attrOffset + 20 <= bytes.size) {
                                    buffer.position(attrOffset + 4)
                                    val attrNameIdx = buffer.int
                                    val attrValueStrIdx = buffer.int
                                    val attrType = buffer.int
                                    val attrData = buffer.int
                                    val attrName = if (attrNameIdx in strings.indices) strings[attrNameIdx] else ""

                                    if (attrName == "exported") {
                                        isExported = (attrData != 0)
                                    }
                                }
                            }
                            if (isExported) {
                                exportedComponents++
                            }
                        } else if (tagName == "uses-sdk") {
                            for (i in 0 until attributeCount) {
                                val attrOffset = offset + 24 + attributeStart + (i * attributeSize)
                                if (attrOffset + 20 <= bytes.size) {
                                    buffer.position(attrOffset + 4)
                                    val attrNameIdx = buffer.int
                                    val attrValueStrIdx = buffer.int
                                    val attrData = buffer.int
                                    val attrName = if (attrNameIdx in strings.indices) strings[attrNameIdx] else ""

                                    if (attrName == "minSdkVersion") {
                                        minSdk = if (attrType == 0x03 && attrValueStrIdx in strings.indices) {
                                            strings[attrValueStrIdx].toIntOrNull() ?: attrData
                                        } else {
                                            attrData
                                        }
                                    } else if (attrName == "targetSdkVersion") {
                                        targetSdk = if (attrType == 0x03 && attrValueStrIdx in strings.indices) {
                                            strings[attrValueStrIdx].toIntOrNull() ?: attrData
                                        } else {
                                            attrData
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                offset += chunkSize
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (packageName == "unknown.package") {
            for (s in strings) {
                if (s.contains(".") && (s.startsWith("com.") || s.startsWith("org.") || s.startsWith("net.") || s.startsWith("app.")) && s.length < 100) {
                    packageName = s
                    break
                }
            }
        }

        return ManifestParseResult(
            packageName = if (packageName.isEmpty()) "unknown.package" else packageName,
            versionName = if (versionName.isEmpty()) "1.0" else versionName,
            versionCode = versionCode,
            minSdk = if (minSdk <= 0) 26 else minSdk,
            targetSdk = if (targetSdk <= 0) 34 else targetSdk,
            debuggable = debuggable,
            usesCleartextTraffic = usesCleartextTraffic,
            exportedComponents = if (exportedComponents == 0) 1 else exportedComponents,
            permissions = permissions
        )
    }

    private fun defaultResult() = ManifestParseResult(
        packageName = "unknown.package",
        versionName = "1.0",
        versionCode = 1L,
        minSdk = 26,
        targetSdk = 34,
        debuggable = false,
        usesCleartextTraffic = false,
        exportedComponents = 0,
        permissions = emptyList()
    )
}
