package com.serenade.ariaforge

/**
 * SAMPLE DATA for stage 1 shell screens only.
 * Real catalog data will sync from Kali and apt metadata in a later stage.
 * Nothing here gates, filters, or blocks any tool: labels are information only.
 */
data class SampleTool(
    val name: String,
    val category: String,
    val description: String,
    val installed: Boolean,
    val note: String
)

data class SampleService(
    val name: String,
    val port: Int,
    val detail: String,
    val running: Boolean
)

data class SampleFolder(
    val tool: String,
    val files: Int,
    val size: String,
    val lastUsed: String
)

object SampleData {
    val tools = listOf(
        SampleTool("Nmap", "Discovery", "Network discovery and security auditing.", true, "Rootless"),
        SampleTool("Metasploit Framework", "Exploitation", "Exploitation framework with optional PostgreSQL database.", true, "Rootless"),
        SampleTool("SQLMap", "Web", "Automatic SQL injection and database takeover tool.", true, "Rootless"),
        SampleTool("Hydra", "Credential Access", "Fast network logon cracker.", false, "Rootless"),
        SampleTool("Subfinder", "Reconnaissance", "Passive subdomain enumeration.", false, "Rootless"),
        SampleTool("Nuclei", "Web", "Template based vulnerability scanner.", false, "Rootless"),
        SampleTool("Aircrack-ng", "Wireless", "Wi-Fi security auditing suite.", false, "Root features"),
        SampleTool("John the Ripper", "Credential Access", "Password cracker.", false, "Rootless")
    )

    val services = listOf(
        SampleService("PostgreSQL", 5432, "Installed with Metasploit", false),
        SampleService("OpenSSH", 2222, "Remote shell server", true),
        SampleService("Apache", 8080, "Web server", false)
    )

    val folders = listOf(
        SampleFolder("Nmap", 4, "128 KB", "Today"),
        SampleFolder("Metasploit", 2, "64 KB", "Today"),
        SampleFolder("SQLMap", 3, "96 KB", "Yesterday"),
        SampleFolder("Installer", 6, "212 KB", "Today")
    )

    val categories = listOf(
        "Reconnaissance", "Web", "Credential Access", "Discovery",
        "Exploitation", "Wireless", "Forensics", "Services"
    )
}
