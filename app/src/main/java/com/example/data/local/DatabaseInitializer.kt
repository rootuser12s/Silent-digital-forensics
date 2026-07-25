package com.example.data.local

import com.example.data.model.FileItem
import com.example.data.model.LearningTopic
import com.example.data.model.Note
import com.example.data.model.Project
import com.example.data.model.Report
import com.example.data.model.ToolItem

object DatabaseInitializer {

    suspend fun populateInitialData(db: AppDatabase) {
        val learningDao = db.learningDao()
        val toolDao = db.toolDao()
        val projectDao = db.projectDao()
        val noteDao = db.noteDao()
        val reportDao = db.reportDao()
        val fileDao = db.fileDao()

        // 1. Pre-populate 25 Learning Hub Topics
        val topics = listOf(
            LearningTopic(
                title = "TCP/IP & OSI Model Analysis",
                category = "Networking",
                description = "Understanding packet headers, encapsulation, 3-way handshake, and network protocols (DNS, DHCP, ARP, HTTP/S).",
                whyItExists = "To provide standardized communication across heterogeneous computer networks and identify anomalies in traffic flow.",
                whereUsed = "Network forensics, firewall rule design, intrusion detection (IDS/IPS), and packet analysis.",
                examples = "SYN Flood analysis, ARP spoofing detection, TCP window scaling issues.",
                commonCommands = "tcpdump -i eth0 tcp port 80\nnetstat -tuln\nss -tulpn\nip route show\nip neigh show",
                practiceExercises = "[{\"text\":\"Capture and inspect a 3-way handshake using Wireshark\",\"isChecked\":true},{\"text\":\"Identify TTL expiration packets in an ICMP traceroute capture\",\"isChecked\":false},{\"text\":\"Analyze DNS query flags (RD, RA) in a PCAP dump\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the difference between TCP and UDP in forensic packet analysis?\",\"answer\":\"TCP maintains state with sequence/acknowledgment numbers and handshakes, allowing precise reconstruction of data streams. UDP is stateless and fire-and-forget, requiring analysis of application-layer headers for sequence tracking.\"},{\"question\":\"How do you identify ARP poisoning in packet logs?\",\"answer\":\"Look for duplicate IP addresses associated with different MAC addresses or sudden floods of gratuitous ARP replies.\"}]",
                difficultyLevel = "Beginner",
                isCompleted = true
            ),
            LearningTopic(
                title = "Linux Permissions & Privilege Separation",
                category = "Linux",
                description = "Deep dive into POSIX file permissions, SUID/SGID bits, POSIX ACLs, capabilities, and /etc/passwd & /etc/shadow structure.",
                whyItExists = "To enforce the Principle of Least Privilege and protect system binaries from unauthorized modification.",
                whereUsed = "Linux server hardening, incident triage, and auditing file system security.",
                examples = "Identifying SUID binaries that could allow privilege escalation during a security assessment.",
                commonCommands = "ls -lh /usr/bin/passwd\nfind / -perm -4000 -type f 2>/dev/null\nstat /etc/shadow\ngetfacl /var/log/auth.log\ngetcap -r / 2>/dev/null",
                practiceExercises = "[{\"text\":\"Audit system for non-standard SUID binaries\",\"isChecked\":true},{\"text\":\"Examine POSIX capabilities on network tools like ping and wireshark\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What does the SUID bit do when set on an executable file?\",\"answer\":\"It causes the program to execute with the effective user ID of the file owner (often root) rather than the user who ran it.\"},{\"question\":\"What is the difference between /etc/passwd and /etc/shadow?\",\"answer\":\"/etc/passwd stores user account information and is world-readable; /etc/shadow stores hashed passwords and aging rules and is strictly readable only by root/shadow group.\"}]",
                difficultyLevel = "Beginner",
                isCompleted = true
            ),
            LearningTopic(
                title = "Windows Event Logging & Security Architecture",
                category = "Windows Security",
                description = "Analyzing Windows Security Event Logs (ID 4624, 4625, 4688), LSA (Local Security Authority), SAM database, and NTFS alternate data streams.",
                whyItExists = "To provide an immutable audit trail of user authentication, process creation, and privilege use on Windows endpoints.",
                whereUsed = "Windows Endpoint Detection and Response (EDR), Active Directory auditing, and digital forensics.",
                examples = "Detecting brute-force login attempts via spikes in Event ID 4625 followed by 4624.",
                commonCommands = "Get-WinEvent -FilterHashtable @{LogName='Security';ID=4624} -MaxEvents 10\nwevtutil qe Security /c:5 /rd:true /f:text\ndir /r C:\\Windows\\Temp",
                practiceExercises = "[{\"text\":\"Filter Windows Security event log for failed RDP login attempts (Event 4625)\",\"isChecked\":false},{\"text\":\"Investigate NTFS Alternate Data Streams (ADS) using PowerShell\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What does Windows Event ID 4688 signify, and why is command-line auditing crucial?\",\"answer\":\"Event ID 4688 records Process Creation. Enabling command-line auditing captures arguments passed to tools like PowerShell or cmd.exe, which is essential for detecting malicious scripts.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Python Automation for Digital Forensics",
                category = "Python",
                description = "Leveraging Python (os, re, hashlib, socket, struct, scapy) for log parsing, hash calculation, file metadata extraction, and binary inspection.",
                whyItExists = "To automate repetitive triage tasks, process massive log files, and extract custom evidence without relying solely on monolithic commercial tools.",
                whereUsed = "Custom OSINT scrapers, automated PCAP triage scripts, IOC extraction from logs, and memory dump carving.",
                examples = "Writing a script to extract all unique IPv4 addresses and MD5 hashes from a server access log.",
                commonCommands = "python3 -m venv venv\nsource venv/bin/activate\npip install scapy requests\npython3 log_parser.py --input /var/log/auth.log",
                practiceExercises = "[{\"text\":\"Write a Python script that computes MD5 and SHA256 hashes for all files in a directory\",\"isChecked\":true},{\"text\":\"Build a regex-based IOC extractor in Python that pulls IPv4 addresses and URLs from raw text\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why is binary file handling (open(mode='rb')) necessary when processing forensic disk images or binaries in Python?\",\"answer\":\"Opening files in binary mode prevents automatic newline translations and character encoding decoding errors, preserving exact byte integrity for cryptographic verification.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Bash Shell Scripting & Automated Triage",
                category = "Bash",
                description = "Mastering bash command pipelines (grep, awk, sed, cut, sort, uniq, xargs) for lightning-fast log analysis and live system enumeration.",
                whyItExists = "To perform real-time triage on Unix systems natively without installing external dependencies.",
                whereUsed = "Incident response on Linux servers, cron job auditing, and quick IOC searching across massive log directories.",
                examples = "Finding the top 10 most frequent IP addresses hitting an Apache web server log.",
                commonCommands = "awk '{print $1}' access.log | sort | uniq -c | sort -nr | head -n 10\ngrep -ri \"Failed password\" /var/log/auth.log | awk '{print $11}' | sort -u\nfind /var/www/html -mtime -7 -type f -exec ls -l {} \\;",
                practiceExercises = "[{\"text\":\"Use awk and sort to find the top 5 requested URLs in an Nginx log file\",\"isChecked\":false},{\"text\":\"Write a bash loop to check SSL certificate expiration dates for a list of domains\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"How does 'uniq -c' work, and why must 'sort' precede it in a bash pipeline?\",\"answer\":\"'uniq -c' counts consecutive identical lines. Because it only compares adjacent lines, sorting the input stream first ensures all identical occurrences are grouped together.\"}]",
                difficultyLevel = "Beginner"
            ),
            LearningTopic(
                title = "PowerShell for Windows Enterprise Security",
                category = "PowerShell",
                description = "Using PowerShell for WMI/CIM queries, Active Directory enumeration, Event Log filtering, and remote incident response.",
                whyItExists = "PowerShell is deeply integrated into the Windows OS kernel and .NET framework, giving defenders full administrative visibility.",
                whereUsed = "Enterprise endpoint auditing, live response scripts, and Windows vulnerability assessment.",
                examples = "Querying running services, scheduled tasks, and startup programs across networked Windows workstations.",
                commonCommands = "Get-CimInstance -ClassName Win32_StartupCommand\nGet-ScheduledTask | Where-Object {\$_.State -ne 'Disabled'}\nGet-Process | Select-Object Name, Id, Path | Where-Object {\$_.Path -like '*Temp*'}\nGet-NetTCPConnection -State Listen",
                practiceExercises = "[{\"text\":\"List all active TCP listening ports and their associated executable file paths using PowerShell\",\"isChecked\":false},{\"text\":\"Query local administrators group members via Get-LocalGroupMember\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why is PowerShell Script Block Logging (Event ID 4104) invaluable for forensic investigators?\",\"answer\":\"It records the full, de-obfuscated text of any script block executed by PowerShell, defeating base64 or string obfuscation techniques often used by attackers.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Digital Forensics & Artifact Acquisition",
                category = "Digital Forensics",
                description = "Chain of Custody principles, disk imaging (E01, RAW/DD), write blockers, timeline analysis, and artifact extraction (Prefetch, Registry, Browser History).",
                whyItExists = "To systematically identify, preserve, analyze, and present digital evidence in a legally admissible manner.",
                whereUsed = "Law enforcement investigations, corporate insider threat analysis, and data breach root cause analysis.",
                examples = "Reconstructing a user's web browsing and download history to prove exfiltration of confidential files.",
                commonCommands = "fls -r -m \"/\" /dev/sdb1 > bodyfile.txt\nmactime -b bodyfile.txt -d > timeline.csv\nvolatility -f memory.dmp --profile=Win10x64 pslist\nifind -n \"secret.docx\" /dev/sdb1",
                practiceExercises = "[{\"text\":\"Generate a super-timeline using mactime from a simulated disk image bodyfile\",\"isChecked\":false},{\"text\":\"Examine USB device insertion history in the SYSTEM Windows registry hive\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the significance of a Write Blocker during disk acquisition?\",\"answer\":\"A hardware or software write blocker intercepts write commands from the operating system to the storage media, ensuring the source evidence remains bit-for-bit unchanged.\"}]",
                difficultyLevel = "Advanced"
            ),
            LearningTopic(
                title = "Mobile Forensics & Android Artifacts",
                category = "Mobile Forensics",
                description = "Android file system hierarchy, SQLite database extraction, APK reverse engineering basics, call logs, SMS, WhatsApp databases, and EXIF geolocation data.",
                whyItExists = "Mobile devices are ubiquitous personal computers containing detailed GPS, communication, and behavioral evidence.",
                whereUsed = "Mobile incident response, malware forensics on smartphones, and privacy audits.",
                examples = "Extracting SQLite DB tables from /data/data/com.example.app/databases/ to recover deleted chat messages.",
                commonCommands = "sqlite3 /data/data/com.android.providers.telephony/databases/mmssms.db \"SELECT * FROM sms;\"\nstrings app.apk | grep -i \"https://\"\naapt dump badging sample.apk",
                practiceExercises = "[{\"text\":\"Inspect APK manifest permissions using aapt or Silent Forensics APK Viewer\",\"isChecked\":true},{\"text\":\"Query an SQLite database dump to extract timestamps and sender IDs\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why are Write-Ahead Log (.wal) files critical when examining mobile SQLite databases?\",\"answer\":\".wal files store recent database transactions that haven't yet been checkpointed into the main database file; ignoring them can result in missing the most recent or deleted evidence.\"}]",
                difficultyLevel = "Advanced"
            ),
            LearningTopic(
                title = "Web Application Security & HTTP Methods",
                category = "Web Security",
                description = "Understanding CORS, SOP (Same-Origin Policy), Session Management, JWT tokens, Cookie attributes (HttpOnly, Secure, SameSite), and OWASP validation.",
                whyItExists = "To secure web services and APIs against unauthorized data manipulation, session hijacking, and injection vulnerabilities.",
                whereUsed = "Web vulnerability assessments, secure code review, and DevSecOps pipelines.",
                examples = "Testing if a web application properly sets HttpOnly and Secure flags on authentication cookies.",
                commonCommands = "curl -I -X GET https://target-lab.local\ncurl -H \"Authorization: Bearer <token>\" https://api.lab.local/user\nopenssl s_client -connect lab.local:443 -showcerts",
                practiceExercises = "[{\"text\":\"Verify HTTP security headers (HSTS, CSP, X-Frame-Options) using curl or Silent Forensics Network Tools\",\"isChecked\":true},{\"text\":\"Decode and inspect the header and payload claims of a sample JWT token\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the functional difference between the HttpOnly and Secure cookie flags?\",\"answer\":\"HttpOnly prevents client-side scripts (JavaScript) from reading the cookie, mitigating XSS theft. Secure ensures the cookie is only transmitted over encrypted HTTPS connections, preventing network sniffing.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Cloud Security & IAM Hardening",
                category = "Cloud Security",
                description = "AWS/GCP/Azure IAM architecture, S3 bucket bucket policies, VPC security groups, CloudTrail auditing, and zero-trust cloud configurations.",
                whyItExists = "To protect cloud infrastructure from misconfigurations, unauthorized bucket exposure, and privilege escalation.",
                whereUsed = "Cloud architecture reviews, AWS/GCP posture assessment, and container security.",
                examples = "Auditing an S3 bucket policy to verify that 'Principal: *' is not granted read/write access.",
                commonCommands = "aws s3api get-bucket-policy --bucket my-lab-bucket\naws iam list-users\ngcloud projects get-iam-policy my-project-id",
                practiceExercises = "[{\"text\":\"Review JSON IAM policy to identify overly permissive wildcard (*) actions\",\"isChecked\":false},{\"text\":\"Verify CloudTrail log integrity and encryption status in a lab environment\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the Shared Responsibility Model in Cloud Security?\",\"answer\":\"The cloud provider is responsible for security OF the cloud (physical hardware, hypervisor, networking infrastructure), while the customer is responsible for security IN the cloud (IAM policies, data encryption, firewall rules, OS patching).\"}]",
                difficultyLevel = "Advanced"
            ),
            LearningTopic(
                title = "Active Directory Security & Kerberos",
                category = "Active Directory",
                description = "Understanding Active Directory domain hierarchy, Kerberos authentication (TGT, TGS, SPNs), Group Policy Objects (GPOs), and LDAP auditing.",
                whyItExists = "Active Directory is the identity backbone of enterprise networks; understanding its authentication flows is vital for defending against domain attacks.",
                whereUsed = "Enterprise domain hardening, bloodhound graph analysis, and defensive monitoring.",
                examples = "Monitoring for abnormal requests for Service Principal Names (SPNs) that could indicate Kerberoasting attempts.",
                commonCommands = "Get-ADUser -Filter * -Properties ServicePrincipalNames | Where-Object {\$_.ServicePrincipalNames -ne \$null}\nnltest /dclist:LABDOMAIN\nklist tickets",
                practiceExercises = "[{\"text\":\"Query AD domain controllers for users with non-expiring passwords in a lab setup\",\"isChecked\":false},{\"text\":\"Analyze Kerberos ticket encryption types (RC4 vs AES256) in security logs\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is Kerberoasting, and how can defenders mitigate it?\",\"answer\":\"Kerberoasting is an offline brute-force attack against Kerberos service tickets (TGS) requested for service accounts with SPNs. Mitigation includes enforcing complex 25+ character random passwords for service accounts and disabling RC4 encryption.\"}]",
                difficultyLevel = "Advanced"
            ),
            LearningTopic(
                title = "Applied Cryptography & Hashing Algorithms",
                category = "Cryptography",
                description = "Symmetric encryption (AES-256-GCM, ChaCha20), Asymmetric encryption (RSA, ECC), Cryptographic Hash Functions (SHA-256, SHA-512), and Digital Signatures.",
                whyItExists = "To guarantee data Confidentiality, Integrity, Authentication, and Non-Repudiation across insecure channels.",
                whereUsed = "SSL/TLS protocol configuration, data-at-rest encryption, digital forensics hash verification, and code signing.",
                examples = "Verifying the SHA-256 checksum of an ISO image or evidence file to prove chain of custody.",
                commonCommands = "sha256sum evidence.dd\nopenssl enc -aes-256-gcm -salt -in file.txt -out file.enc\nopenssl genrsa -out private.pem 4096\nopenssl dgst -sha256 -sign private.pem -out signature.bin message.txt",
                practiceExercises = "[{\"text\":\"Generate SHA256 and SHA512 hashes for sample strings using Silent Forensics Hash Utility\",\"isChecked\":true},{\"text\":\"Verify an SSL certificate chain of trust using OpenSSL\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why is MD5 considered cryptographically broken for security signatures, yet still useful in basic digital forensics?\",\"answer\":\"MD5 is vulnerable to collision attacks where two different files produce the same hash. However, in basic forensics, it is still used for rapid exact-match indexing of known files (like NIST NSRL OS files) because accidental collisions are astronomically rare.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Malware Analysis Concepts & Behavioral Triage",
                category = "Malware Analysis Concepts",
                description = "Static analysis (strings, PE headers, imports/exports, entropy), dynamic analysis (sandbox detonation, API hooking, registry monitoring), and IOC generation.",
                whyItExists = "To dissect suspicious files safely in isolated lab environments to understand their capabilities, IOCs, and remediation steps.",
                whereUsed = "Incident response triage, SOC malware labs, and threat intelligence feeds.",
                examples = "Calculating file entropy to determine if a Windows executable is packed or encrypted.",
                commonCommands = "strings -n 8 sample.bin | grep -iE \"http|registry|cmd\"\npeid sample.exe\nmd5sum sample.exe\nupx -d packed.exe",
                practiceExercises = "[{\"text\":\"Extract ASCII and Unicode strings from a sample lab binary\",\"isChecked\":false},{\"text\":\"Identify suspicious Windows API imports (VirtualAlloc, WriteProcessMemory) in a PE header\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What does high file entropy (> 7.5 out of 8.0) indicate during static malware analysis?\",\"answer\":\"High entropy indicates randomness in the file data, strongly suggesting that the binary is compressed (packed) or encrypted to obfuscate its code from static antivirus scanners.\"}]",
                difficultyLevel = "Advanced"
            ),
            LearningTopic(
                title = "Reverse Engineering Concepts & Disassembly",
                category = "Reverse Engineering Concepts",
                description = "x86/x64 assembly basics, registers (EAX, ESP, EIP), stack frames, function calling conventions, control flow graphs, and disassembler concepts.",
                whyItExists = "To understand compiled software functionality when source code is unavailable, such as verifying patching algorithms or analyzing closed-source drivers.",
                whereUsed = "Vulnerability research, malware deep dive, and legacy software auditing.",
                examples = "Analyzing assembly instructions around a conditional jump (JE/JNE) to understand password verification logic in an educational crackme challenge.",
                commonCommands = "objdump -M intel -d binary.elf\nreadelf -h binary.elf\nradare2 -c \"aaa; pdf @ main\" sample.bin",
                practiceExercises = "[{\"text\":\"Identify the function prologue (push rbp; mov rbp, rsp) in a disassembled ELF binary\",\"isChecked\":false},{\"text\":\"Trace variable assignments in x86-64 registers (RDI, RSI, RDX)\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"In x86 assembly, what is the role of the Instruction Pointer register (EIP/RIP)?\",\"answer\":\"The Instruction Pointer holds the memory address of the next assembly instruction to be executed by the CPU. Attackers often attempt to overwrite this register during buffer overflow assessments to redirect control flow.\"}]",
                difficultyLevel = "Advanced"
            ),
            LearningTopic(
                title = "Incident Response & 6-Step Methodology",
                category = "Incident Response",
                description = "NIST SP 800-61 Incident Response framework: 1. Preparation, 2. Identification, 3. Containment, 4. Eradication, 5. Recovery, 6. Lessons Learned.",
                whyItExists = "To provide a structured, repeatable framework to minimize damage, preserve evidence, and rapidly restore business operations during a security breach.",
                whereUsed = "Security Operations Centers (SOC), Computer Security Incident Response Teams (CSIRT), and table-top exercises.",
                examples = "Isolating a compromised workstation from the corporate VLAN while preserving RAM contents for live memory analysis.",
                commonCommands = "iptables -A INPUT -s 10.0.0.50 -j DROP\nss -tulpn | grep 4444\nkill -9 <PID>\ndd if=/dev/mem of=/mnt/usb/ram.img",
                practiceExercises = "[{\"text\":\"Draft an incident containment checklist for a suspected ransomware outbreak\",\"isChecked\":true},{\"text\":\"Conduct a table-top post-mortem review of a simulated web breach\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why is volatile memory (RAM) acquisition prioritized over disk imaging during the Identification and Containment phases?\",\"answer\":\"RAM is volatile and disappears immediately upon power-off or reboot. It contains critical live evidence such as decrypted network connections, running rootkits, encryption keys, and active user credentials that are never written to hard disk.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Threat Intelligence & IOC Enrichment",
                category = "Threat Intelligence",
                description = "Strategic, Operational, and Tactical threat intelligence. Indicators of Compromise (IOCs), Pyramid of Pain, STIX/TAXII protocols, and threat feeds.",
                whyItExists = "To transform raw security logs and attack data into actionable intelligence that helps defenders anticipate and block adversary infrastructure.",
                whereUsed = "Threat hunting teams, SIEM rule enrichment, and firewall blocking automation.",
                examples = "Mapping a newly discovered phishing domain to a known threat actor group using historical WHOIS and SSL certificate fingerprints.",
                commonCommands = "curl -X GET \"https://otx.alienvault.com/api/v1/indicators/IPv4/8.8.8.8/general\"\nwhois suspicious-lab-domain.com",
                practiceExercises = "[{\"text\":\"Classify 5 security findings according to David Bianco's Pyramid of Pain\",\"isChecked\":true},{\"text\":\"Perform WHOIS and DNS reconnaissance on an educational test domain using Silent Forensics Network Tools\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is David Bianco's Pyramid of Pain, and why are TTPs at the top?\",\"answer\":\"The Pyramid of Pain illustrates how difficult it is for an adversary to overcome defensive blocks. Hash values and IP addresses are at the bottom (trivial to change), whereas TTPs (Tactics, Techniques, and Procedures) are at the top because forcing an attacker to change their entire methodology causes them immense pain and effort.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Security Operations Center (SOC) & SIEM",
                category = "Security Operations",
                description = "Log ingestion, correlation rules, alert triage, SOAR (Security Orchestration, Automation, and Response), alert fatigue management, and KPI tracking.",
                whyItExists = "To provide continuous 24/7 centralized monitoring, detection, and analysis of security events across enterprise IT infrastructure.",
                whereUsed = "Enterprise SOCs, Managed Detection and Response (MDR) providers, and SIEM engineering.",
                examples = "Writing a correlation rule that triggers a high-severity alert if 5 failed logins are followed by 1 successful login within 60 seconds.",
                commonCommands = "index=security sourcetype=WinEventLog:Security EventCode=4625 | stats count by TargetUserName | where count > 5\ncat /var/log/syslog | grep -i alert",
                practiceExercises = "[{\"text\":\"Design a log retention and correlation tiering plan for a 500-endpoint organization\",\"isChecked\":false},{\"text\":\"Review alert severity matrix for false positive reduction\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the difference between Mean Time to Detect (MTTD) and Mean Time to Respond (MTTR)?\",\"answer\":\"MTTD measures the average time it takes for security monitoring systems or analysts to discover a potential security incident after it occurs. MTTR measures the average time it takes to contain, eradicate, and recover from that incident once detected.\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "Vulnerability Assessment Concepts & Scanning",
                category = "Vulnerability Assessment Concepts",
                description = "Automated vs manual scanning, credentialed vs non-credentialed scans, CVSS v3.1 scoring mechanics, false positive verification, and risk prioritization.",
                whyItExists = "To proactively discover, categorize, and prioritize known software vulnerabilities and misconfigurations before adversaries can exploit them.",
                whereUsed = "Enterprise vulnerability management programs, patch auditing, and compliance assessments.",
                examples = "Verifying whether an old OpenSSL version flagged by a scanner is actually vulnerable or if the Linux vendor backported the security patch.",
                commonCommands = "nmap -sV --script vuln 192.168.1.1\nopenvas-cli -u admin -w admin --start-scan",
                practiceExercises = "[{\"text\":\"Calculate a CVSS v3.1 base score for a read-only SQL injection vulnerability\",\"isChecked\":true},{\"text\":\"Review sample vulnerability scanner report and eliminate false positives based on OS versioning\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the primary advantage of credentialed vulnerability scanning over non-credentialed scanning?\",\"answer\":\"Credentialed scans log directly into the target operating system using administrative account credentials to inspect local registry keys, installed package versions, and file permissions, resulting in vastly higher accuracy and near-zero false positives compared to network-only port scans.\"}]",
                difficultyLevel = "Beginner"
            ),
            LearningTopic(
                title = "Penetration Testing Methodology & PTES",
                category = "Penetration Testing Methodology",
                description = "Penetration Testing Execution Standard (PTES): Pre-engagement Interactions, Intelligence Gathering, Threat Modeling, Vulnerability Analysis, Exploitation (Lab only), Post-Exploitation, and Reporting.",
                whyItExists = "To rigorously test the real-world effectiveness of defensive controls by simulating authorized adversary tactics under strict Rules of Engagement (RoE).",
                whereUsed = "Authorized security consultancies, red team assessments, and compliance validation.",
                examples = "Defining scope boundaries and emergency contact protocols in a Pre-Engagement Rules of Engagement document.",
                commonCommands = "cat roe_document.md | grep -E \"Scope|Authorized|Emergency\"\nls -la /lab_evidence/",
                practiceExercises = "[{\"text\":\"Draft a professional Rules of Engagement (RoE) document for a home lab network\",\"isChecked\":true},{\"text\":\"Complete a project checklist in Silent Forensics covering all 7 PTES phases\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why is the Pre-Engagement Interaction phase considered the most legally critical part of a penetration test?\",\"answer\":\"It establishes the formal legal contract, explicit IP address scope boundaries, testing time windows, and emergency escalation contacts. Performing any security testing without a signed Rules of Engagement constitutes unauthorized access and illegal hacking.\"}]",
                difficultyLevel = "Advanced"
            ),
            LearningTopic(
                title = "OWASP Top 10 Web Application Risks",
                category = "OWASP Top 10",
                description = "A01: Broken Access Control, A02: Cryptographic Failures, A03: Injection, A04: Insecure Design, A05: Security Misconfiguration, A06: Vulnerable Components, A07: Auth Failures, A08: Integrity Failures, A09: Logging Failures, A10: SSRF.",
                whyItExists = "To raise global awareness of the most critical security vulnerabilities found in web applications and provide developers with actionable defensive coding guidelines.",
                whereUsed = "Web application security testing, secure development lifecycle (SDLC), and developer training.",
                examples = "Preventing SQL Injection (A03) by universally enforcing parameterized queries and prepared statements instead of string concatenation.",
                commonCommands = "# Example of secure parameterized query in Python/SQLite:\ncursor.execute(\"SELECT * FROM users WHERE username = ? AND password = ?\", (user, pwd))",
                practiceExercises = "[{\"text\":\"Review 5 code snippets and match them to their corresponding OWASP Top 10 category\",\"isChecked\":true},{\"text\":\"Check web app cookie flags for A05: Security Misconfiguration\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why did Broken Access Control (A01) move to the #1 spot in the latest OWASP Top 10?\",\"answer\":\"Access control vulnerabilities (such as Insecure Direct Object References or missing function-level authorization) are widespread and difficult for automated vulnerability scanners to detect because they require understanding business logic and user role boundaries.\"}]",
                difficultyLevel = "Beginner"
            ),
            LearningTopic(
                title = "MITRE ATT&CK Framework Mapping",
                category = "MITRE ATT&CK",
                description = "Adversarial Tactics, Techniques, and Common Knowledge. Understanding Tactics (Why - e.g. Initial Access, Persistence) vs Techniques (How - e.g. T1190 Exploit Public-Facing Application).",
                whyItExists = "To provide a globally standardized knowledge base of adversary behavior based on real-world observations, enabling defenders to assess detection coverage systematically.",
                whereUsed = "Threat hunting, SOC detection engineering, red/blue team emulation plans, and EDR evaluation.",
                examples = "Mapping an observed PowerShell execution event to MITRE technique T1059.001 (Command and Scripting Interpreter: PowerShell).",
                commonCommands = "# Reference technique IDs in reporting:\n# T1566: Phishing\n# T1003: OS Credential Dumping (Lab context only)\n# T1078: Valid Accounts",
                practiceExercises = "[{\"text\":\"Map a simulated incident timeline to at least 4 distinct MITRE ATT&CK Tactics\",\"isChecked\":true},{\"text\":\"Look up detection recommendations for T1059.001 on the MITRE portal\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the difference between a MITRE ATT&CK Tactic and a Technique?\",\"answer\":\"A Tactic represents the adversary's tactical goal or reason for acting (the 'Why', such as Lateral Movement or Credential Access). A Technique represents the specific method or tool used to achieve that tactical goal (the 'How', such as Pass the Hash or Remote Desktop Protocol).\"}]",
                difficultyLevel = "Intermediate"
            ),
            LearningTopic(
                title = "CVE & NVD Vulnerability Databases",
                category = "CVE",
                description = "Common Vulnerabilities and Exposures (CVE) identifier system, National Vulnerability Database (NVD), CPE (Common Platform Enumeration), and advisory tracking.",
                whyItExists = "To provide unique, standardized identifiers for publicly known cybersecurity vulnerabilities, allowing automated tools and analysts to correlate patch data.",
                whereUsed = "Vulnerability management, automated patch management, and threat intelligence reporting.",
                examples = "Researching CVE-2021-44228 (Log4Shell) in the NVD to identify affected Apache Log4j versions and mitigation flags.",
                commonCommands = "curl -s https://services.nvd.nist.gov/rest/json/cves/2.0?cveId=CVE-2021-44228 | grep -o \"log4j\"",
                practiceExercises = "[{\"text\":\"Search NVD for recent CVEs affecting Apache HTTP Server 2.4\",\"isChecked\":true},{\"text\":\"Document the CVSS vector string and affected CPEs for a sample CVE report\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Who assigns CVE identifiers, and what is a CNA?\",\"answer\":\"CVE identifiers are assigned by MITRE and authorized CVE Numbering Authorities (CNAs). CNAs are software vendors, open-source projects, or research organizations authorized to assign CVE IDs to vulnerabilities discovered within their specific scope.\"}]",
                difficultyLevel = "Beginner"
            ),
            LearningTopic(
                title = "CWE (Common Weakness Enumeration)",
                category = "CWE",
                description = "Community-developed list of common software and hardware weakness types (e.g., CWE-89: SQL Injection, CWE-79: Cross-Site Scripting, CWE-78: OS Command Injection).",
                whyItExists = "While CVE identifies specific instances of vulnerabilities in particular products, CWE categorizes the underlying root-cause architectural or coding weaknesses.",
                whereUsed = "Secure software development, static application security testing (SAST), and educational coding standards.",
                examples = "Linking CVE-2023-12345 back to its root weakness CWE-20 (Improper Input Validation) to train developers on general prevention.",
                commonCommands = "# Reference CWEs in code review comments:\n# // Security Audit: Ensure validation to prevent CWE-22 (Path Traversal)",
                practiceExercises = "[{\"text\":\"Identify the correct CWE ID for an unvalidated file upload vulnerability\",\"isChecked\":true},{\"text\":\"Compare CWE-352 (CSRF) and CWE-79 (XSS) mitigation techniques\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the relationship between CVE, CWE, and CVSS?\",\"answer\":\"CWE defines the root cause software weakness type (the 'What kind of flaw'). CVE identifies the specific real-world occurrence of that flaw in a software product (the 'Where'). CVSS provides a numerical score assessing the severity and impact of that CVE (the 'How dangerous').\"}]",
                difficultyLevel = "Beginner"
            ),
            LearningTopic(
                title = "NIST Cybersecurity Framework (CSF 2.0)",
                category = "NIST",
                description = "The 6 Core Functions of NIST CSF 2.0: Identify (ID), Protect (PR), Detect (DE), Respond (RS), Recover (RC), and the newly added Govern (GV).",
                whyItExists = "To provide high-level, industry-agnostic strategic guidance for enterprise cybersecurity risk management and executive communication.",
                whereUsed = "Chief Information Security Officer (CISO) strategy, security program maturity assessments, and compliance auditing.",
                examples = "Using the 'Detect (DE)' core function to justify budget allocation for continuous network monitoring and SIEM deployment.",
                commonCommands = "# Mapping project checklist items to NIST CSF functions:\n# [PR.DS-1]: Data-at-rest is encrypted (Implemented via Room Database encryption)",
                practiceExercises = "[{\"text\":\"Map the Silent Forensics app security features to NIST CSF 2.0 Core Functions\",\"isChecked\":true},{\"text\":\"Conduct a gap analysis checklist for a simulated small business network\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"Why did NIST add 'Govern (GV)' as a 6th core function in CSF 2.0?\",\"answer\":\"'Govern' was added to emphasize that cybersecurity is not just a technical IT problem, but a core executive enterprise risk. It covers organizational leadership, risk strategy, policy management, and supply chain oversight that direct all other functions.\"}]",
                difficultyLevel = "Beginner"
            ),
            LearningTopic(
                title = "Lockheed Martin Cyber Kill Chain",
                category = "Cyber Kill Chain",
                description = "7-stage model of cyber attacks: 1. Reconnaissance, 2. Weaponization, 3. Delivery, 4. Exploitation, 5. Installation, 6. Command & Control (C2), 7. Actions on Objectives.",
                whyItExists = "To help defensive teams visualize stages of an intrusion and design defense-in-depth controls to break the adversary's chain at the earliest possible stage.",
                whereUsed = "Threat modeling, SOC alert categorization, and executive threat presentations.",
                examples = "Deploying email attachment sandboxing and SPF/DKIM validation to break the kill chain at Stage 3 (Delivery).",
                commonCommands = "# Analysis checklist:\n# Did we block at Stage 1 (Recon)? No.\n# Did we block at Stage 3 (Delivery)? Yes, attachment quarantined.",
                practiceExercises = "[{\"text\":\"Analyze a historical incident report and identify which security control broke the kill chain\",\"isChecked\":true},{\"text\":\"Compare Lockheed Martin Cyber Kill Chain against MITRE ATT&CK matrix granularity\",\"isChecked\":false}]",
                interviewQuestions = "[{\"question\":\"What is the primary difference between Lockheed Martin Cyber Kill Chain and MITRE ATT&CK?\",\"answer\":\"The Cyber Kill Chain is a high-level, linear, sequential 7-step model focused on perimeter defense and intrusion stages. MITRE ATT&CK is a comprehensive, non-linear matrix of hundreds of granular, behavioral techniques that an attacker can execute in arbitrary order, especially post-compromise.\"}]",
                difficultyLevel = "Beginner"
            )
        )

        for (topic in topics) {
            learningDao.insertTopic(topic)
        }

        // 2. Pre-populate Tool Encyclopedia (10+ comprehensive tools)
        val tools = listOf(
            ToolItem(
                name = "Wireshark",
                category = "Reconnaissance & Analysis",
                purpose = "World's foremost network protocol analyzer. Lets you capture and interactively browse the traffic running on a computer network.",
                installation = "sudo apt update && sudo apt install wireshark -y\n# On Windows/macOS: Download installer from wireshark.org",
                supportedOS = "Linux, Windows, macOS, BSD",
                examples = "Inspecting HTTP headers, filtering specific TCP conversations, extracting transferred files from PCAP dumps.",
                advantages = "Deep protocol dissection (2000+ protocols), rich GUI, robust display filter engine, free and open-source.",
                limitations = "Can consume massive RAM on large PCAP files; GUI is not ideal for high-speed automated CLI scripting (use tshark instead).",
                docLink = "https://www.wireshark.org/docs/",
                learningResources = "Wireshark University, SANS SEC503, Chris Sanders' Practical Packet Analysis book.",
                commonCommands = "# CLI companion (tshark) examples:\ntshark -r capture.pcap -Y \"http.request\" -T fields -e ip.src -e http.host\ntshark -i eth0 -f \"port 53\" -w dns_traffic.pcap\n# Common Wireshark GUI Display Filters:\nip.addr == 192.168.1.50 && tcp.port == 80\nhttp.request.method == \"POST\"\ntcp.flags.syn == 1 && tcp.flags.ack == 0",
                isBookmarked = true
            ),
            ToolItem(
                name = "Burp Suite Community Edition",
                category = "Web Analysis",
                purpose = "An integrated platform and web proxy for studying web application security, analyzing HTTP requests/responses, and manual session testing.",
                installation = "Download JAR or native installer from portswigger.net/burp/communitydownload\n# Run via terminal: java -jar burpsuite_community.jar",
                supportedOS = "Linux, Windows, macOS",
                examples = "Intercepting login POST requests to inspect cookie session tokens and test parameter handling in authorized lab applications.",
                advantages = "Industry-standard web proxy, intuitive repeater/intruder workflow, extensive BApp store ecosystem.",
                limitations = "Community edition lacks automated vulnerability scanning and throttles Intruder brute-force speed.",
                docLink = "https://portswigger.net/burp/documentation",
                learningResources = "PortSwigger Web Security Academy (Free interactive online labs), OWASP Web Testing Guide.",
                commonCommands = "# Configure browser proxy to point to:\n127.0.0.1:8080\n# Import PortSwigger CA Certificate into browser trust store to inspect HTTPS lab traffic.\n# Key shortcuts:\nCtrl+R (Send to Repeater)\nCtrl+I (Send to Intruder)\nCtrl+Shift+T (Toggle Intercept)",
                isBookmarked = true
            ),
            ToolItem(
                name = "SQLMap",
                category = "Web Analysis",
                purpose = "An open-source penetration testing tool that automates the process of detecting and demonstrating SQL injection flaws in lab databases.",
                installation = "sudo apt install sqlmap -y\n# Or clone git repository: git clone --depth 1 https://github.com/sqlmapproject/sqlmap.git sqlmap-dev",
                supportedOS = "Linux, Windows, macOS (Requires Python 3)",
                examples = "Testing an educational vulnerable web app URL parameter for boolean-based or time-blind SQL injection vulnerabilities.",
                advantages = "Supports six SQL injection techniques (boolean, time-blind, error, union, stacked, out-of-band), broad DBMS support (MySQL, Postgres, MSSQL, SQLite).",
                limitations = "Can generate noisy web logs; automated payloads may cause database locks or instability if throttles are not configured.",
                docLink = "https://sqlmap.org/",
                learningResources = "SQLMap official wiki, Damn Vulnerable Web Application (DVWA) SQLi labs.",
                commonCommands = "# Test lab URL GET parameter:\nsqlmap -u \"http://testphp.vulnweb.com/artists.php?artist=1\" --banner --batch\n# Parse HTTP request from saved Burp file:\nsqlmap -r burp_request.txt --dbs --level=2 --risk=1\n# Enforce rate limiting to protect lab stability:\nsqlmap -u \"http://lab.local/item?id=1\" --delay=1 --timeout=10",
                isBookmarked = false
            ),
            ToolItem(
                name = "Gobuster",
                category = "Reconnaissance",
                purpose = "A high-speed tool written in Go used to brute-force URIs (directories and files) in web sites, DNS subdomains, and Amazon S3 buckets.",
                installation = "sudo apt install gobuster -y\n# Or install via Go: go install github.com/OJ/gobuster/v3@latest",
                supportedOS = "Linux, Windows, macOS",
                examples = "Discovering hidden administrative backup directories (/admin/, /backup/, /config.json) on an authorized lab web server.",
                advantages = "Blazing fast concurrency due to Go routines, zero runtime dependencies, clean CLI output.",
                limitations = "Requires a high-quality wordlist (like SecLists); high thread counts can overwhelm fragile lab web servers or trigger WAF rate limits.",
                docLink = "https://github.com/OJ/gobuster",
                learningResources = "SecLists wordlist repository by Daniel Miessler, TryHackMe Recon rooms.",
                commonCommands = "# Directory scanning mode with common extensions:\ngobuster dir -u http://192.168.1.100 -w /usr/share/wordlists/dirb/common.txt -x php,txt,bak,db\n# DNS subdomain enumeration:\ngobuster dns -d lab-domain.local -w /usr/share/wordlists/seclists/Discovery/DNS/subdomains-top1mil-5000.txt\n# S3 bucket enumeration:\ngobuster s3 -w bucket_names.txt",
                isBookmarked = true
            ),
            ToolItem(
                name = "ffuf (Fuzz Faster U Fool)",
                category = "Reconnaissance & Web Analysis",
                purpose = "A fast web fuzzer written in Go for discovering virtual hosts, directory structures, and parameter injection points.",
                installation = "sudo apt install ffuf -y\n# Or go install github.com/ffuf/ffuf/v2@latest",
                supportedOS = "Linux, Windows, macOS",
                examples = "Fuzzing GET/POST parameters or filtering responses by word count and HTTP status codes during web assessments.",
                advantages = "Extremely flexible keyword replacement (FUZZ), powerful response filtering (-fc, -fs, -fw, -fl), outputs JSON for pipeline scripting.",
                limitations = "Can easily saturate network bandwidth if threads (-t) are set too high without rate limiting (-p).",
                docLink = "https://github.com/ffuf/ffuf",
                learningResources = "Everything you need to know about ffuf by Codingo, HackTheBox Bug Bounty paths.",
                commonCommands = "# Basic directory fuzzing:\nffuf -w /usr/share/wordlists/dirb/common.txt -u http://lab.local/FUZZ\n# Fuzzing POST parameters while filtering out 404 responses:\nffuf -w params.txt -u http://lab.local/login -X POST -d \"user=admin&pass=FUZZ\" -fc 404\n# Fuzzing Virtual Hosts (VHost):\nffuf -w subdomains.txt -u http://10.0.0.50 -H \"Host: FUZZ.lab.local\" -fs 2450",
                isBookmarked = false
            ),
            ToolItem(
                name = "Nmap (Network Mapper)",
                category = "Scanning & Reconnaissance",
                purpose = "The premier open-source utility for network discovery, port scanning, OS detection, and security auditing.",
                installation = "sudo apt install nmap -y\n# Windows/macOS: Download Zenmap/installer from nmap.org",
                supportedOS = "Linux, Windows, macOS, BSD, Solaris",
                examples = "Scanning a local subnet to identify active hosts, open TCP/UDP ports, and running service banners in a home lab.",
                advantages = "Unmatched accuracy, NSE (Nmap Scripting Engine) allows custom vulnerability checks, supports TCP SYN/Connect/ACK/UDP scanning.",
                limitations = "UDP scanning can be slow; aggressive scans (-A or -T5) are easily detected by modern IDS/firewalls.",
                docLink = "https://nmap.org/book/",
                learningResources = "Nmap Network Scanning official book by Gordon Lyon (Fyodor).",
                commonCommands = "# Quick SYN scan of top 1000 ports with service version detection:\nnmap -sS -sV -T4 192.168.1.1\n# Comprehensive OS detection, version scanning, and default scripts against lab subnet:\nnmap -A -p- 10.0.0.0/24\n# Run NSE vulnerability scripts against target HTTP server:\nnmap --script http-enum,http-headers -p 80,443 lab.local\n# Scan UDP ports:\nnmap -sU --top-ports 50 192.168.1.50",
                isBookmarked = true
            ),
            ToolItem(
                name = "Amass",
                category = "Reconnaissance & OSINT",
                purpose = "In-depth Attack Surface Mapping and DNS enumeration tool developed by OWASP using open-source information gathering and active reconnaissance.",
                installation = "sudo apt install amass -y\n# Or go install github.com/owasp-amass/amass/v3/...@master",
                supportedOS = "Linux, Windows, macOS",
                examples = "Mapping all public subdomains and ASN relationships for an organization's authorized external bug bounty scope.",
                advantages = "Integrates with dozens of API keys (Shodan, SecurityTrails, VirusTotal, Censys), builds rich relational graph databases.",
                limitations = "Configuration file can be complex to tune; passive runs can take a long time to query external APIs.",
                docLink = "https://github.com/owasp-amass/amass",
                learningResources = "OWASP Amass user guide, OSINT techniques documentation.",
                commonCommands = "# Passive enum without sending traffic to target:\namass enum -passive -d example-lab.org\n# Active enum with brute forcing and graph saving:\namass enum -active -brute -d example-lab.org -dir ./amass_out\n# View discovered names in DB:\namass db -names -d example-lab.org",
                isBookmarked = false
            ),
            ToolItem(
                name = "Subfinder",
                category = "Reconnaissance & OSINT",
                purpose = "A subdomain discovery tool that discovers valid subdomains for websites by using passive online sources.",
                installation = "sudo apt install subfinder -y\n# Or go install -v github.com/projectdiscovery/subfinder/v2/cmd/subfinder@latest",
                supportedOS = "Linux, Windows, macOS",
                examples = "Rapidly harvesting list of target subdomains before piping output into httpx to check for live HTTP servers.",
                advantages = "Strictly passive (never touches target infrastructure directly), extremely fast, modular architecture by ProjectDiscovery.",
                limitations = "Relies on third-party search engines and certificate transparency logs; requires API keys for maximum yield.",
                docLink = "https://github.com/projectdiscovery/subfinder",
                learningResources = "ProjectDiscovery ecosystem guides.",
                commonCommands = "# Run fast passive subdomain enum:\nsubfinder -d lab-target.org -o subdomains.txt\n# Pipe results directly into httpx to find live hosts:\nsubfinder -d lab-target.org -silent | httpx -title -tech-detect -status-code\n# Use specific resolvers and config:\nsubfinder -d lab-target.org -r 8.8.8.8,1.1.1.1 -v",
                isBookmarked = false
            ),
            ToolItem(
                name = "theHarvester",
                category = "Reconnaissance & OSINT",
                purpose = "An OSINT tool designed to gather emails, subdomains, hosts, employee names, open ports, and banners from public search engines and PGP key servers.",
                installation = "sudo apt install theharvester -y\n# Or pip install theHarvester",
                supportedOS = "Linux, Windows, macOS",
                examples = "Gathering corporate email address formatting and external hostnames during the early intelligence gathering phase of a security assessment.",
                advantages = "Simple command-line interface, gathers data from Google, Bing, LinkedIn, Shodan, DuckDuckGo, and VirusTotal simultaneously.",
                limitations = "Search engine rate limits and CAPTCHAs can block scraping without API keys or proxy rotation.",
                docLink = "https://github.com/laramies/theHarvester",
                learningResources = "OSINT Framework (osintframework.com).",
                commonCommands = "# Search across multiple engines for first 500 results:\ntheHarvester -d lab-company.org -l 500 -b google,bing,duckduckgo -f lab_report.html\n# Query Shodan for specific domain IPs (requires API key in api-keys.yaml):\ntheHarvester -d lab-company.org -b shodan",
                isBookmarked = false
            ),
            ToolItem(
                name = "Nikto",
                category = "Scanning & Web Analysis",
                purpose = "An open-source web server scanner that performs comprehensive tests against web servers for over 6,700 potentially dangerous files/programs, outdated versions, and server misconfigurations.",
                installation = "sudo apt install nikto -y\n# Or git clone https://github.com/sullo/nikto.git",
                supportedOS = "Linux, Windows, macOS (Requires Perl)",
                examples = "Quickly scanning an educational Apache/Nginx server for default index files, missing security headers, or outdated SSL ciphers.",
                advantages = "Extensive vulnerability database, checks for default files and server banners, simple one-line syntax.",
                limitations = "Very loud and easily blocked by any WAF/IDS; scans can take significant time on large web applications.",
                docLink = "https://github.com/sullo/nikto",
                learningResources = "Nikto manual and web server hardening checklists.",
                commonCommands = "# Basic web server vulnerability scan:\nnikto -h http://192.168.1.50\n# Scan specific port with SSL enabled:\nnikto -h https://lab-server.local:443 -ssl\n# Output scan results to HTML format for reporting:\nnikto -h http://lab.local -output report.html -Format htm",
                isBookmarked = false
            ),
            ToolItem(
                name = "John the Ripper (Jumbo)",
                category = "Cryptography & Forensics",
                purpose = "A fast password hash cracker used to audit password security strength and recover lost credentials from hashes extracted during digital forensics.",
                installation = "sudo apt install john -y\n# Build community jumbo patch from github.com/openwall/john",
                supportedOS = "Linux, Windows, macOS",
                examples = "Cracking NTLM or SHA-512 password hashes extracted from a simulated Windows SAM registry dump using dictionary wordlists.",
                advantages = "Supports hundreds of hash formats (ZIP, PDF, NTLM, SSH keys, Kerberos), automatic hash format detection, powerful mangling rules.",
                limitations = "CPU-intensive (Hashcat is faster for pure GPU cracking); syntax for custom rules can be steep.",
                docLink = "https://www.openwall.com/john/doc/",
                learningResources = "Openwall John community forums, SANS password auditing guidelines.",
                commonCommands = "# Run wordlist attack against password hash file:\njohn --wordlist=/usr/share/wordlists/rockyou.txt --format=NT hashes.txt\n# Show cracked passwords:\njohn --show hashes.txt\n# Convert ZIP archive password to John crackable hash:\nzip2john protected_lab.zip > zip_hash.txt",
                isBookmarked = false
            ),
            ToolItem(
                name = "Autopsy / The Sleuth Kit (TSK)",
                category = "Digital Forensics",
                purpose = "A digital forensics platform and graphical interface to The Sleuth Kit and other digital forensics tools for analyzing hard drives and smartphones.",
                installation = "Download Windows/Linux installer from sleuthkit.org/autopsy/\n# TSK CLI: sudo apt install sleuthkit -y",
                supportedOS = "Windows, Linux, macOS",
                examples = "Ingesting a raw DD or E01 disk image to timeline deleted file recovery, analyze web browser history, and keyword search unallocated clusters.",
                advantages = "Extensive modular ingest pipelines (hash lookup, EXIF extraction, keyword search), collaborative multi-user investigation support, industry standard.",
                limitations = "Large disk images require substantial RAM and disk storage for index databases.",
                docLink = "https://www.sleuthkit.org/autopsy/docs/api-docs/",
                learningResources = "Basics of Digital Forensics by John Sammons, Autopsy online training course.",
                commonCommands = "# TSK CLI file system layer analysis:\nfsstat -f ntfs /dev/sdb1\n# List files including deleted entries:\nfls -f ntfs -d /dev/sdb1\n# Recover inode content to local file:\nicat -f ntfs /dev/sdb1 12345 > recovered_file.bin",
                isBookmarked = true
            )
        )

        for (tool in tools) {
            toolDao.insertTool(tool)
        }

        // 3. Pre-populate Sample Projects (3 clean lab projects)
        val sampleProjects = listOf(
            Project(
                title = "Lab Assessment: OWASP Web App Triage",
                description = "Authorized local lab assessment of a deliberately vulnerable web application (Juice Shop / DVWA) to practice identifying OWASP Top 10 flaws.",
                notes = "Target IP: 192.168.1.100 (Isolated Host-Only Docker VLAN).\nGoal: Document SQLi in login parameter and missing X-Frame-Options header.",
                status = "In Progress",
                timelineDate = "July 2026 - Sprint 1",
                checklistJson = "[{\"id\":\"1\",\"text\":\"Verify Scope & signed Rules of Engagement\",\"isChecked\":true},{\"id\":\"2\",\"text\":\"Perform passive Nmap banner grab on port 80/443\",\"isChecked\":true},{\"id\":\"3\",\"text\":\"Configure Burp Suite proxy and inspect session cookies\",\"isChecked\":true},{\"id\":\"4\",\"text\":\"Test boolean SQLi payload on /artists.php GET parameter\",\"isChecked\":false},{\"id\":\"5\",\"text\":\"Compile remediation report with parameterized query examples\",\"isChecked\":false}]",
                attachmentsCount = 3,
                reportsCount = 1,
                isFavorite = true
            ),
            Project(
                title = "Forensic Investigation: USB Evidence Image E01",
                description = "Digital forensics analysis of a 16GB Kingston USB thumb drive disk image retrieved from a simulated corporate data leakage exercise.",
                notes = "Chain of Custody ID: CC-2026-088\nAcquisition MD5: 9e107d9d372bb6826bd81d3542a419d6\nTool used: FTK Imager & Autopsy 4.20.",
                status = "Active",
                timelineDate = "August 2026",
                checklistJson = "[{\"id\":\"1\",\"text\":\"Verify SHA-256 acquisition image hash before mounting\",\"isChecked\":true},{\"id\":\"2\",\"text\":\"Mount image in Read-Only mode using write blocker emulation\",\"isChecked\":true},{\"id\":\"3\",\"text\":\"Run Mactime super-timeline analysis for deleted .DOCX files\",\"isChecked\":false},{\"id\":\"4\",\"text\":\"Extract EXIF GPS metadata from recovered JPEG images\",\"isChecked\":false}]",
                attachmentsCount = 5,
                reportsCount = 1,
                isFavorite = true
            ),
            Project(
                title = "Network Traffic Audit: DNS Tunneling Detection",
                description = "Analyzing a 500MB PCAP network capture from a home lab router to detect simulated DNS tunneling and abnormal TXT record queries.",
                notes = "Hypothesis: An internal host (10.0.0.45) is beaconing via high-frequency DNS TXT queries to an external nameserver.",
                status = "Completed",
                timelineDate = "June 2026",
                checklistJson = "[{\"id\":\"1\",\"text\":\"Filter PCAP in Wireshark using 'dns.qry.type == 16' (TXT records)\",\"isChecked\":true},{\"id\":\"2\",\"text\":\"Measure entropy and length of subdomain query strings\",\"isChecked\":true},{\"id\":\"3\",\"text\":\"Extract base64 encoded payload chunks from DNS responses\",\"isChecked\":true},{\"id\":\"4\",\"text\":\"Write Snort/Suricata IDS rule to alert on queries > 60 characters\",\"isChecked\":true}]",
                attachmentsCount = 2,
                reportsCount = 2,
                isFavorite = false
            )
        )

        for (proj in sampleProjects) {
            projectDao.insertProject(proj)
        }

        // 4. Pre-populate Personal Notes
        val sampleNotes = listOf(
            Note(
                title = "Cheat Sheet: Linux Privilege Escalation Checklists",
                content = """
# Linux Privilege Escalation Triage

When auditing a Linux endpoint during an authorized CTF or lab exam, run this systematic checklist:

### 1. System & Kernel Enumeration
```bash
uname -a
cat /etc/issue
cat /etc/os-release
hostname
```

### 2. User & Group Privileges
Check if current user can run sudo commands without password:
```bash
sudo -l
id
whoami
```
*Tip: If `sudo -l` lists binaries like `vim`, `find`, `man`, `less`, or `python`, check [GTFOBins](https://gtfobins.github.io) for escape sequences!*

### 3. SUID Binaries Hunting
```bash
find / -perm -u=s -type f 2>/dev/null
```

### 4. Writable Cron Jobs & Systemd Timers
```bash
cat /etc/crontab
ls -la /etc/cron.*
systemctl list-timers --all
```
                """.trimIndent(),
                folder = "Linux",
                tags = "privesc, bash, linux, ctf, gtfobins",
                isFavorite = true
            ),
            Note(
                title = "Wireshark Display Filters Cheat Sheet",
                content = """
# Wireshark Essential Filters

Useful filters for rapid packet analysis in digital forensics labs:

| Purpose | Display Filter Syntax |
| :--- | :--- |
| **Filter by IP** | `ip.addr == 192.168.1.50` |
| **Filter by Destination Port** | `tcp.dstport == 443 || tcp.dstport == 80` |
| **Find HTTP POSTs** | `http.request.method == "POST"` |
| **Find DNS Queries** | `dns.qry.name contains "suspicious"` |
| **Detect SYN Scans** | `tcp.flags.syn == 1 && tcp.flags.ack == 0` |
| **HTTP Error Codes** | `http.response.code >= 400` |
| **SMB File Transfers** | `smb2.filename` |

### Pro Tip for TCP Stream Follow
To follow TCP Stream 0 in terminal using tshark:
```bash
tshark -r capture.pcap -q -z follow,tcp,ascii,0
```
                """.trimIndent(),
                folder = "Forensics",
                tags = "wireshark, pcap, network, analysis",
                isFavorite = true
            ),
            Note(
                title = "Python Sniffer & Header Parser Snippet",
                content = """
# Raw Socket Network Sniffer in Python

An educational script to understand IP header unpacking:

```python
import socket
import struct

def start_sniffer():
    # Create raw socket (Linux requires sudo)
    s = socket.socket(socket.AF_INET, socket.SOCK_RAW, socket.IPPROTO_TCP)
    
    while True:
        raw_data, addr = s.recvfrom(65535)
        ip_header = raw_data[0:20]
        iph = struct.unpack('!BBHHHBBH4s4s', ip_header)
        
        version_ihl = iph[0]
        version = version_ihl >> 4
        ihl = version_ihl & 0xF
        iph_length = ihl * 4
        
        ttl = iph[5]
        protocol = iph[6]
        src_ip = socket.inet_ntoa(iph[8])
        dst_ip = socket.inet_ntoa(iph[9])
        
        print(f"[IP] {src_ip} -> {dst_ip} | Protocol: {protocol} | TTL: {ttl}")

if __name__ == "__main__":
    start_sniffer()
```
                """.trimIndent(),
                folder = "Python",
                tags = "python, networking, socket, scripting",
                isFavorite = false
            ),
            Note(
                title = "OWASP Secure Coding Recommendations",
                content = """
# Developer Hardening Best Practices

1. **Input Validation**: Strictly validate all untrusted input against an allowlist (regex). Never rely solely on client-side validation.
2. **Output Encoding**: Context-aware HTML entity encoding prevents XSS.
3. **Authentication**: Enforce multi-factor authentication (MFA) and secure session cookies (`HttpOnly`, `Secure`, `SameSite=Strict`).
4. **Error Handling**: Never display stack traces or SQL syntax errors to end users. Log details internally with correlation IDs.
5. **Cryptography**: Use PBKDF2, Argon2id, or bcrypt for passwords. Never roll custom crypto!
                """.trimIndent(),
                folder = "Web Security",
                tags = "owasp, secure-coding, sdlc, appsec",
                isFavorite = false
            )
        )

        for (note in sampleNotes) {
            noteDao.insertNote(note)
        }

        // 5. Pre-populate Sample Reports
        val sampleReports = listOf(
            Report(
                title = "Executive Lab Assessment: OWASP Vulnerability Verification",
                date = "2026-07-24",
                author = "Lead Investigator (Silent Forensics Lab)",
                summary = "During an authorized security assessment of the local testing environment (Juice Shop Demo v14.2), several critical security misconfigurations and input validation flaws were documented.",
                observations = "1. Unvalidated search parameters allowed reflected Cross-Site Scripting (XSS).\n2. Login authentication bypass was demonstrated via SQL injection in the email field (`admin' --`).\n3. The web server failed to return security headers such as `Content-Security-Policy` and `Strict-Transport-Security`.",
                evidence = "HTTP GET /rest/products/search?q=<script>alert(1)</script> HTTP/1.1\nHost: 192.168.1.100\nResponse status: 200 OK with unescaped script tag executed in browser DOM.",
                notes = "All testing was conducted under strictly authorized laboratory Rules of Engagement without impact to production networks.",
                recommendations = "1. Replace all dynamic SQL string concatenation with prepared statements and parameterized queries.\n2. Implement a global Content Security Policy (CSP) header.\n3. Implement automated SAST/DAST scanning in the CI/CD deployment pipeline.",
                format = "Markdown",
                projectId = 1
            ),
            Report(
                title = "Digital Forensics Triage: USB Evidence Artifact Summary",
                date = "2026-07-20",
                author = "Forensic Examiner #042",
                summary = "Analysis of disk image E01 (Kingston 16GB USB) identified 42 deleted files and 3 encrypted ZIP archives containing sensitive confidential design schematics.",
                observations = "Using file carving techniques (Sleuth Kit icat), deleted spreadsheets were successfully recovered from unallocated clusters. Analysis of Windows Prefetch logs confirmed that an external archive utility (7-Zip) was executed immediately prior to USB device unmounting.",
                evidence = "SHA-256 Hash of recovered archive `schematics_backup.zip`: e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855.",
                notes = "Evidence chain of custody verified; write blocker verification logs stored in case file folder /evidence/logs/.",
                recommendations = "1. Restrict USB mass storage device mounting via Windows Group Policy Object (GPO) across all corporate workstations.\n2. Enforce full-disk encryption (BitLocker) and endpoint DLP (Data Loss Prevention) software.",
                format = "PDF",
                projectId = 2
            )
        )

        for (rep in sampleReports) {
            reportDao.insertReport(rep)
        }

        // 6. Pre-populate Lab Files (8 mock educational files)
        val sampleFiles = listOf(
            FileItem(
                fileName = "apache_access_error_log_sample.log",
                fileType = "TXT",
                fileSize = "48 KB",
                dateAdded = "2026-07-24",
                contentPreview = "192.168.1.15 - - [24/Jul/2026:10:14:22 +0000] \"GET /admin/config.php HTTP/1.1\" 404 230 \"-\" \"Mozilla/5.0 (compatible; Nmap Scripting Engine; https://nmap.org/book/nse.html)\"\n10.0.0.88 - - [24/Jul/2026:10:15:01 +0000] \"POST /login HTTP/1.1\" 200 4502 \"http://lab.local/login\" \"Mozilla/5.0 (X11; Linux x86_64; rv:109.0) Gecko/20100101 Firefox/115.0\"\n192.168.1.15 - - [24/Jul/2026:10:15:10 +0000] \"GET /?page=../../../../etc/passwd HTTP/1.1\" 200 1420 \"-\" \"sqlmap/1.7.2#dev (https://sqlmap.org)\"",
                tags = "log, web, apache, nmap, sqlmap",
                isBookmarked = true
            ),
            FileItem(
                fileName = "rules_of_engagement_template.docx",
                fileType = "DOCX",
                fileSize = "120 KB",
                dateAdded = "2026-07-22",
                contentPreview = "PENETRATION TESTING RULES OF ENGAGEMENT (RoE)\n\n1. PURPOSE & AUTHORIZATION: This document authorizes Silent Forensics testing team to perform security assessments against the agreed local lab scope.\n2. IN-SCOPE IP RANGE: 192.168.1.100 to 192.168.1.150 (Lab VLAN only).\n3. EXCLUDED SCOPE: Production Active Directory domain controllers, medical devices, and cloud production infrastructure are strictly out of scope.\n4. EMERGENCY CONTACTS: Lead Lab Supervisor - Phone: 555-0199.",
                tags = "legal, roe, scope, compliance",
                isBookmarked = true
            ),
            FileItem(
                fileName = "network_packet_capture_dns.pcap",
                fileType = "ZIP",
                fileSize = "1.4 MB",
                dateAdded = "2026-07-21",
                contentPreview = "[PCAP BINARY HEADER] Magic: 0xa1b2c3d4 | Version: 2.4 | Snaplen: 65535 | LinkType: Ethernet (1)\n[Packet 1] 10.0.0.45 -> 8.8.8.8 | DNS Standard query 0x1234 TXT c2-beacon-payload-chunk1.bad-lab.local\n[Packet 2] 8.8.8.8 -> 10.0.0.45 | DNS Standard query response TXT \"base64_encoded_command_response_here\"",
                tags = "pcap, wireshark, dns, network",
                isBookmarked = false
            ),
            FileItem(
                fileName = "android_manifest_sample_vulnerable.xml",
                fileType = "TXT",
                fileSize = "15 KB",
                dateAdded = "2026-07-19",
                contentPreview = "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"com.lab.vulnerableapp\">\n    <uses-permission android:name=\"android.permission.INTERNET\" />\n    <uses-permission android:name=\"android.permission.READ_SMS\" />\n    <uses-permission android:name=\"android.permission.READ_CONTACTS\" />\n    <application android:allowBackup=\"true\" android:debuggable=\"true\" android:exported=\"true\">\n        <activity android:name=\".AdminConsoleActivity\" android:exported=\"true\" />\n    </application>\n</manifest>",
                tags = "manifest, android, apk, mobile",
                isBookmarked = false
            ),
            FileItem(
                fileName = "port_scan_results_subnet.json",
                fileType = "JSON",
                fileSize = "8 KB",
                dateAdded = "2026-07-18",
                contentPreview = "{\n  \"scan_date\": \"2026-07-18T14:30:00Z\",\n  \"target_subnet\": \"192.168.1.0/24\",\n  \"hosts\": [\n    {\n      \"ip\": \"192.168.1.100\",\n      \"status\": \"up\",\n      \"hostname\": \"lab-web-svc.local\",\n      \"open_ports\": [\n        {\"port\": 22, \"service\": \"ssh\", \"banner\": \"OpenSSH 8.2p1\"},\n        {\"port\": 80, \"service\": \"http\", \"banner\": \"Apache/2.4.41 (Ubuntu)\"},\n        {\"port\": 3306, \"service\": \"mysql\", \"banner\": \"MySQL 5.7.38\"}\n      ]\n    }\n  ]\n}",
                tags = "json, nmap, recon, ports",
                isBookmarked = false
            ),
            FileItem(
                fileName = "sample_hash_list_evidence.csv",
                fileType = "CSV",
                fileSize = "6 KB",
                dateAdded = "2026-07-15",
                contentPreview = "FileName,MD5,SHA256,FileStatus\nconfig.php,5d41402abc4b2a76b9719d911017c592,2c26b46b68ffc68ff99b453c1d30413413422d706483bfa0f98a5e886266e7ae,Verified\nmalicious_payload.sh,098f6bcd4621d373cade4e832627b4f6,9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08,Suspicious\nsystem_kernel.elf,8f14e45fceea167a5a36dedd4bea2543,e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855,Baseline",
                tags = "csv, hashes, md5, sha256, forensics",
                isBookmarked = true
            ),
            FileItem(
                fileName = "windows_security_event_log_4624.txt",
                fileType = "TXT",
                fileSize = "22 KB",
                dateAdded = "2026-07-14",
                contentPreview = "An account was successfully logged on.\n\nSubject:\n\tSecurity ID:\t\tSYSTEM\n\tAccount Name:\t\tWIN-LAB-PC$\n\tAccount Domain:\t\tLABDOMAIN\n\tLogon ID:\t\t0x3E7\n\nLogon Information:\n\tLogon Type:\t\t3 (Network)\n\tRestricted Admin Mode:\tNo\n\tVirtual Account:\t\tNo\n\tImpersonation Level:\tImpersonation\n\nNew Logon:\n\tSecurity ID:\t\tLABDOMAIN\\LabAdmin\n\tAccount Name:\t\tLabAdmin\n\tAccount Domain:\t\tLABDOMAIN\n\tLogon ID:\t\t0x12A4F\n\tLogon GUID:\t\t{00000000-0000-0000-0000-000000000000}\n\nNetwork Information:\n\tWorkstation Name:\tREMOTE-DEV\n\tSource Network Address:\t192.168.1.120\n\tSource Port:\t\t54321",
                tags = "windows, eventlog, security, auth",
                isBookmarked = false
            ),
            FileItem(
                fileName = "forensic_timeline_mactime.txt",
                fileType = "TXT",
                fileSize = "35 KB",
                dateAdded = "2026-07-10",
                contentPreview = "Date        Time     Size    MACB  Permissions  Owner  Group  File Name\n--------------------------------------------------------------------------------\n2026-07-10  08:14:02 14201   .a..  -rw-r--r--   root   root   /var/log/auth.log\n2026-07-10  08:14:55 5120    m.c.  -rwxr-xr-x   www    www    /var/www/html/upload/shell.php\n2026-07-10  08:15:12 88210   ..c.  -rw-------   root   root   /root/.bash_history",
                tags = "timeline, mactime, forensics, filesystem",
                isBookmarked = false
            )
        )

        for (file in sampleFiles) {
            fileDao.insertFile(file)
        }
    }
}
