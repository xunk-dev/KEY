# Decoration follows the language being typed

- Cause: the Decorate screen in Settings started in English and only changed with the language menu, so typing Arabic still showed English styles.
- New feature-decorate/ScriptLanguage: Arabic letters give AR, Latin letters give EN (80% dominance, one letter is enough, digits and spaces ignored). Test: ScriptLanguageTest.
- app/DecorateScreen: opens in the app language (Arabic app gives AR) and then follows the typed script. It reacts only when the detected script changes, so a manual pick in the language menu stays until the script changes. The category filter resets with the language as before.
- ime/PanelToggles.decorLanguage: uses the same detector, so a short selected word such as "في" is no longer treated as unknown (the old detector needed 3 letters) and falls to the keyboard layout only when there is no letter.
- Not compiled here (no Gradle or Android SDK); the detector cases were run in a Python port.
