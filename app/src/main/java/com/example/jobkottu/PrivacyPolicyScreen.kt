package com.example.jobkottu





import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text = """
JobKottu Privacy Policy

Last Updated: July 2026

Welcome to JobKottu. Your privacy is important to us. This Privacy Policy explains how we collect, use, and protect your information when you use our application.

1. Information We Collect

When you use JobKottu, we may collect:

• Email address (for account authentication)
• User preferences and saved jobs
• Device information required for app functionality
• Notification subscription information

We do not collect sensitive personal information such as bank details, Aadhaar numbers, PAN numbers, or passwords.

2. How We Use Information

The collected information is used to:

• Provide job notifications and updates
• Maintain your account and saved jobs
• Improve app performance and user experience
• Send important service-related notifications

3. Government Job Information

JobKottu provides government job notifications collected from official government websites, recruitment boards, and publicly available sources.

While we strive for accuracy, users should always verify information from the official recruitment notification before applying.

4. Data Security

We take reasonable measures to protect user information from unauthorized access, alteration, disclosure, or destruction.

5. Third-Party Services

JobKottu may use trusted third-party services including:

• Firebase Authentication
• Firebase Firestore
• Firebase Cloud Messaging
• Google AdMob

These services may collect information according to their own privacy policies.

6. Advertisements

The application may display advertisements through Google AdMob. Google may use advertising identifiers to provide relevant advertisements.

7. User Rights

Users may:

• Create and manage accounts
• Delete the application at any time
• Request account-related assistance by contacting us

8. Children's Privacy

JobKottu is not intended for children under 13 years of age. We do not knowingly collect personal information from children.

9. Changes to This Policy

We may update this Privacy Policy from time to time. Any changes will be reflected within the application.

10. Contact Us

For privacy-related questions or support:

Email: ravitejagoud96036@gmail.com

By using JobKottu, you agree to this Privacy Policy and our terms of use.

                """.trimIndent()
            )
        }
    }
}