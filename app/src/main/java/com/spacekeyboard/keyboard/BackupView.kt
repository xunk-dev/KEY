package com.spacekeyboard.keyboard

internal object BackupView {
    private val errors = setOf(
        R.string.backup_invalid,
        R.string.backup_large,
        R.string.backup_failed,
        R.string.backup_wrong_password,
        R.string.backup_need_password,
        R.string.backup_password_short,
        R.string.backup_password_mismatch,
    )

    fun isError(message: Int): Boolean = message in errors

    fun showRepeat(password: String): Boolean = password.isNotEmpty()
}
