package com.spacekeyboard.keyboard.images

import com.spacekeyboard.keyboard.core.undo.PendingBatch

class PendingRemoval(remove: (String) -> Unit) : PendingBatch<ImageItem>({ it.id }, remove)
