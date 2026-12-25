
package com.cncybersecurity.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.InetAddress

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CyberSecurityApp() }
    }
}

@Composable
fun CyberSecurityApp() {
    var site by remember { mutableStateOf("") }
    var report by remember {
        mutableStateOf("নিজের ওয়েবসাইটের HTTPS ঠিকানা লিখুন।")
    }
    var running by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "CN Cyber Security",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text("Website Security Checker")

                Text("নিজের অথবা অনুমোদিত ওয়েবসাইট পরীক্ষা করুন।")

                OutlinedTextField(
                    value = site,
                    onValueChange = { site = it },
                    label = { Text("Website URL") },
                    placeholder = { Text("https://example.com") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    enabled = !running && site.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        running = true
                        report = "পরীক্ষা চলছে..."

                        scope.launch {
                            report = withContext(Dispatchers.IO) {
                                checkWebsite(site.trim())
                            }
                            running = false
                        }
                    }
                ) {
                    Text(if (running) "Checking..." else "Start Security Test")
                }

                HorizontalDivider()

                Text(
                    "Security Report",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(report)

                HorizontalDivider()

                Text(
                    "CN Cyber Security Version 1.0",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun checkWebsite(input: String): String {
    var connection: HttpURLConnection? = null

    return try {
        val url = URL(input)

        require(url.protocol == "https") {
            "শুধু HTTPS ওয়েবসাইট পরীক্ষা করা যাবে।"
        }

        val host = url.host
        require(host.isNotBlank()) { "সঠিক URL দিন।" }

        val addresses = InetAddress.getAllByName(host)

        require(addresses.isNotEmpty() && addresses.none {
            it.isAnyLocalAddress ||
            it.isLoopbackAddress ||
            it.isLinkLocalAddress ||
            it.isSiteLocalAddress ||
            it.isMulticastAddress
        }) {
            "এই লোকাল বা প্রাইভেট ঠিকানা পরীক্ষা করা যাবে না।"
        }

        connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        connection.requestMethod = "GET"
        connection.instanceFollowRedirects = false
        connection.setRequestProperty(
            "User-Agent",
            "CN-Cyber-Security/1.0"
        )

        val status = connection.responseCode
        val headers = connection.headerFields.keys
            .filterNotNull()
            .map { it.lowercase() }

        val checks = listOf(
            "HTTPS" to "PASS",
            "HSTS" to if ("strict-transport-security" in headers)
                "পাওয়া গেছে" else "পাওয়া যায়নি",
            "CSP" to if ("content-security-policy" in headers)
                "পাওয়া গেছে" else "পাওয়া যায়নি",
            "X-Content-Type-Options" to
                if ("x-content-type-options" in headers)
                    "পাওয়া গেছে" else "পাওয়া যায়নি",
            "Referrer-Policy" to
                if ("referrer-policy" in headers)
                    "পাওয়া গেছে" else "পাওয়া যায়নি",
            "X-Frame-Options" to
                if ("x-frame-options" in headers)
                    "পাওয়া গেছে" else "পাওয়া যায়নি"
        )

        buildString {
            appendLine("Website: $host")
            appendLine("HTTP Status: $status")
            appendLine()
            checks.forEach {
                appendLine("${it.first}: ${it.second}")
            }
            appendLine()
            append("এটি একটি প্রাথমিক নিরাপত্তা পরীক্ষা।")
        }

    } catch (e: Exception) {
        "পরীক্ষা করা যায়নি: ${e.message}"
    } finally {
        connection?.disconnect()
    }
}
