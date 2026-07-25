package com.example.util

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ApkInfoItem(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val targetSdk: Int,
    val minSdk: Int,
    val permissions: List<String>,
    val activities: List<String>,
    val certMd5: String,
    val certSha256: String,
    val installLocation: String,
    val fileSize: String,
    val manifestSummary: String,
    val fileStructureExplanation: String,
    val isSample: Boolean = false
)

object ApkUtils {

    fun getSampleEducationalApks(): List<ApkInfoItem> {
        val structureExplanation = """
### 📦 Android APK File Structure Explanation

An APK (.apk) is an archive format (essentially a ZIP file) containing all compiled code, resources, and certificates required to execute an Android application:

1. **`AndroidManifest.xml`**: The core blueprint. Declares package identity, permissions, exported activities, services, content providers, and minimum/target SDK requirements.
2. **`classes.dex`**: Compiled Dalvik Executable bytecode. All Java/Kotlin source code is compiled into DEX bytecode that runs on the Android Runtime (ART).
3. **`res/`**: Compiled resources such as XML layouts, strings, and drawable icons not compiled into `resources.arsc`.
4. **`resources.arsc`**: Pre-compiled value resources (strings, themes, colors, dimensions) indexed for rapid lookup.
5. **`META-INF/`**: Cryptographic integrity directory:
   - `MANIFEST.MF`: Lists SHA-256 hashes for every file inside the APK.
   - `CERT.SF` / `CERT.RSA`: Digital signature block certifying that the APK was signed by the developer and has not been tampered with.
6. **`lib/`**: Native architecture shared libraries (`.so` files written in C/C++ for `arm64-v8a`, `armeabi-v7a`, `x86_64`).
        """.trimIndent()

        return listOf(
            ApkInfoItem(
                packageName = "com.silentforensics.sample.vulnerableapp",
                appName = "Juice Shop Mobile Demo (Educational)",
                versionName = "2.4.1-lab",
                versionCode = 241,
                targetSdk = 33,
                minSdk = 24,
                permissions = listOf(
                    "android.permission.INTERNET (Normal)",
                    "android.permission.READ_SMS (⚠️ DANGEROUS - High Risk)",
                    "android.permission.READ_CONTACTS (⚠️ DANGEROUS - High Risk)",
                    "android.permission.ACCESS_FINE_LOCATION (⚠️ DANGEROUS)",
                    "android.permission.WRITE_EXTERNAL_STORAGE"
                ),
                activities = listOf(
                    "com.silentforensics.sample.vulnerableapp.MainActivity (Exported=true)",
                    "com.silentforensics.sample.vulnerableapp.AdminConsoleActivity (⚠️ Exported=true without permission guard!)",
                    "com.silentforensics.sample.vulnerableapp.LoginActivity",
                    "com.silentforensics.sample.vulnerableapp.PaymentGatewayActivity"
                ),
                certMd5 = "5f4dcc3b5aa765d61d8327deb882cf99",
                certSha256 = "2c26b46b68ffc68ff99b453c1d30413413422d706483bfa0f98a5e886266e7ae",
                installLocation = "/data/app/~~simulated==/com.silentforensics.sample.vulnerableapp-1/base.apk",
                fileSize = "18.4 MB",
                manifestSummary = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.silentforensics.sample.vulnerableapp">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.READ_SMS" />
    <application android:allowBackup="true" android:debuggable="true" android:exported="true">
        <!-- ⚠️ EDUCATIONAL FINDING: android:debuggable="true" allows JDWP debugger attachment in lab! -->
        <activity android:name=".AdminConsoleActivity" android:exported="true" />
    </application>
</manifest>
                """.trimIndent(),
                fileStructureExplanation = structureExplanation,
                isSample = true
            ),
            ApkInfoItem(
                packageName = "com.silentforensics.sample.securebank",
                appName = "Secure Banking Lab Demo",
                versionName = "4.0.0-release",
                versionCode = 400,
                targetSdk = 35,
                minSdk = 26,
                permissions = listOf(
                    "android.permission.INTERNET (Normal)",
                    "android.permission.USE_BIOMETRIC (Normal)",
                    "android.permission.CAMERA (⚠️ DANGEROUS - Used for check deposit)"
                ),
                activities = listOf(
                    "com.silentforensics.sample.securebank.SplashActivity (Exported=true)",
                    "com.silentforensics.sample.securebank.HomeDashboardActivity (Exported=false)",
                    "com.silentforensics.sample.securebank.TransferFundsActivity (Exported=false)"
                ),
                certMd5 = "8a3e21cb91d82f34e9a04f25c78b4012",
                certSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                installLocation = "/data/app/~~simulated==/com.silentforensics.sample.securebank-1/base.apk",
                fileSize = "32.1 MB",
                manifestSummary = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.silentforensics.sample.securebank">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.USE_BIOMETRIC" />
    <application android:allowBackup="false" android:debuggable="false" android:networkSecurityConfig="@xml/network_security_config">
        <!-- ✅ EDUCATIONAL FINDING: allowBackup="false" prevents adb backup data extraction! -->
        <activity android:name=".SplashActivity" android:exported="true" />
    </application>
</manifest>
                """.trimIndent(),
                fileStructureExplanation = structureExplanation,
                isSample = true
            ),
            ApkInfoItem(
                packageName = "com.silentforensics.sample.osinttracker",
                appName = "OSINT GeoTracker Utility",
                versionName = "1.2.5",
                versionCode = 125,
                targetSdk = 34,
                minSdk = 24,
                permissions = listOf(
                    "android.permission.INTERNET (Normal)",
                    "android.permission.ACCESS_FINE_LOCATION (⚠️ DANGEROUS)",
                    "android.permission.ACCESS_BACKGROUND_LOCATION (⚠️ DANGEROUS)"
                ),
                activities = listOf(
                    "com.silentforensics.sample.osinttracker.MapActivity (Exported=true)",
                    "com.silentforensics.sample.osinttracker.SettingsActivity (Exported=false)"
                ),
                certMd5 = "3b8a1c902fe948a032d184bf41d4065a",
                certSha256 = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08",
                installLocation = "/data/app/~~simulated==/com.silentforensics.sample.osinttracker-1/base.apk",
                fileSize = "11.2 MB",
                manifestSummary = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.silentforensics.sample.osinttracker">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <application android:allowBackup="true">
        <activity android:name=".MapActivity" android:exported="true" />
    </application>
</manifest>
                """.trimIndent(),
                fileStructureExplanation = structureExplanation,
                isSample = true
            )
        )
    }

    fun getInstalledApks(context: Context): List<ApkInfoItem> {
        val results = mutableListOf<ApkInfoItem>()
        results.addAll(getSampleEducationalApks())

        try {
            val pm = context.packageManager
            val flags = PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES or PackageManager.GET_SIGNATURES
            val packages = pm.getInstalledPackages(flags)

            for (pkg in packages) {
                // Limit to non-system apps or interesting packages to keep list manageable and responsive
                if (pkg.packageName.startsWith("com.google.android.") || pkg.packageName.startsWith("com.android.")) {
                    continue
                }

                val appName = pkg.applicationInfo?.loadLabel(pm)?.toString() ?: pkg.packageName
                val vName = pkg.versionName ?: "1.0"
                val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pkg.longVersionCode else pkg.versionCode.toLong()
                val targetSdk = pkg.applicationInfo?.targetSdkVersion ?: 30
                val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) pkg.applicationInfo?.minSdkVersion ?: 24 else 24

                val perms = mutableListOf<String>()
                val reqFlags = pkg.requestedPermissionsFlags
                pkg.requestedPermissions?.forEachIndexed { index, perm ->
                    val isGranted = if (reqFlags != null && index < reqFlags.size) {
                        (reqFlags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                    } else false
                    val risk = when {
                        perm.contains("SMS") || perm.contains("CONTACTS") || perm.contains("LOCATION") || perm.contains("CAMERA") || perm.contains("RECORD_AUDIO") || perm.contains("STORAGE") -> "⚠️ DANGEROUS"
                        else -> "Normal"
                    }
                    perms.add("$perm ($risk) - ${if (isGranted) "Granted" else "Denied"}")
                }

                val acts = pkg.activities?.map { "${it.name} (Exported=${it.exported})" } ?: emptyList()

                var md5 = "N/A"
                var sha256 = "N/A"
                try {
                    val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        pkg.signingInfo?.apkContentsSigners
                    } else {
                        @Suppress("DEPRECATION")
                        pkg.signatures
                    }
                    if (sigs != null && sigs.isNotEmpty()) {
                        val certBytes = sigs[0].toByteArray()
                        md5 = MessageDigest.getInstance("MD5").digest(certBytes).joinToString("") { "%02x".format(it) }
                        sha256 = MessageDigest.getInstance("SHA-256").digest(certBytes).joinToString("") { "%02x".format(it) }
                    }
                } catch (e: Exception) {
                    md5 = "Error extracting cert"
                }

                val sourceDir = pkg.applicationInfo?.sourceDir ?: "Unknown"
                val sizeStr = try {
                    val file = File(sourceDir)
                    if (file.exists()) "${file.length() / (1024 * 1024)} MB" else "Unknown Size"
                } catch (e: Exception) {
                    "Unknown Size"
                }

                val appInfoFlags = pkg.applicationInfo?.flags ?: 0
                val manifestSummary = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="${pkg.packageName}">
    <!-- Target SDK: $targetSdk | Min SDK: $minSdk -->
    <!-- Total Requested Permissions: ${perms.size} -->
    <!-- Total Activities: ${acts.size} -->
    <application android:label="$appName" android:allowBackup="${(appInfoFlags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP) != 0}">
    </application>
</manifest>
                """.trimIndent()

                results.add(
                    ApkInfoItem(
                        packageName = pkg.packageName,
                        appName = appName,
                        versionName = vName,
                        versionCode = vCode,
                        targetSdk = targetSdk,
                        minSdk = minSdk,
                        permissions = if (perms.isEmpty()) listOf("No permissions declared") else perms,
                        activities = if (acts.isEmpty()) listOf("No activities listed") else acts,
                        certMd5 = md5,
                        certSha256 = sha256,
                        installLocation = sourceDir,
                        fileSize = sizeStr,
                        manifestSummary = manifestSummary,
                        fileStructureExplanation = getSampleEducationalApks()[0].fileStructureExplanation,
                        isSample = false
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore if pm queries are restricted in preview
        }

        return results
    }
}
