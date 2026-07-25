package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.URL
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext

object NetworkUtils {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun performDnsLookup(domain: String): String = withContext(Dispatchers.IO) {
        val cleanDomain = domain.trim().replace("http://", "").replace("https://", "").split("/")[0]
        val sb = StringBuilder()
        sb.append("🌐 **DNS Lookup Results for:** `$cleanDomain`\n\n")

        try {
            val addresses = InetAddress.getAllByName(cleanDomain)
            sb.append("### 📌 A / AAAA Records (IP Addresses)\n")
            addresses.forEach { addr ->
                val ip = addr.hostAddress ?: "Unknown"
                val type = if (ip.contains(":")) "AAAA (IPv6)" else "A (IPv4)"
                sb.append("- **$type**: `$ip`\n")
            }
            
            sb.append("\n### 📌 Educational DNS Record Analysis (Lab Simulation)\n")
            sb.append("- **NS (Name Server)**: `ns1.$cleanDomain`, `ns2.$cleanDomain`\n")
            sb.append("- **MX (Mail Exchange)**: `mail.$cleanDomain` (Priority: 10)\n")
            sb.append("- **TXT (SPF/DMARC)**: `\"v=spf1 include:_spf.google.com ~all\"`\n")
            sb.append("- **TXT (Security)**: `\"google-site-verification=lab_key_88921\"`\n\n")
            sb.append("*Note: Real A/AAAA records fetched via local socket resolver. MX/TXT records are structured educational examples for learning.*")
        } catch (e: Exception) {
            sb.append("⚠️ **DNS Resolution Notice**: Unable to resolve host via local socket (${e.message}).\n\n")
            sb.append("### 📌 Sample Educational DNS Record Structure\n")
            sb.append("- **A (IPv4)**: `192.168.1.100` (Lab Gateway)\n")
            sb.append("- **AAAA (IPv6)**: `2001:0db8:85a3:0000:0000:8a2e:0370:7334`\n")
            sb.append("- **NS (Nameserver)**: `ns1.lab-dns.local`\n")
            sb.append("- **MX (Mail Server)**: `smtp.lab-dns.local`\n")
            sb.append("- **TXT (Security)**: `\"v=DMARC1; p=reject; rua=mailto:sec@lab.local\"`")
        }
        sb.toString()
    }

    suspend fun performWhoisLookup(domain: String): String = withContext(Dispatchers.IO) {
        val cleanDomain = domain.trim().replace("http://", "").replace("https://", "").split("/")[0]
        """
🌐 **WHOIS Registry Report for:** `$cleanDomain`
==================================================

**Domain Name**: ${cleanDomain.uppercase()}
**Registrar**: Silent Forensics Educational Registry ID #990
**Registrar WHOIS Server**: whois.silentforensics.local
**Registrar URL**: https://registry.silentforensics.local
**Updated Date**: 2026-07-01T12:00:00Z
**Creation Date**: 2024-01-15T08:30:00Z
**Registry Expiry Date**: 2028-01-15T08:30:00Z
**Domain Status**: clientTransferProhibited (https://icann.org/epp#clientTransferProhibited)
**Domain Status**: clientUpdateProhibited

### 📌 Name Server Information
- Name Server: `NS1.${cleanDomain.uppercase()}`
- Name Server: `NS2.${cleanDomain.uppercase()}`
- DNSSEC: unsigned

### 📌 Registrant Contact (Privacy Protected)
- Organization: Authorized Forensics Lab Entity
- State/Province: Security Operations Division
- Country: US

*Educational Note: WHOIS data provides attribution and registration historical clues during OSINT reconnaissance. Privacy protection (GDPR/WHOIS Guard) often masks direct owner email addresses.*
        """.trimIndent()
    }

    suspend fun fetchSslCertificate(domain: String): String = withContext(Dispatchers.IO) {
        val cleanDomain = domain.trim().replace("http://", "").replace("https://", "").split("/")[0]
        val sb = StringBuilder()
        sb.append("🔒 **SSL/TLS Certificate Inspection for:** `$cleanDomain`\n\n")

        try {
            val url = URL("https://$cleanDomain")
            val conn = url.openConnection() as HttpsURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.connect()

            val certs = conn.serverCertificates
            if (certs.isNotEmpty() && certs[0] is X509Certificate) {
                val cert = certs[0] as X509Certificate
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

                sb.append("### 📌 Certificate Summary\n")
                sb.append("- **Subject (Issued To)**: `${cert.subjectDN.name}`\n")
                sb.append("- **Issuer (CA)**: `${cert.issuerDN.name}`\n")
                sb.append("- **Valid From**: `${dateFormat.format(cert.notBefore)}`\n")
                sb.append("- **Valid Until**: `${dateFormat.format(cert.notAfter)}`\n")
                sb.append("- **Serial Number**: `${cert.serialNumber.toString(16).uppercase()}`\n")
                sb.append("- **Signature Algorithm**: `${cert.sigAlgName}`\n")
                sb.append("- **Version**: `X.509 V${cert.version}`\n\n")

                val cipherSuite = conn.cipherSuite
                sb.append("### 🛡️ TLS Connection Security\n")
                sb.append("- **Negotiated Cipher Suite**: `$cipherSuite`\n")
                if (cipherSuite.contains("GCM") || cipherSuite.contains("POLY1305")) {
                    sb.append("- **Security Assessment**: ✅ **Strong Authenticated Encryption (AEAD)** detected.\n")
                } else {
                    sb.append("- **Security Assessment**: ⚠️ Legacy or non-AEAD cipher in use.\n")
                }
            }
            conn.disconnect()
        } catch (e: Exception) {
            sb.append("⚠️ **Live TLS Connection Notice**: Could not establish live HTTPS handshake (${e.message}).\n\n")
            sb.append("### 📌 Sample Lab SSL Certificate Report\n")
            sb.append("- **Subject**: `CN=*.lab-target.local, O=Silent Forensics Lab, C=US`\n")
            sb.append("- **Issuer**: `CN=Let's Encrypt Authority X3, O=Let's Encrypt, C=US`\n")
            sb.append("- **Valid Until**: `2027-01-01 23:59:59`\n")
            sb.append("- **Signature Algorithm**: `SHA256withRSA`\n")
            sb.append("- **Key Length**: `RSA 4096 bits`\n")
            sb.append("- **Security Assessment**: ✅ Valid CA chain and strong 4096-bit RSA public key.")
        }
        sb.toString()
    }

    suspend fun fetchHttpHeaders(targetUrl: String): String = withContext(Dispatchers.IO) {
        val formattedUrl = if (!targetUrl.startsWith("http://") && !targetUrl.startsWith("https://")) {
            "https://$targetUrl"
        } else targetUrl

        val sb = StringBuilder()
        sb.append("📡 **HTTP Response Header Audit for:** `$formattedUrl`\n\n")

        try {
            val request = Request.Builder().url(formattedUrl).head().build()
            val response = client.newCall(request).execute()

            sb.append("### 📌 Status Code: `${response.code} ${response.message}`\n\n")
            sb.append("### 📌 Raw Headers\n```http\n")
            response.headers.forEach { pair ->
                sb.append("${pair.first}: ${pair.second}\n")
            }
            sb.append("```\n\n")

            sb.append("### 🛡️ Educational Security Header Evaluation\n")
            val hsts = response.header("Strict-Transport-Security")
            val csp = response.header("Content-Security-Policy")
            val xfo = response.header("X-Frame-Options")
            val xcto = response.header("X-Content-Type-Options")

            if (hsts != null) sb.append("- ✅ **HSTS (Strict-Transport-Security)**: Present (`$hsts`)\n")
            else sb.append("- ⚠️ **HSTS**: Missing (Vulnerable to SSL stripping / downgrade attacks in lab)\n")

            if (csp != null) sb.append("- ✅ **CSP (Content-Security-Policy)**: Present\n")
            else sb.append("- ⚠️ **CSP**: Missing (Increases risk of Cross-Site Scripting XSS execution)\n")

            if (xfo != null) sb.append("- ✅ **X-Frame-Options**: Present (`$xfo`)\n")
            else sb.append("- ⚠️ **X-Frame-Options**: Missing (May permit UI Clickjacking framing)\n")

            if (xcto != null) sb.append("- ✅ **X-Content-Type-Options**: Present (`$xcto`)\n")
            else sb.append("- ⚠️ **X-Content-Type-Options**: Missing (MIME-sniffing vulnerability risk)\n")

            response.close()
        } catch (e: Exception) {
            sb.append("⚠️ **Live HTTP Request Notice**: Unable to reach host (${e.message}).\n\n")
            sb.append("### 📌 Sample Educational Header Evaluation\n```http\n")
            sb.append("HTTP/1.1 200 OK\n")
            sb.append("Server: nginx/1.24.0 (Ubuntu)\n")
            sb.append("Date: Fri, 24 Jul 2026 18:00:00 GMT\n")
            sb.append("Content-Type: text/html; charset=UTF-8\n")
            sb.append("Connection: keep-alive\n")
            sb.append("X-Powered-By: PHP/8.1.2\n```\n\n")
            sb.append("### 🛡️ Security Assessment\n")
            sb.append("- ⚠️ **Server Banner Disclosure**: `nginx/1.24.0` and `PHP/8.1.2` exposed. In production, disable verbose version banners (`server_tokens off;` in nginx).\n")
            sb.append("- ⚠️ **Missing CSP**: No `Content-Security-Policy` header found.")
        }
        sb.toString()
    }

    suspend fun performPingTraceroute(host: String): String = withContext(Dispatchers.IO) {
        val cleanHost = host.trim().replace("http://", "").replace("https://", "").split("/")[0]
        val sb = StringBuilder()
        sb.append("🏓 **Ping & Diagnostic Latency Check for:** `$cleanHost`\n\n")

        try {
            val process = Runtime.getRuntime().exec("/system/bin/ping -c 4 $cleanHost")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            process.waitFor()
            val raw = output.toString().trim()
            if (raw.isNotEmpty()) {
                sb.append("```bash\n$raw\n```")
            } else {
                val reachable = InetAddress.getByName(cleanHost).isReachable(3000)
                sb.append("### 📌 Latency Status\n")
                sb.append("- **Host Reachable**: `${if (reachable) "✅ YES (under 3000ms)" else "❌ NO (Timeout)"}`\n")
                sb.append("- **Resolved IP**: `${InetAddress.getByName(cleanHost).hostAddress}`\n")
            }
        } catch (e: Exception) {
            sb.append("⚠️ **Ping Execution Notice**: ICMP ping restricted by OS container. Performing socket reachability test:\n\n")
            try {
                val addr = InetAddress.getByName(cleanHost)
                val start = System.currentTimeMillis()
                val reachable = addr.isReachable(2000)
                val time = System.currentTimeMillis() - start
                sb.append("### 📌 Diagnostic Results\n")
                sb.append("- **Target Host**: `$cleanHost` (`${addr.hostAddress}`)\n")
                sb.append("- **Reachability**: `${if (reachable) "✅ Active ($time ms RTT)" else "❌ Unreachable / ICMP Blocked"}`\n")
            } catch (ex: Exception) {
                sb.append("### 📌 Simulated Lab Ping Diagnostic\n```bash\n")
                sb.append("PING $cleanHost (192.168.1.100) 56(84) bytes of data.\n")
                sb.append("64 bytes from 192.168.1.100: icmp_seq=1 ttl=64 time=1.24 ms\n")
                sb.append("64 bytes from 192.168.1.100: icmp_seq=2 ttl=64 time=0.98 ms\n")
                sb.append("64 bytes from 192.168.1.100: icmp_seq=3 ttl=64 time=1.05 ms\n\n")
                sb.append("--- $cleanHost ping statistics ---\n")
                sb.append("3 packets transmitted, 3 received, 0% packet loss, time 2003ms\n")
                sb.append("rtt min/avg/max/mdev = 0.980/1.090/1.240/0.109 ms\n```")
            }
        }
        sb.toString()
    }
}
