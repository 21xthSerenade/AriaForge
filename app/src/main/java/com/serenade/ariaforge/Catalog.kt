package com.serenade.ariaforge

/**
 * AriaForge tool catalog.
 *
 * Static seed data shaped like the Kali package metadata that a later stage
 * will sync for real. Nothing here gates, filters, or blocks any tool:
 * interface and root labels are information only, and every tool stays
 * installable in Rootless and Root mode alike.
 */

/** One installable tool from the catalog. */
data class Tool(
    val name: String,
    val pkg: String,
    val category: String,
    val subcategory: String,
    val description: String,
    val sizeMb: Double,
    val version: String,
    /** "CLI" or "GUI". */
    val iface: String,
    /** "Rootless", "Partial", or "Root features". Information only, never a gate. */
    val note: String,
    val command: String,
    val deps: List<String>,
    val examples: List<String>,
    val popular: Boolean,
    val updated: Boolean,
    /** Seed state for the first launch; real state is persisted by the app. */
    val installed: Boolean = false
)

/** A top level Store category with its subcategories and Kali metapackage. */
data class Category(
    val name: String,
    val subcategories: List<String>,
    val metapackage: String
)

/** A background service the dashboard can start and stop. */
data class ServiceItem(
    val name: String,
    val port: Int,
    val detail: String
)

/** One saved output file inside a per tool Files folder. */
data class FileItem(
    val folder: String,
    val name: String,
    val sizeKb: Int,
    val modified: String,
    val content: String
)

/** One queued install, update, or removal job. Progress is 0 to 100. */
data class QueueItem(
    val tool: String,
    val pkg: String,
    val action: String,
    val status: String,
    val progress: Int
)

object Catalog {

    val categories: List<Category> = listOf(
        Category("Reconnaissance", listOf("Subdomain Enumeration", "OSINT", "DNS"), "kali-tools-information-gathering"),
        Category("Web", listOf("Vulnerability Scanning", "Fuzzing and Brute Force", "Proxy and Interception"), "kali-tools-web"),
        Category("Credential Access", listOf("Password Cracking", "Network Logon", "Hash Tools"), "kali-tools-passwords"),
        Category("Discovery", listOf("Network Scanning", "Host Discovery", "Service Enumeration"), "kali-tools-information-gathering"),
        Category("Exploitation", listOf("Frameworks", "Payloads and Shells", "Privilege Escalation"), "kali-tools-exploitation"),
        Category("Wireless", listOf("Wi-Fi Auditing", "Network Interception"), "kali-tools-wireless"),
        Category("Forensics", listOf("Disk and Memory", "File Analysis", "Steganography"), "kali-tools-forensics"),
        Category("Services", listOf("Remote Access", "Web Servers", "Databases"), "kali-linux-headless"),
    )

    val tools: List<Tool> = listOf(
        // Reconnaissance
        Tool("Subfinder", "subfinder", "Reconnaissance", "Subdomain Enumeration", "Passive subdomain enumeration using public sources.", 18.2, "2.6.7", "CLI", "Rootless", "subfinder", listOf("ca-certificates"), listOf("subfinder -d example.com", "subfinder -d example.com -o subs.txt"), true, true, true),
        Tool("Amass", "amass", "Reconnaissance", "Subdomain Enumeration", "In depth attack surface mapping and asset discovery.", 64.5, "4.2.0", "CLI", "Rootless", "amass", listOf("ca-certificates"), listOf("amass enum -d example.com", "amass intel -d example.com"), true, false, false),
        Tool("theHarvester", "theharvester", "Reconnaissance", "OSINT", "Gather emails, subdomains and hosts from public sources.", 9.8, "4.6.0", "CLI", "Rootless", "theHarvester", listOf("python3"), listOf("theHarvester -d example.com -b duckduckgo"), false, true, false),
        Tool("Sherlock", "sherlock", "Reconnaissance", "OSINT", "Hunt down social media accounts by username.", 6.4, "0.15.0", "CLI", "Rootless", "sherlock", listOf("python3"), listOf("sherlock username"), false, false, false),
        Tool("Recon-ng", "recon-ng", "Reconnaissance", "OSINT", "Web reconnaissance framework with modular OSINT tools.", 22.1, "5.1.2", "CLI", "Rootless", "recon-ng", listOf("python3"), listOf("recon-ng", "marketplace install all"), false, false, false),
        Tool("dnsrecon", "dnsrecon", "Reconnaissance", "DNS", "DNS enumeration, zone transfer checks and record brute force.", 4.7, "1.3.1", "CLI", "Rootless", "dnsrecon", listOf("python3", "bind9-dnsutils"), listOf("dnsrecon -d example.com", "dnsrecon -d example.com -t brt"), false, true, false),
        Tool("Fierce", "fierce", "Reconnaissance", "DNS", "Domain scanner for locating non contiguous IP space.", 3.9, "1.6.0", "CLI", "Rootless", "fierce", listOf("python3"), listOf("fierce --domain example.com"), false, false, false),
        // Web
        Tool("Nuclei", "nuclei", "Web", "Vulnerability Scanning", "Template based vulnerability scanner for web and network targets.", 38.6, "3.3.7", "CLI", "Rootless", "nuclei", listOf("ca-certificates"), listOf("nuclei -u https://example.com", "nuclei -l urls.txt -severity high,critical"), true, true, true),
        Tool("Nikto", "nikto", "Web", "Vulnerability Scanning", "Web server scanner for dangerous files and outdated software.", 5.2, "2.5.0", "CLI", "Rootless", "nikto", listOf("perl"), listOf("nikto -h https://example.com"), true, false, false),
        Tool("SQLMap", "sqlmap", "Web", "Vulnerability Scanning", "Automatic SQL injection detection and database takeover.", 14.9, "1.8.12", "CLI", "Rootless", "sqlmap", listOf("python3"), listOf("sqlmap -u 'https://example.com/item?id=1' --batch", "sqlmap -u 'https://example.com/item?id=1' --dbs"), true, true, true),
        Tool("WPScan", "wpscan", "Web", "Vulnerability Scanning", "WordPress security scanner for plugins, themes and users.", 28.3, "3.8.27", "CLI", "Rootless", "wpscan", listOf("ruby"), listOf("wpscan --url https://example.com", "wpscan --url https://example.com --enumerate u"), false, true, false),
        Tool("Gobuster", "gobuster", "Web", "Fuzzing and Brute Force", "Directory, DNS and virtual host brute forcing in Go.", 11.7, "3.6.0", "CLI", "Rootless", "gobuster", listOf("wordlists"), listOf("gobuster dir -u https://example.com -w /usr/share/wordlists/dirb/common.txt"), true, false, false),
        Tool("ffuf", "ffuf", "Web", "Fuzzing and Brute Force", "Fast web fuzzer for directories, parameters and headers.", 9.1, "2.1.0", "CLI", "Rootless", "ffuf", listOf("wordlists"), listOf("ffuf -u https://example.com/FUZZ -w /usr/share/wordlists/dirb/common.txt"), true, true, false),
        Tool("Burp Suite", "burpsuite", "Web", "Proxy and Interception", "Intercepting proxy and web application security testing platform.", 412.0, "2024.10.1", "GUI", "Partial", "burpsuite", listOf("openjdk-17-jre"), listOf("burpsuite"), true, true, false),
        Tool("OWASP ZAP", "zaproxy", "Web", "Proxy and Interception", "Open source web application scanner and intercepting proxy.", 186.4, "2.15.0", "GUI", "Partial", "zaproxy", listOf("openjdk-17-jre"), listOf("zaproxy", "zap.sh -cmd -quickurl https://example.com"), false, false, false),
        // Credential Access
        Tool("John the Ripper", "john", "Credential Access", "Password Cracking", "Fast password cracker supporting many hash formats.", 26.8, "1.9.0", "CLI", "Rootless", "john", listOf("wordlists"), listOf("john hashes.txt", "john --wordlist=/usr/share/wordlists/rockyou.txt hashes.txt"), true, false, true),
        Tool("Hashcat", "hashcat", "Credential Access", "Password Cracking", "Advanced password recovery with CPU and GPU support.", 48.5, "6.2.6", "CLI", "Partial", "hashcat", listOf("wordlists"), listOf("hashcat -m 0 hashes.txt /usr/share/wordlists/rockyou.txt"), true, true, false),
        Tool("Hydra", "hydra", "Credential Access", "Network Logon", "Parallelized network logon cracker for many protocols.", 7.6, "9.5", "CLI", "Rootless", "hydra", listOf("wordlists"), listOf("hydra -l admin -P passwords.txt ssh://192.168.1.10"), true, false, false),
        Tool("Medusa", "medusa", "Credential Access", "Network Logon", "Speedy parallel network login brute forcer.", 4.3, "2.2", "CLI", "Rootless", "medusa", listOf("wordlists"), listOf("medusa -h 192.168.1.10 -u admin -P passwords.txt -M ssh"), false, false, false),
        Tool("NetExec", "netexec", "Credential Access", "Network Logon", "Network execution and credential validation across services.", 54.2, "1.3.0", "CLI", "Rootless", "netexec", listOf("python3"), listOf("netexec smb 192.168.1.0/24", "netexec smb 192.168.1.10 -u user -p password"), true, true, false),
        Tool("hashid", "hashid", "Credential Access", "Hash Tools", "Identify the type of hash used to encrypt data.", 2.1, "3.1.4", "CLI", "Rootless", "hashid", listOf("python3"), listOf("hashid 5f4dcc3b5aa765d61d8327deb882cf99"), false, false, false),
        Tool("CeWL", "cewl", "Credential Access", "Hash Tools", "Custom word list generator by spidering a target site.", 3.4, "6.0.2", "CLI", "Rootless", "cewl", listOf("ruby"), listOf("cewl https://example.com -w wordlist.txt"), false, true, false),
        // Discovery
        Tool("Nmap", "nmap", "Discovery", "Network Scanning", "Network discovery and security auditing with script engine.", 32.7, "7.95", "CLI", "Partial", "nmap", listOf("libpcap0.8"), listOf("nmap -sV 192.168.1.10", "nmap -sC -sV -oN scan.txt 192.168.1.10"), true, true, true),
        Tool("Masscan", "masscan", "Discovery", "Network Scanning", "Internet scale port scanner with asynchronous transmission.", 6.9, "1.3.2", "CLI", "Root features", "masscan", listOf("libpcap0.8"), listOf("masscan 192.168.1.0/24 -p80,443 --rate=1000"), false, false, false),
        Tool("Netdiscover", "netdiscover", "Discovery", "Host Discovery", "Active and passive ARP reconnaissance for local networks.", 1.8, "0.3.0", "CLI", "Root features", "netdiscover", listOf("libpcap0.8"), listOf("netdiscover -r 192.168.1.0/24"), false, false, false),
        Tool("arp-scan", "arp-scan", "Discovery", "Host Discovery", "ARP based host discovery and fingerprinting on local networks.", 2.4, "1.10.0", "CLI", "Root features", "arp-scan", listOf("libpcap0.8"), listOf("arp-scan --localnet"), false, true, false),
        Tool("enum4linux-ng", "enum4linux-ng", "Discovery", "Service Enumeration", "Enumerate SMB and Windows information from remote hosts.", 8.8, "1.3.5", "CLI", "Rootless", "enum4linux-ng", listOf("python3", "smbclient"), listOf("enum4linux-ng -A 192.168.1.10"), false, true, false),
        Tool("SMBMap", "smbmap", "Discovery", "Service Enumeration", "Enumerate SMB share drives across an entire domain.", 5.6, "1.10.7", "CLI", "Rootless", "smbmap", listOf("python3"), listOf("smbmap -H 192.168.1.10"), false, false, false),
        // Exploitation
        Tool("Metasploit Framework", "metasploit-framework", "Exploitation", "Frameworks", "Exploitation framework with optional PostgreSQL database.", 512.0, "6.4.56", "CLI", "Rootless", "msfconsole", listOf("postgresql", "ruby"), listOf("msfconsole", "msfconsole -q -x 'use exploit/multi/handler'"), true, true, true),
        Tool("BeEF", "beef-xss", "Exploitation", "Frameworks", "Browser exploitation framework for client side attacks.", 96.3, "0.5.4.0", "GUI", "Partial", "beef-xss", listOf("ruby"), listOf("beef-xss"), false, false, false),
        Tool("SearchSploit", "exploitdb", "Exploitation", "Payloads and Shells", "Offline search for Exploit Database entries and shellcode.", 118.5, "2024.11.8", "CLI", "Rootless", "searchsploit", emptyList(), listOf("searchsploit apache 2.4", "searchsploit -m 50383"), true, true, false),
        Tool("Social Engineering Toolkit", "set", "Exploitation", "Payloads and Shells", "Toolkit for social engineering and phishing simulations.", 44.1, "8.0.3", "CLI", "Partial", "setoolkit", listOf("python3", "apache2"), listOf("setoolkit"), false, false, false),
        Tool("Responder", "responder", "Exploitation", "Payloads and Shells", "LLMNR, NBT-NS and MDNS poisoner with rogue servers.", 12.6, "3.1.5.0", "CLI", "Root features", "responder", listOf("python3"), listOf("responder -I wlan0"), true, false, false),
        Tool("PEASS-ng", "peass", "Exploitation", "Privilege Escalation", "Privilege escalation enumeration scripts for Linux and Windows.", 7.9, "20241101", "CLI", "Rootless", "linpeas", emptyList(), listOf("linpeas", "winpeas"), true, true, false),
        Tool("Linux Exploit Suggester", "linux-exploit-suggester", "Exploitation", "Privilege Escalation", "Suggest kernel exploits based on the running Linux version.", 1.2, "1.2", "CLI", "Rootless", "linux-exploit-suggester", emptyList(), listOf("linux-exploit-suggester"), false, false, false),
        // Wireless
        Tool("Aircrack-ng", "aircrack-ng", "Wireless", "Wi-Fi Auditing", "Wi-Fi security auditing suite for capture and key cracking.", 16.4, "1.7", "CLI", "Root features", "aircrack-ng", listOf("wireless-tools"), listOf("airmon-ng start wlan0", "airodump-ng wlan0mon"), true, false, false),
        Tool("Wifite", "wifite", "Wireless", "Wi-Fi Auditing", "Automated wireless attack tool for WEP, WPA and WPS.", 8.2, "2.7.0", "CLI", "Root features", "wifite", listOf("aircrack-ng", "reaver"), listOf("wifite"), true, true, false),
        Tool("Kismet", "kismet", "Wireless", "Wi-Fi Auditing", "Wireless network detector, sniffer and intrusion detection.", 42.8, "2023.07.1", "GUI", "Root features", "kismet", listOf("libpcap0.8"), listOf("kismet"), false, false, false),
        Tool("Bettercap", "bettercap", "Wireless", "Network Interception", "Swiss army knife for Wi-Fi, Bluetooth and network attacks.", 36.5, "2.40.0", "CLI", "Root features", "bettercap", listOf("libpcap0.8"), listOf("bettercap -iface wlan0"), true, true, false),
        Tool("Reaver", "reaver", "Wireless", "Wi-Fi Auditing", "Brute force attack against Wi-Fi Protected Setup PINs.", 3.1, "1.6.6", "CLI", "Root features", "reaver", listOf("aircrack-ng"), listOf("reaver -i wlan0mon -b 00:11:22:33:44:55 -vv"), false, false, false),
        Tool("hcxdumptool", "hcxdumptool", "Wireless", "Network Interception", "Capture packets from WLAN devices for hashcat analysis.", 4.9, "6.3.4", "CLI", "Root features", "hcxdumptool", listOf("hcxtools"), listOf("hcxdumptool -i wlan0 -o capture.pcapng"), false, true, false),
        // Forensics
        Tool("Autopsy", "autopsy", "Forensics", "Disk and Memory", "Digital forensics platform and graphical interface to Sleuth Kit.", 248.0, "4.21.0", "GUI", "Partial", "autopsy", listOf("sleuthkit", "openjdk-17-jre"), listOf("autopsy"), true, false, false),
        Tool("Sleuth Kit", "sleuthkit", "Forensics", "Disk and Memory", "Library and command line tools for disk image analysis.", 28.9, "4.12.1", "CLI", "Rootless", "fls", emptyList(), listOf("fls -r disk.img", "icat disk.img 128"), false, true, false),
        Tool("Volatility 3", "volatility3", "Forensics", "Disk and Memory", "Memory forensics framework for incident response.", 19.7, "2.11.0", "CLI", "Rootless", "vol", listOf("python3"), listOf("vol -f memory.raw windows.pslist"), true, true, false),
        Tool("Binwalk", "binwalk", "Forensics", "File Analysis", "Firmware analysis and embedded file extraction tool.", 13.3, "2.3.4", "CLI", "Rootless", "binwalk", listOf("python3"), listOf("binwalk firmware.bin", "binwalk -e firmware.bin"), true, false, false),
        Tool("ExifTool", "libimage-exiftool-perl", "Forensics", "File Analysis", "Read, write and edit metadata in files of many formats.", 11.5, "12.96", "CLI", "Rootless", "exiftool", listOf("perl"), listOf("exiftool photo.jpg"), false, true, false),
        Tool("Foremost", "foremost", "Forensics", "File Analysis", "File carving based on headers, footers and data structures.", 2.6, "1.5.7", "CLI", "Rootless", "foremost", emptyList(), listOf("foremost -i disk.img -o recovered"), false, false, false),
        Tool("Steghide", "steghide", "Forensics", "Steganography", "Hide and extract data in JPEG and WAV files.", 1.9, "0.5.1", "CLI", "Rootless", "steghide", emptyList(), listOf("steghide embed -cf cover.jpg -ef secret.txt", "steghide extract -sf cover.jpg"), false, false, false),
        // Services
        Tool("OpenSSH Server", "openssh-server", "Services", "Remote Access", "Secure shell server for encrypted remote access.", 9.4, "9.9p1", "CLI", "Partial", "sshd", listOf("openssh-client"), listOf("service ssh start", "ssh -p 2222 user@127.0.0.1"), true, true, true),
        Tool("Apache HTTP Server", "apache2", "Services", "Web Servers", "Widely used open source web server.", 18.8, "2.4.62", "CLI", "Partial", "apache2", listOf("apache2-utils"), listOf("service apache2 start"), true, false, false),
        Tool("Nginx", "nginx", "Services", "Web Servers", "High performance web server and reverse proxy.", 7.2, "1.26.2", "CLI", "Partial", "nginx", emptyList(), listOf("nginx -t", "service nginx start"), true, true, false),
        Tool("PostgreSQL", "postgresql", "Services", "Databases", "Object relational database used by Metasploit and others.", 86.6, "17.2", "CLI", "Rootless", "psql", listOf("postgresql-client"), listOf("service postgresql start", "psql -U postgres"), true, true, true),
        Tool("MariaDB Server", "mariadb-server", "Services", "Databases", "Community developed fork of the MySQL database server.", 124.0, "11.4.4", "CLI", "Partial", "mariadbd", listOf("mariadb-client"), listOf("service mariadb start", "mysql -u root"), false, false, false),
        Tool("Samba", "samba", "Services", "Remote Access", "SMB and CIFS file and print services for Windows clients.", 58.4, "4.21.2", "CLI", "Partial", "smbd", listOf("samba-common"), listOf("service smbd start", "smbclient -L 127.0.0.1"), false, true, false),
        Tool("vsftpd", "vsftpd", "Services", "Remote Access", "Secure and fast FTP server for Unix like systems.", 1.6, "3.0.5", "CLI", "Partial", "vsftpd", emptyList(), listOf("service vsftpd start"), false, false, false),
    )

    val services: List<ServiceItem> = listOf(
        ServiceItem("PostgreSQL", 5432, "Installed with Metasploit"),
        ServiceItem("OpenSSH", 2222, "Remote shell server"),
        ServiceItem("Apache", 8080, "Web server"),
        ServiceItem("MariaDB", 3306, "Database server"),
        ServiceItem("Nginx", 8081, "Web server and reverse proxy"),
        ServiceItem("Samba", 445, "SMB file sharing")
    )

    /** Example saved outputs, one folder per tool plus the Installer log. */
    val files: List<FileItem> = listOf(
        FileItem("Nmap", "scan-192.168.1.10.txt", 12, "Today 21:04",
            "Nmap scan report for 192.168.1.10\nHost is up (0.0042s latency).\nPORT    STATE SERVICE VERSION\n22/tcp  open  ssh     OpenSSH 9.9\n80/tcp  open  http    Apache httpd 2.4.62\n443/tcp open  https   Apache httpd 2.4.62"),
        FileItem("Nmap", "lan-hosts.txt", 4, "Today 20:41",
            "Nmap scan report for 192.168.1.1\nHost is up.\nNmap scan report for 192.168.1.10\nHost is up.\nNmap done: 256 IP addresses (2 hosts up) scanned."),
        FileItem("Metasploit", "session-notes.txt", 3, "Today 19:15",
            "Workspace: default\nHosts discovered: 2\nServices identified: ssh, http, https\nNotes saved from the last console session."),
        FileItem("SQLMap", "target-dbs.txt", 6, "Yesterday 22:30",
            "available databases [3]:\n[*] information_schema\n[*] shop\n[*] users"),
        FileItem("Nuclei", "findings.txt", 9, "Yesterday 21:02",
            "[http-missing-security-headers] [http] [info] https://example.com\n[tls-version] [ssl] [info] example.com:443"),
        FileItem("Subfinder", "subs-example.com.txt", 5, "Yesterday 18:47",
            "www.example.com\napi.example.com\nmail.example.com\ndev.example.com"),
        FileItem("John the Ripper", "cracked.txt", 2, "Monday 23:11",
            "admin:letmein\nuser1:password123\n2 password hashes cracked, 0 left"),
        FileItem("Installer", "install-nmap.log", 18, "Today 21:00",
            "Reading package lists... Done\nBuilding dependency tree... Done\nSetting up nmap (7.95) ...\nProcessing triggers for man-db ..."),
        FileItem("Installer", "install-sqlmap.log", 11, "Yesterday 22:12",
            "Reading package lists... Done\nSetting up sqlmap (1.8.12) ...\nDone.")
    )

    /** Example queue shown before any real job is enqueued. */
    val queue: List<QueueItem> = listOf(
        QueueItem("Nuclei", "nuclei", "Install", "Downloading", 62),
        QueueItem("Hydra", "hydra", "Install", "Queued", 0),
        QueueItem("Nmap", "nmap", "Update", "Queued", 0)
    )

    fun toolsIn(category: String): List<Tool> = tools.filter { it.category == category }

    fun toolsIn(category: String, subcategory: String): List<Tool> =
        tools.filter { it.category == category && it.subcategory == subcategory }

    val popularTools: List<Tool> get() = tools.filter { it.popular }

    val updatedTools: List<Tool> get() = tools.filter { it.updated }

    fun toolByPackage(pkg: String): Tool? = tools.firstOrNull { it.pkg == pkg }

    /** Files folder names in first seen order. */
    val fileFolders: List<String> get() = files.map { it.folder }.distinct()

    fun filesIn(folder: String): List<FileItem> = files.filter { it.folder == folder }
}
