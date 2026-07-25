package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
    private const val TAG = "GeminiClient"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateContent(
        prompt: String,
        modelName: String = "gemini-3.5-flash",
        systemInstruction: String = "You are Silent Forensics AI, an expert cybersecurity educational assistant, digital forensics tutor, and lab workflow analyzer. Strictly assist with authorized educational learning, defensive analysis, log interpretation, and code explanation. NEVER provide instructions for unauthorized attacks, credential theft, or illegal hacking."
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "PLACEHOLDER_KEY") {
            Log.d(TAG, "API key is missing or default. Using intelligent offline educational AI simulator.")
            return@withContext getOfflineEducationalResponse(prompt)
        }

        try {
            val url = "$BASE_URL$modelName:generateContent?key=$apiKey"
            
            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(
                        JSONObject().put("text", prompt)
                    ))
                ))
                put("systemInstruction", JSONObject().put(
                    "parts", JSONArray().put(
                        JSONObject().put("text", systemInstruction)
                    )
                ))
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.4)
                    put("topP", 0.95)
                })
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = okHttpClient.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                Log.e(TAG, "Gemini API failed (${response.code}): $responseBodyString")
                return@withContext "⚠️ **API Error (${response.code})**: Unable to reach live Gemini service. Falling back to offline educational database:\n\n" + getOfflineEducationalResponse(prompt)
            }

            val jsonRes = JSONObject(responseBodyString)
            val candidates = jsonRes.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    return@withContext parts.getJSONObject(0).optString("text", "No response generated.")
                }
            }
            "No response text in candidate."
        } catch (e: Exception) {
            Log.e(TAG, "Network exception calling Gemini: ${e.message}")
            "⚠️ **Offline Simulation Mode Active**: (Network unavailable or API key not verified)\n\n" + getOfflineEducationalResponse(prompt)
        }
    }

    private fun getOfflineEducationalResponse(prompt: String): String {
        val p = prompt.lowercase()
        return when {
            p.contains("summarize") || p.contains("note") -> """
### 📋 AI Executive Summary (Offline Educational Triage)

Based on your notes and lab documentation, here is a structured breakdown:

1. **Core Findings**:
   - Evidence of unvalidated input vectors and potential missing HTTP security headers (`X-Frame-Options`, `Content-Security-Policy`).
   - Logging configurations should be reviewed to ensure timestamps use UTC with sub-second precision.
2. **Key Action Items**:
   - Enforce strict input allow-listing and parameterization across all database interaction endpoints.
   - Verify chain of custody timestamps on disk image acquisitions (`Mactime` analysis).
3. **Defensive Recommendation**:
   - Align findings with **NIST CSF 2.0 (PR.DS / DE.CM)** and OWASP Top 10 (A03: Injection, A05: Security Misconfiguration).
            """.trimIndent()

            p.contains("explain code") || p.contains("code") || p.contains("script") || p.contains("python") -> """
### 🐍 Python & Scripting Analysis (Offline Educational Tutor)

Here is a clean, production-ready Python educational example for digital forensics and automated triage:

```python
import hashlib
import os

def calculate_file_hashes(file_path):
    \"\"\"
    Computes MD5, SHA-1, and SHA-256 hashes for forensic verification.
    Uses chunked reading (4KB) to efficiently handle large disk images.
    \"\"\"
    md5_hash = hashlib.md5()
    sha1_hash = hashlib.sha1()
    sha256_hash = hashlib.sha256()
    
    with open(file_path, "rb") as f:
        while chunk := f.read(4096):
            md5_hash.update(chunk)
            sha1_hash.update(chunk)
            sha256_hash.update(chunk)
            
    return {
        "MD5": md5_hash.hexdigest(),
        "SHA1": sha1_hash.hexdigest(),
        "SHA256": sha256_hash.hexdigest()
    }

# Example usage in authorized lab:
# hashes = calculate_file_hashes("/lab/evidence/capture.pcap")
# print(f"SHA256 Checksum: {hashes['SHA256']}")
```

**Key Architectural Notes**:
- Opening in `"rb"` (read binary) preserves byte-for-byte integrity without OS newline conversion.
- Chunked reading prevents `MemoryError` when hashing multi-gigabyte `.E01` or `.RAW` disk images.
            """.trimIndent()

            p.contains("log") || p.contains("firewall") || p.contains("apache") -> """
### 🔍 Forensic Log Dissection (Offline SOC Analyzer)

**Log Analysis & Triage Findings**:
- **Pattern Observed**: Multiple sequential authentication attempts or abnormal URI queries (`/../../etc/passwd`, `UNION SELECT`) from external IP addresses.
- **MITRE ATT&CK Mapping**:
  - **T1190**: Exploit Public-Facing Application (Initial Access)
  - **T1059**: Command and Scripting Interpreter (Execution)
- **Defensive Remediations**:
  1. Implement rate-limiting at the Web Application Firewall (WAF) or ingress Nginx proxy.
  2. Configure OSSEC/Wazuh FIM (File Integrity Monitoring) to alert on unexpected changes to system binaries or web root directories.
  3. Ensure log forwarders transmit events to SIEM over TLS 1.3 with mutual authentication.
            """.trimIndent()

            p.contains("study plan") || p.contains("plan") || p.contains("learn") -> """
### 📚 7-Day Intensive Cybersecurity & Forensics Study Plan

Here is your customized, high-efficiency learning roadmap:

- **Day 1: Network Protocols & Packet Forensics**
  - Read: *TCP/IP Architecture & Wireshark Filters* in Learning Hub.
  - Lab exercise: Capture a DNS query and reconstruct a 3-way handshake from `capture.pcap`.
- **Day 2: Linux Privilege Separation & Permissions**
  - Read: *POSIX SUID/SGID & Capabilities*.
  - Lab exercise: Audit system for non-standard SUID binaries using bash pipelines.
- **Day 3: Web Application Hardening (OWASP Top 10)**
  - Read: *A01: Broken Access Control & A03: Injection*.
  - Lab exercise: Test SQLMap parameter validation against an authorized local lab container.
- **Day 4: Digital Forensics & Timeline Reconstruction**
  - Read: *NIST SP 800-86 & Chain of Custody*.
  - Lab exercise: Generate a super-timeline using `Mactime` and inspect file MACB timestamps.
- **Day 5: Windows Security Event Logging**
  - Read: *Event ID 4624, 4625, and 4688 Command Line Auditing*.
  - Lab exercise: Write a PowerShell script to extract failed login spikes from Event Viewer.
- **Day 6: Malware Static Analysis & PeID**
  - Read: *File Entropy, Strings & Imports*.
  - Lab exercise: Measure entropy of lab binaries to identify packed executables.
- **Day 7: PTES Reporting & Executive Summaries**
  - Review all lab notes and compile a formal Markdown report in the Reports generator module.
            """.trimIndent()

            p.contains("quiz") || p.contains("question") || p.contains("test") -> """
### 🧠 Cybersecurity Knowledge Self-Assessment Quiz

Test your understanding with these interactive review questions:

1. **Question**: Why is memory (RAM) acquisition conducted before hard disk imaging during an incident response investigation?
   - **Answer**: RAM is volatile and lost immediately upon reboot. It stores encryption keys, active network sockets, running rootkit processes, and unencrypted user credentials that never persist to disk.

2. **Question**: In Wireshark, what display filter detects TCP SYN scan reconnaissance?
   - **Answer**: `tcp.flags.syn == 1 && tcp.flags.ack == 0`

3. **Question**: What is the functional difference between the `HttpOnly` and `Secure` cookie flags?
   - **Answer**: `HttpOnly` blocks JavaScript access (mitigating XSS session theft), while `Secure` forces transmission over encrypted HTTPS only (preventing network sniffing).

4. **Question**: In the Lockheed Martin Cyber Kill Chain, what stage immediately precedes "Command & Control (C2)"?
   - **Answer**: Stage 5: **Installation** (where the adversary establishes persistence on the target system).
            """.trimIndent()

            else -> """
### 🛡️ Silent Forensics AI Educational Response

Here is an analysis of your request regarding **"$prompt"**:

**Educational Concept & Context**:
In cybersecurity and digital forensics, understanding system internals, network communication, and defensive architecture is paramount for securing infrastructure.

**Recommended Investigation Steps**:
1. **Reconnaissance & Baseline**: Consult the **Tool Encyclopedia** for reference commands on port scanning and protocol enumeration.
2. **Log & Artifact Inspection**: Use the **Hash Utility** to verify file checksum integrity (SHA-256) and inspect headers with the **Network Utilities**.
3. **Documentation**: Record all observations in your **Personal Notes** using Markdown tables and timestamps to maintain a strict audit trail.

*Remember: All testing and analysis must be strictly conducted within authorized educational lab environments under signed Rules of Engagement.*
            """.trimIndent()
        }
    }
}
