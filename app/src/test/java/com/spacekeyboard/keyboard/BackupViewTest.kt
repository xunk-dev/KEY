package com.spacekeyboard.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupViewTest {
    @Test
    fun everyFailureMessageIsAnError() {
        listOf(
            R.string.backup_invalid,
            R.string.backup_large,
            R.string.backup_failed,
            R.string.backup_wrong_password,
            R.string.backup_need_password,
            R.string.backup_password_short,
            R.string.backup_password_mismatch,
        ).forEach { assertTrue(it.toString(), BackupView.isError(it)) }
    }

    @Test
    fun successMessagesAreNotErrors() {
        listOf(R.string.backup_ok_export, R.string.backup_ok_export_locked, R.string.backup_ok_import)
            .forEach { assertFalse(it.toString(), BackupView.isError(it)) }
    }

    @Test
    fun noMessageIsNotAnError() {
        assertFalse(BackupView.isError(0))
    }

    @Test
    fun repeatFieldIsHiddenForEmptyPassword() {
        assertFalse(BackupView.showRepeat(""))
    }

    @Test
    fun repeatFieldShowsOnceAnythingIsTyped() {
        assertTrue(BackupView.showRepeat("a"))
        assertTrue(BackupView.showRepeat(" "))
    }
}
