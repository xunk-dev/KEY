# Translate consent in Settings, and other dead ends

- Translate screen: tapping "AI" without consent only printed "open Translate in the keyboard", and nothing in Settings could grant consent. Now AI (and the "Not agreed yet" row) opens a sheet with the same disclosure the keyboard shows (strings and MAX_TEXT taken from feature-translate), with "Agree and use AI" and "Not now". Agree stores the consent and switches the route to AI; Not now keeps the hint visible. Withdraw is unchanged. The hint text no longer points to the keyboard.
- Suggestions: "Read codes from notifications" can be on while Android notification access is off, so it did nothing and said nothing. It now shows a warning hint until access is granted, and re-checks each time the app resumes (rememberNotificationAccess in OtpSection).
- Privacy: clearing words/clipboard/emoji/images and wiping learned data now confirm with a "Cleared" toast (settings_clear_done); before nothing showed that it had worked.
- Not compiled here (no Gradle or Android SDK). New imports: androidx.lifecycle in OtpSection (comes with androidx.activity).
